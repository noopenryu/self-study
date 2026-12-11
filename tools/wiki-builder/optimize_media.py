#!/usr/bin/env python3
"""Optimize and normalize VNOI Wiki media assets for Android WebView bundling."""

from __future__ import annotations

import gc
import json
import os
import re
import shutil
import sys
import unicodedata
import urllib.parse
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path
from PIL import Image, ImageOps, ImageSequence

ROOT_DIR = Path(__file__).resolve().parents[2]
WIKI_DIR = ROOT_DIR / "vnoi_wiki"
# Built media goes to the content-pack output (dist/content/wiki/media by
# default), NOT the APK assets. build.mjs sets WIKI_OUT_DIR explicitly;
# the env fallback keeps direct runs consistent with it.
OUT_MEDIA_DIR = Path(os.environ.get("WIKI_OUT_DIR", str(ROOT_DIR / "dist" / "content" / "wiki"))) / "media"
CACHE_DIR = ROOT_DIR / "tools" / "wiki-builder" / ".cache"
MEDIA_MAP_PATH = CACHE_DIR / "media_map.json"

CONVERT_STATIC_EXTS = {".png", ".jpg", ".jpeg"}
CONVERT_GIF_EXTS = {".gif"}
COPY_EXTS = {".svg", ".mp4", ".webp"}
ALL_MEDIA_EXTS = CONVERT_STATIC_EXTS | CONVERT_GIF_EXTS | COPY_EXTS
LOSSLESS_PNG_THRESHOLD = 40 * 1024
MAX_GIF_FRAMES = 300
MAX_GIF_RAW_BYTES = 200 * 1024 * 1024  # 200 MB uncompressed RGBA cap
STATIC_WORKERS = 2


def ascii_sanitize_segment(text: str) -> str:
    text = text.replace("đ", "d").replace("Đ", "D")
    nfd = unicodedata.normalize("NFD", text)
    stripped = "".join(ch for ch in nfd if unicodedata.category(ch) != "Mn")
    lowered = stripped.lower()
    safe = re.sub(r"[^a-z0-9._-]", "_", lowered)
    safe = re.sub(r"_+", "_", safe).strip("_")
    return safe or "asset"


def sanitize_rel_path(rel_path: Path, new_ext: str | None = None) -> str:
    parts = list(rel_path.parts)
    dirs = [ascii_sanitize_segment(p) for p in parts[:-1]]
    stem = ascii_sanitize_segment(rel_path.stem)
    ext = (new_ext if new_ext is not None else rel_path.suffix).lower()
    filename = f"{stem}{ext}"
    return "/".join([*dirs, filename]) if dirs else filename


def is_svg_payload(src: Path) -> bool:
    try:
        head = src.read_bytes()[:1024]
        stripped = head.lstrip()
        return stripped.startswith(b"<svg") or (stripped.startswith(b"<?xml") and b"<svg" in head)
    except OSError:
        return False


def convert_static_to_webp(src: Path, dst: Path) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    src_ext = src.suffix.lower()
    is_small_png = src_ext == ".png" and src.stat().st_size < LOSSLESS_PNG_THRESHOLD

    with Image.open(src) as img:
        img = ImageOps.exif_transpose(img)
        if img.mode == "P":
            has_alpha = "transparency" in img.info
            img = img.convert("RGBA" if has_alpha else "RGB")
        elif img.mode == "LA":
            img = img.convert("RGBA")
        elif img.mode not in ("RGB", "RGBA", "L"):
            img = img.convert("RGB")

        save_kwargs = {"format": "WEBP", "method": 6}
        if is_small_png:
            save_kwargs["lossless"] = True
            save_kwargs["quality"] = 90
        else:
            save_kwargs["quality"] = 82

        img.save(dst, **save_kwargs)


def convert_gif_to_webp(src: Path, dst: Path) -> bool:
    with Image.open(src) as img:
        n_frames = int(getattr(img, "n_frames", 1) or 1)
        w, h = img.size
        raw_bytes = n_frames * w * h * 4
        if n_frames > MAX_GIF_FRAMES or raw_bytes > MAX_GIF_RAW_BYTES:
            return False

        dst.parent.mkdir(parents=True, exist_ok=True)
        is_animated = getattr(img, "is_animated", False) and n_frames > 1
        if is_animated:
            default_duration = int(img.info.get("duration", 100) or 100)
            loop = int(img.info.get("loop", 0) or 0)
            frames: list[Image.Image] = []
            durations: list[int] = []
            try:
                for frame in ImageSequence.Iterator(img):
                    dur = int(frame.info.get("duration", default_duration) or default_duration)
                    durations.append(max(dur, 10))
                    frames.append(frame.convert("RGBA"))

                frames[0].save(
                    dst,
                    format="WEBP",
                    save_all=True,
                    append_images=frames[1:],
                    duration=durations,
                    loop=loop,
                    quality=78,
                    method=2,
                    minimize_size=False,
                )
            finally:
                for f in frames:
                    f.close()
                frames.clear()
        else:
            frame = img.convert("RGBA" if "transparency" in img.info else "RGB")
            try:
                frame.save(dst, format="WEBP", quality=78, method=2, minimize_size=False)
            finally:
                frame.close()
    return True


def process_job(job: tuple[str, str, str, str, str]) -> tuple[str, str, str, int, int, str]:
    rel_posix, src_str, webp_rel, raw_rel, mode = job
    src = Path(src_str)
    src_size = src.stat().st_size

    if mode == "convert_static":
        dst = OUT_MEDIA_DIR / webp_rel
        try:
            convert_static_to_webp(src, dst)
            return ("converted", rel_posix, webp_rel, src_size, dst.stat().st_size, "")
        except Exception as exc:
            dst_raw = OUT_MEDIA_DIR / raw_rel
            dst_raw.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst_raw)
            return ("fallback", rel_posix, raw_rel, src_size, dst_raw.stat().st_size, f"WARN: Failed converting {rel_posix} ({exc}); copied intact.")

    if mode == "convert_gif":
        dst_webp = OUT_MEDIA_DIR / webp_rel
        try:
            converted = convert_gif_to_webp(src, dst_webp)
            if not converted or dst_webp.stat().st_size >= src_size:
                dst_webp.unlink(missing_ok=True)
                dst_raw = OUT_MEDIA_DIR / raw_rel
                dst_raw.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(src, dst_raw)
                return ("gif_kept", rel_posix, raw_rel, src_size, dst_raw.stat().st_size, "")
            return ("gif_converted", rel_posix, webp_rel, src_size, dst_webp.stat().st_size, "")
        except Exception as exc:
            dst_webp.unlink(missing_ok=True)
            dst_raw = OUT_MEDIA_DIR / raw_rel
            dst_raw.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst_raw)
            return ("gif_kept", rel_posix, raw_rel, src_size, dst_raw.stat().st_size, f"WARN: Failed converting GIF {rel_posix} ({exc}); kept GIF.")
        finally:
            gc.collect()

    dst = OUT_MEDIA_DIR / raw_rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(src, dst)
    return ("copied", rel_posix, raw_rel, src_size, dst.stat().st_size, "")


def register_mappings(media_map: dict[str, str], rel_posix: str, target_url: str) -> None:
    decoded = urllib.parse.unquote(rel_posix)
    encoded = urllib.parse.quote(decoded, safe="/")
    candidates = {
        rel_posix,
        f"/{rel_posix}",
        rel_posix.lower(),
        f"/{rel_posix.lower()}",
        decoded,
        f"/{decoded}",
        decoded.lower(),
        f"/{decoded.lower()}",
        encoded,
        f"/{encoded}",
        encoded.lower(),
        f"/{encoded.lower()}",
    }
    for key in candidates:
        media_map[key] = target_url


def reserve_unique_path(rel_out: str, used_outputs: set[str]) -> str:
    if rel_out not in used_outputs:
        used_outputs.add(rel_out)
        return rel_out
    stem_path = Path(rel_out)
    idx = 2
    while True:
        candidate = (stem_path.parent / f"{stem_path.stem}_{idx}{stem_path.suffix}").as_posix()
        if candidate not in used_outputs:
            used_outputs.add(candidate)
            return candidate
        idx += 1


def main() -> int:
    if not WIKI_DIR.is_dir():
        print(f"ERROR: Missing wiki directory at {WIKI_DIR}", file=sys.stderr)
        return 1

    if OUT_MEDIA_DIR.exists():
        shutil.rmtree(OUT_MEDIA_DIR)
    OUT_MEDIA_DIR.mkdir(parents=True, exist_ok=True)
    CACHE_DIR.mkdir(parents=True, exist_ok=True)

    used_outputs: set[str] = set()
    jobs: list[tuple[str, str, str, str, str]] = []

    for root, dirs, files in os.walk(WIKI_DIR):
        dirs[:] = sorted(d for d in dirs if d != ".git")
        root_path = Path(root)
        rel_root = root_path.relative_to(WIKI_DIR)
        in_uploads = bool(rel_root.parts and rel_root.parts[0] == "uploads")

        for fname in sorted(files):
            src_path = root_path / fname
            ext = src_path.suffix.lower()
            if ext not in ALL_MEDIA_EXTS:
                if not in_uploads or ext in {".md", ".txt", ""}:
                    continue
                mode = "copy"
                new_ext = ext
            elif ext in CONVERT_STATIC_EXTS:
                if is_svg_payload(src_path):
                    mode = "copy"
                    new_ext = ".svg"
                else:
                    mode = "convert_static"
                    new_ext = ".webp"
            elif ext in CONVERT_GIF_EXTS:
                mode = "convert_gif"
                new_ext = ".webp"
            else:
                mode = "copy"
                new_ext = ext

            rel_path = src_path.relative_to(WIKI_DIR)
            rel_posix = rel_path.as_posix()
            primary_rel = reserve_unique_path(sanitize_rel_path(rel_path, new_ext=new_ext), used_outputs)
            raw_ext = ".svg" if (mode == "copy" and new_ext == ".svg") else ext
            raw_rel = primary_rel if primary_rel.endswith(raw_ext) else reserve_unique_path(
                sanitize_rel_path(rel_path, new_ext=raw_ext), used_outputs
            )

            jobs.append((rel_posix, str(src_path), primary_rel, raw_rel, mode))

    media_map: dict[str, str] = {}
    counts = {"converted": 0, "gif_converted": 0, "gif_kept": 0, "copied": 0, "fallback": 0}
    src_total_bytes = 0
    dst_total_bytes = 0

    non_gif_jobs = [job for job in jobs if job[4] != "convert_gif"]
    gif_jobs = [job for job in jobs if job[4] == "convert_gif"]

    def record_result(result: tuple[str, str, str, int, int, str]) -> None:
        nonlocal src_total_bytes, dst_total_bytes
        status, rel_posix, chosen_rel, src_b, dst_b, warn_msg = result
        counts[status] += 1
        src_total_bytes += src_b
        dst_total_bytes += dst_b
        register_mappings(media_map, rel_posix, f"/assets/wiki/media/{chosen_rel}")
        if warn_msg:
            print(warn_msg, file=sys.stderr)

    with ProcessPoolExecutor(max_workers=STATIC_WORKERS) as pool:
        for res in pool.map(process_job, non_gif_jobs):
            record_result(res)

    for job in gif_jobs:
        record_result(process_job(job))

    with MEDIA_MAP_PATH.open("w", encoding="utf-8") as fh:
        json.dump(media_map, fh, ensure_ascii=False, indent=2)

    print(
        f"Media optimization complete: {counts['converted']} static->webp, "
        f"{counts['gif_converted']} gif->webp, {counts['gif_kept']} gif kept, "
        f"{counts['copied']} copied, {counts['fallback']} fallback | "
        f"{src_total_bytes / (1024 * 1024):.2f} MB -> {dst_total_bytes / (1024 * 1024):.2f} MB"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
