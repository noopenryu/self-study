#!/usr/bin/env node
/**
 * Publish the built wiki content pack to a GitHub Release so the app can
 * download it at first run instead of bundling ~109 MB in the APK.
 *
 * Usage:
 *   node publish-content.mjs [--skip-build] [--dry-run] [--version N]
 *                            [--repo owner/repo] [--source dir]
 *
 * Source wiki dir resolution:
 *   --source > $WIKI_OUT_DIR > dist/content/wiki/ > app/src/main/assets/wiki/
 * (the assets fallback only exists for packs built before the migration).
 *
 * Outputs (in dist/):
 *   self-study-content-v<N>.zip   entries rooted at wiki/...
 *   content-manifest.json         sha256/size/version the app verifies
 *
 * Upload (skipped with --dry-run):
 *   gh release create content-v<N> <zip> <manifest>   (or upload --clobber)
 * The app reads the manifest from
 *   https://github.com/<repo>/releases/latest/download/content-manifest.json
 * so the release must NOT be a draft/prerelease.
 */
import { execFileSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import zlib from 'node:zlib';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT_DIR = path.resolve(__dirname, '../..');
const DIST_DIR = path.join(ROOT_DIR, 'dist');

const args = process.argv.slice(2);
const opt = (name) => {
  const i = args.indexOf(name);
  return i >= 0 && i + 1 < args.length ? args[i + 1] : null;
};
const flag = (name) => args.includes(name);
const REPO = opt('--repo') || process.env.CONTENT_REPO || 'noopenryu/self-study';
const DRY_RUN = flag('--dry-run');
const SKIP_BUILD = flag('--skip-build');

function resolveSourceDir() {
  const candidates = [
    opt('--source'),
    process.env.WIKI_OUT_DIR,
    path.join(DIST_DIR, 'content/wiki'),
    path.join(ROOT_DIR, 'app/src/main/assets/wiki'),
  ].filter(Boolean).map((p) => path.resolve(p));
  for (const dir of candidates) {
    if (fs.existsSync(path.join(dir, 'wiki_seed.json.gz'))) return dir;
  }
  throw new Error(
    `No built wiki_seed.json.gz found in any of:\n  ${candidates.join('\n  ')}\n` +
      'Run the wiki builder first: npm --prefix tools/wiki-builder run build',
  );
}

function walk(dir, base = dir, out = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walk(full, base, out);
    else if (entry.isFile()) out.push(path.relative(base, full).split(path.sep).join('/'));
  }
  return out;
}

// --- minimal zip writer (store + deflate, no external deps) ---
const CRC_TABLE = (() => {
  const table = new Int32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    table[n] = c;
  }
  return table;
})();
function crc32(buf) {
  let crc = 0xffffffff;
  for (let i = 0; i < buf.length; i++) crc = CRC_TABLE[(crc ^ buf[i]) & 0xff] ^ (crc >>> 8);
  return (crc ^ 0xffffffff) >>> 0;
}
const EXT_COMPRESS_SKIP = new Set(['.gz', '.zip', '.png', '.jpg', '.jpeg', '.gif', '.webp', '.mp4', '.woff2', '.woff', '.pdf']);
function dosDateTime(date) {
  const year = Math.max(1980, date.getFullYear());
  const dosDate = ((year - 1980) << 9) | ((date.getMonth() + 1) << 5) | date.getDate();
  const dosTime = (date.getHours() << 11) | (date.getMinutes() << 5) | Math.floor(date.getSeconds() / 2);
  return { dosDate, dosTime };
}
async function writeZip(entries, outPath) {
  const ws = fs.createWriteStream(outPath);
  const write = (buf) => new Promise((res, rej) => ws.write(buf, (e) => (e ? rej(e) : res())));
  let offset = 0;
  const central = [];
  for (const { name, full } of entries) {
    const data = fs.readFileSync(full);
    const method = EXT_COMPRESS_SKIP.has(path.extname(name).toLowerCase()) ? 0 : 8;
    const compressed = method === 8 ? zlib.deflateRawSync(data, { level: 9 }) : data;
    const crc = crc32(data);
    const { dosDate, dosTime } = dosDateTime(fs.statSync(full).mtime);
    const nameBuf = Buffer.from(name, 'utf8');
    const header = Buffer.alloc(30);
    header.writeUInt32LE(0x04034b50, 0);
    header.writeUInt16LE(20, 4);
    header.writeUInt16LE(0x800, 6); // UTF-8 filename flag
    header.writeUInt16LE(method, 8);
    header.writeUInt16LE(dosTime, 10);
    header.writeUInt16LE(dosDate, 12);
    header.writeUInt32LE(crc, 14);
    header.writeUInt32LE(compressed.length, 18);
    header.writeUInt32LE(data.length, 22);
    header.writeUInt16LE(nameBuf.length, 26);
    await write(header);
    await write(nameBuf);
    await write(compressed);
    central.push({ nameBuf, crc, method, compressedSize: compressed.length, size: data.length, dosDate, dosTime, offset });
    offset += header.length + nameBuf.length + compressed.length;
  }
  const centralStart = offset;
  for (const c of central) {
    const header = Buffer.alloc(46);
    header.writeUInt32LE(0x02014b50, 0);
    header.writeUInt16LE(20, 4);
    header.writeUInt16LE(20, 6);
    header.writeUInt16LE(0x800, 8);
    header.writeUInt16LE(c.method, 10);
    header.writeUInt16LE(c.dosTime, 12);
    header.writeUInt16LE(c.dosDate, 14);
    header.writeUInt32LE(c.crc, 16);
    header.writeUInt32LE(c.compressedSize, 20);
    header.writeUInt32LE(c.size, 24);
    header.writeUInt16LE(c.nameBuf.length, 28);
    header.writeUInt32LE(c.offset, 42);
    await write(header);
    await write(c.nameBuf);
    offset += header.length + c.nameBuf.length;
  }
  const end = Buffer.alloc(22);
  end.writeUInt32LE(0x06054b50, 0);
  end.writeUInt16LE(central.length, 8);
  end.writeUInt16LE(central.length, 10);
  end.writeUInt32LE(offset - centralStart, 12);
  end.writeUInt32LE(centralStart, 16);
  await write(end);
  await new Promise((res, rej) => ws.end((e) => (e ? rej(e) : res())));
}

function sha256File(file) {
  return createHash('sha256').update(fs.readFileSync(file)).digest('hex');
}

async function main() {
  if (!SKIP_BUILD && !DRY_RUN) {
    console.log('Building wiki content (tools/wiki-builder/build.mjs)...');
    execFileSync('node', [path.join(__dirname, 'build.mjs')], { stdio: 'inherit' });
  }

  const sourceDir = resolveSourceDir();
  const seed = JSON.parse(zlib.gunzipSync(fs.readFileSync(path.join(sourceDir, 'wiki_seed.json.gz'))).toString('utf8'));
  const seedVersion = seed.seedVersion ?? seed.seed_version;
  if (!Number.isInteger(seedVersion)) throw new Error('wiki_seed.json.gz has no integer seedVersion');
  const contentVersion = Number(opt('--version') || seedVersion);
  const tag = `content-v${contentVersion}`;
  const zipName = `self-study-content-v${contentVersion}.zip`;
  const zipPath = path.join(DIST_DIR, zipName);
  const manifestPath = path.join(DIST_DIR, 'content-manifest.json');

  fs.mkdirSync(DIST_DIR, { recursive: true });
  const files = walk(sourceDir).sort();
  const entries = files.map((rel) => ({ name: `wiki/${rel}`, full: path.join(sourceDir, rel) }));
  console.log(`Source: ${sourceDir}\nFiles: ${files.length}, seedVersion: ${seedVersion}, contentVersion: ${contentVersion}`);

  await writeZip(entries, zipPath);
  const manifest = {
    contentVersion,
    seedVersion,
    zipFileName: zipName,
    zipUrl: `https://github.com/${REPO}/releases/download/${tag}/${zipName}`,
    zipSha256: sha256File(zipPath),
    zipSizeBytes: fs.statSync(zipPath).size,
    fileCount: files.length,
    builtAt: new Date().toISOString(),
  };
  fs.writeFileSync(manifestPath, JSON.stringify(manifest, null, 2) + '\n');
  console.log(`Zip: ${zipPath} (${(manifest.zipSizeBytes / 1024 / 1024).toFixed(2)} MB) sha256=${manifest.zipSha256}`);
  console.log(`Manifest: ${manifestPath}`);

  if (DRY_RUN) {
    console.log('Dry run: skipping GitHub upload.');
    return;
  }
  const notes = `Self-Study content pack v${contentVersion} (seedVersion ${seedVersion}, ${files.length} files). Downloaded by the app on first run; verified by sha256 in content-manifest.json.`;
  let exists = true;
  try {
    execFileSync('gh', ['release', 'view', tag, '--repo', REPO], { stdio: 'ignore' });
  } catch {
    exists = false;
  }
  if (exists) {
    console.log(`Release ${tag} exists: uploading assets with --clobber`);
    execFileSync('gh', ['release', 'upload', tag, zipPath, manifestPath, '--repo', REPO, '--clobber'], { stdio: 'inherit' });
  } else {
    console.log(`Creating release ${tag} on ${REPO}...`);
    execFileSync('gh', ['release', 'create', tag, zipPath, manifestPath, '--repo', REPO, '--title', `Content pack v${contentVersion}`, '--notes', notes], { stdio: 'inherit' });
  }
  console.log(`Published: https://github.com/${REPO}/releases/tag/${tag}`);
  console.log(`App manifest URL: https://github.com/${REPO}/releases/latest/download/content-manifest.json`);
}

main().catch((e) => {
  console.error(e);
  process.exit(1);
});
