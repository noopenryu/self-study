#!/usr/bin/env node
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import zlib from 'node:zlib';
import matter from 'gray-matter';
import hljs from 'highlight.js';
import katex from 'katex';
import MarkdownIt from 'markdown-it';
import markdownItContainer from 'markdown-it-container';
import markdownItFootnote from 'markdown-it-footnote';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ROOT_DIR = path.resolve(__dirname, '../..');
const WIKI_DIR = path.join(ROOT_DIR, 'vnoi_wiki');
const CONTENT_DIR = path.join(ROOT_DIR, 'content');
const SUBJECTS_PATH = path.join(CONTENT_DIR, 'subjects.json');
// Built content is NOT bundled in the APK anymore: it is published to a
// GitHub Release (tools/wiki-builder/publish-content.mjs) and downloaded by
// the app on first run. Only the reader shell + KaTeX vendor stay in
// app/src/main/assets/wiki/ (hand-maintained, ~0.5 MB).
// Override with WIKI_OUT_DIR (e.g. point it back at assets for local dev).
const ASSETS_WIKI_DIR = process.env.WIKI_OUT_DIR
  ? path.resolve(process.env.WIKI_OUT_DIR)
  : path.join(ROOT_DIR, 'dist/content/wiki');
const READER_SHELL_DIR = path.join(ROOT_DIR, 'app/src/main/assets/wiki/reader');
const ARTICLES_OUT_DIR = path.join(ASSETS_WIKI_DIR, 'articles');
const VENDOR_KATEX_DIR = path.join(ASSETS_WIKI_DIR, 'vendor/katex');
const CACHE_DIR = path.join(__dirname, '.cache');
const MEDIA_MAP_PATH = path.join(CACHE_DIR, 'media_map.json');
const SEED_OUT_PATH = path.join(ASSETS_WIKI_DIR, 'wiki_seed.json.gz');

const EXCLUDED_META_FILES = new Set([
  'Home.md',
  'articles.md',
  'roadmap.md',
  'fake-homepage.md',
  'vnoi-wiki-format.md',
  'contributor-tutorial.md',
  'about.md',
]);

const LANG_MAP = new Map([
  ['c++', { id: 'cpp', label: 'C++' }],
  ['cpp', { id: 'cpp', label: 'C++' }],
  ['c', { id: 'c', label: 'C' }],
  ['py', { id: 'python', label: 'Python' }],
  ['python', { id: 'python', label: 'Python' }],
  ['python3', { id: 'python', label: 'Python' }],
  ['pas', { id: 'pascal', label: 'Pascal' }],
  ['pascal', { id: 'pascal', label: 'Pascal' }],
  ['js', { id: 'javascript', label: 'JavaScript' }],
  ['javascript', { id: 'javascript', label: 'JavaScript' }],
  ['ts', { id: 'typescript', label: 'TypeScript' }],
  ['typescript', { id: 'typescript', label: 'TypeScript' }],
  ['java', { id: 'java', label: 'Java' }],
  ['kt', { id: 'kotlin', label: 'Kotlin' }],
  ['kotlin', { id: 'kotlin', label: 'Kotlin' }],
  ['sh', { id: 'bash', label: 'Shell' }],
  ['bash', { id: 'bash', label: 'Shell' }],
  ['shell', { id: 'bash', label: 'Shell' }],
  ['md', { id: 'markdown', label: 'Markdown' }],
  ['markdown', { id: 'markdown', label: 'Markdown' }],
  ['json', { id: 'json', label: 'JSON' }],
  ['html', { id: 'xml', label: 'HTML' }],
  ['xml', { id: 'xml', label: 'XML' }],
  ['sql', { id: 'sql', label: 'SQL' }],
  ['rs', { id: 'rust', label: 'Rust' }],
  ['rust', { id: 'rust', label: 'Rust' }],
  ['go', { id: 'go', label: 'Go' }],
  ['text', { id: 'plaintext', label: 'Text' }],
  ['txt', { id: 'plaintext', label: 'Text' }],
  ['plaintext', { id: 'plaintext', label: 'Text' }],
]);

const CATEGORY_ICON_MAP = [
  ['nhập môn', 'school'],
  ['kỹ thuật cơ bản', 'build'],
  ['cấu trúc dữ liệu dạng cây', 'account_tree'],
  ['cấu trúc dữ liệu', 'storage'],
  ['chia căn', 'grid_view'],
  ['xử lý xâu', 'text_fields'],
  ['quy hoạch động', 'dynamic_feed'],
  ['đồ thị chung', 'hub'],
  ['đồ thị dạng cây', 'park'],
  ['tham lam', 'bolt'],
  ['số học', 'calculate'],
  ['tổ hợp', 'casino'],
  ['hình học', 'pentagon'],
  ['đại số', 'functions'],
  ['trò chơi', 'sports_esports'],
  ['tối ưu hoá', 'speed'],
  ['tối ưu hóa', 'speed'],
  ['cách học', 'menu_book'],
  ['thi cử', 'emoji_events'],
  ['phỏng vấn', 'record_voice_over'],
  ['vnoi interview', 'mic'],
  ['khác', 'folder'],
];

const ROADMAP_LOCALIZATION = {
  'Basic Definitions': {
    title: 'Nhập môn & Định hướng',
    subtitle: 'Làm quen với tư duy và phương pháp học thuật toán',
  },
  'Basic Algorithms 1': {
    title: 'Thuật toán cơ bản 1',
    subtitle: 'Độ phức tạp, đệ quy, sắp xếp, tìm kiếm nhị phân & hai con trỏ',
  },
  'Basic Number Theory': {
    title: 'Số học cơ bản',
    subtitle: 'Modulo, Euclid, lũy thừa nhị phân, sàng nguyên tố & tổ hợp',
  },
  'Algorithmic Complexity': {
    title: 'Độ phức tạp thuật toán',
    subtitle: 'Đánh giá thời gian và bộ nhớ',
  },
  'Sort Algorithms': {
    title: 'Các thuật toán sắp xếp',
    subtitle: 'Từ cơ bản đến nâng cao',
  },
  'Basic Algorithms 2': {
    title: 'Thuật toán cơ bản 2',
    subtitle: 'Phép toán bit và kỹ thuật rời rạc hóa dữ liệu',
  },
  'Basic Data Structures 1': {
    title: 'Cấu trúc dữ liệu cơ bản 1',
    subtitle: 'Ngăn xếp, mảng cộng dồn, deque & binary heap',
  },
  'Basic Data Structures 2': {
    title: 'Cấu trúc dữ liệu cơ bản 2',
    subtitle: 'Mảng, danh sách liên kết & bảng băm',
  },
  'Basic Graph Algorithms': {
    title: 'Đồ thị cơ bản',
    subtitle: 'Tổng quan đồ thị, BFS, DFS & sắp xếp Tô-pô',
  },
  'Shortest Path Algorithms': {
    title: 'Đường đi ngắn nhất',
    subtitle: 'Dijkstra, xử lý chu trình âm & SPFA',
  },
  'Intermediate Graph Algorithms': {
    title: 'Đồ thị trung cấp',
    subtitle: 'Disjoint Set Union (DSU) & cây khung nhỏ nhất',
  },
  'Intermediate Trees': {
    title: 'Thuật toán trên cây',
    subtitle: 'LCA và phân tách trọng tâm',
  },
  'Basic String Algorithms': {
    title: 'Xử lý xâu cơ bản',
    subtitle: 'Trie, KMP, Hash & thuật toán Manacher',
  },
  'Geometry Algorithms': {
    title: 'Hình học tính toán',
    subtitle: 'Khái niệm cơ bản, đường quét (sweep line) & bao lồi',
  },
  'Intermediate DP': {
    title: 'Quy hoạch động trung cấp',
    subtitle: 'Nhập môn và các bài toán QHĐ nền tảng',
  },
  'SQRT Decomposition': {
    title: 'Kỹ thuật chia căn',
    subtitle: 'Chia khối căn bậc hai và thuật toán Mo',
  },
  'Intermediate Math': {
    title: 'Toán học trung cấp',
    subtitle: 'Phân tích thừa số nguyên tố & định lý Lucas',
  },
  'Game Theory Basics': {
    title: 'Lý thuyết trò chơi',
    subtitle: 'Trò chơi Nim & định lý Sprague-Grundy',
  },
  'Flow': {
    title: 'Luồng cực đại trên mạng',
    subtitle: 'Bài toán luồng cực đại và ứng dụng',
  },
  'Advanced String Algorithms': {
    title: 'Xử lý xâu nâng cao',
    subtitle: 'Suffix Array & Suffix Automaton',
  },
};

function normalizeVietnamese(str) {
  return String(str || '')
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase();
}

function normalizeSearchText(str) {
  return normalizeVietnamese(str)
    .replace(/[^a-z0-9\s]+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

function slugifyAscii(str) {
  const s = normalizeVietnamese(str)
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');
  return s || 'section';
}

function toSafeArticleFilename(slug, usedNames) {
  let base = normalizeVietnamese(slug.replace(/\//g, '__'))
    .replace(/[^a-z0-9_-]+/g, '_')
    .replace(/_+/g, '_')
    .replace(/^_+|_+$/g, '');
  if (!base) base = 'article';
  let candidate = base;
  let idx = 2;
  while (usedNames.has(candidate)) {
    candidate = `${base}_${idx}`;
    idx += 1;
  }
  usedNames.add(candidate);
  return candidate;
}

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function decodeHtmlEntities(str) {
  return String(str)
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&nbsp;/g, ' ');
}

function stripHtmlTags(str) {
  return decodeHtmlEntities(String(str).replace(/<[^>]+>/g, ' '))
    .replace(/\s+/g, ' ')
    .trim();
}

function walkDir(dir, result = []) {
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  entries.sort((a, b) => a.name.localeCompare(b.name));
  for (const entry of entries) {
    if (entry.name === '.git' || entry.name === 'node_modules') continue;
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      walkDir(full, result);
    } else if (entry.isFile()) {
      result.push(full);
    }
  }
  return result;
}

function copyKatexVendor() {
  const srcDist = path.join(__dirname, 'node_modules/katex/dist');
  const srcCssPath = path.join(srcDist, 'katex.min.css');
  const srcFontsDir = path.join(srcDist, 'fonts');
  const dstFontsDir = path.join(VENDOR_KATEX_DIR, 'fonts');

  fs.rmSync(VENDOR_KATEX_DIR, { recursive: true, force: true });
  fs.mkdirSync(dstFontsDir, { recursive: true });

  let css = fs.readFileSync(srcCssPath, 'utf8');
  // Strip .woff and .ttf font sources, keeping only .woff2
  css = css.replace(/,url\(fonts\/[^)]+\.(?:woff|ttf)\)\s*format\("[^"]+"\)/g, '');
  fs.writeFileSync(path.join(VENDOR_KATEX_DIR, 'katex.min.css'), css, 'utf8');

  let woff2Count = 0;
  for (const file of fs.readdirSync(srcFontsDir)) {
    if (file.endsWith('.woff2')) {
      fs.copyFileSync(path.join(srcFontsDir, file), path.join(dstFontsDir, file));
      woff2Count += 1;
    }
  }
  console.log(`Copied KaTeX CSS and ${woff2Count} WOFF2 fonts to vendor/katex.`);
}

function buildSlugResolver(canonicalSlugs) {
  const lookup = new Map();
  for (const slug of canonicalSlugs) {
    const nfc = slug.normalize('NFC');
    const variants = new Set([
      nfc,
      nfc.toLowerCase(),
      `/${nfc}`,
      `/${nfc.toLowerCase()}`,
      normalizeVietnamese(nfc),
    ]);
    for (const v of variants) {
      if (!lookup.has(v)) {
        lookup.set(v, slug);
      }
    }
  }

  return function resolveWikiLink(rawHref, currentSlug = '') {
    if (!rawHref) return null;
    const trimmed = rawHref.trim();
    if (
      trimmed.startsWith('http://') ||
      trimmed.startsWith('https://') ||
      trimmed.startsWith('mailto:') ||
      trimmed.startsWith('tel:') ||
      trimmed.startsWith('vnoi://') ||
      trimmed.startsWith('selfstudy://')
    ) {
      return null;
    }
    if (trimmed.startsWith('#')) {
      return { type: 'anchor', anchor: trimmed.slice(1) };
    }

    const hashIdx = trimmed.indexOf('#');
    const pathPartRaw = hashIdx >= 0 ? trimmed.slice(0, hashIdx) : trimmed;
    const anchorPart = hashIdx >= 0 ? trimmed.slice(hashIdx + 1) : '';

    let decoded = pathPartRaw;
    try {
      decoded = decodeURIComponent(pathPartRaw);
    } catch {
      // keep raw
    }

    // Strip query string if any
    const qIdx = decoded.indexOf('?');
    if (qIdx >= 0) decoded = decoded.slice(0, qIdx);

    let normalized;
    if (decoded.startsWith('/')) {
      normalized = decoded.slice(1);
    } else if (currentSlug) {
      const baseDir = path.posix.dirname(currentSlug);
      normalized = baseDir === '.' ? decoded : path.posix.normalize(path.posix.join(baseDir, decoded));
    } else {
      normalized = decoded;
    }

    normalized = normalized.replace(/^\.\//, '').replace(/\/+$/, '').normalize('NFC');
    const withoutMd = normalized.replace(/\.md$/i, '');

    const candidates = [
      withoutMd,
      withoutMd.toLowerCase(),
      normalizeVietnamese(withoutMd),
    ];

    for (const c of candidates) {
      if (lookup.has(c)) {
        return {
          type: 'article',
          slug: lookup.get(c),
          anchor: anchorPart,
        };
      }
    }

    return { type: 'unresolved', raw: trimmed, normalized };
  };
}

function pickCategoryIcon(name) {
  const lower = name.toLowerCase();
  for (const [needle, icon] of CATEGORY_ICON_MAP) {
    if (lower.includes(needle)) return icon;
  }
  return 'article';
}

function parseFrontmatterSafe(rawMd) {
  try {
    return matter(rawMd);
  } catch {
    const match = rawMd.match(/^---\r?\n([\s\S]*?)\r?\n---\r?\n?([\s\S]*)$/);
    if (!match) {
      return { data: {}, content: rawMd };
    }
    const yamlBlock = match[1];
    const content = match[2];
    const data = {};
    for (const line of yamlBlock.split(/\r?\n/)) {
      const kv = line.match(/^([A-Za-z0-9_-]+):\s*(.*)$/);
      if (!kv) continue;
      const key = kv[1];
      let val = kv[2].trim();
      if (
        (val.startsWith("'") && val.endsWith("'") && val.length >= 2) ||
        (val.startsWith('"') && val.endsWith('"') && val.length >= 2 && val.indexOf('"', 1) === val.length - 1)
      ) {
        val = val.slice(1, -1);
      }
      data[key] = val;
    }
    return { data, content };
  }
}

function parseArticlesMd(resolveWikiLink) {
  const raw = fs.readFileSync(path.join(WIKI_DIR, 'articles.md'), 'utf8');
  const { content } = parseFrontmatterSafe(raw);
  const cleanContent = content.replace(/<!--[\s\S]*?-->/g, '');
  const lines = cleanContent.split(/\r?\n/);

  const categoriesMap = new Map();
  const categories = [];
  const articleAssignments = new Map(); // slug -> { categoryId, categoryName, groupName, difficulty, sortOrder }

  let groupName = 'Thuật toán';
  let currentCategoryName = 'Nhập môn';
  let catOrder = 0;
  let articleOrderByCat = new Map();

  function ensureCategory(name, group) {
    const key = `${group}::${name}`;
    if (!categoriesMap.has(key)) {
      catOrder += 1;
      const id = slugifyAscii(`${group === 'Thuật toán' ? '' : 'exp-'}${name}`);
      const cat = {
        id,
        name,
        groupName: group,
        sortOrder: catOrder,
        iconKey: pickCategoryIcon(name),
      };
      categoriesMap.set(key, cat);
      categories.push(cat);
      articleOrderByCat.set(id, 0);
    }
    return categoriesMap.get(key);
  }

  for (const line of lines) {
    const trimmed = line.trim();
    if (!trimmed) continue;

    const h1Match = trimmed.match(/^#\s+(.+)$/);
    if (h1Match) {
      const heading = h1Match[1].trim();
      if (heading.toLowerCase().includes('chia sẻ kinh nghiệm')) {
        groupName = 'Chia sẻ kinh nghiệm';
      }
      continue;
    }

    const h2Match = trimmed.match(/^##\s+(.+)$/);
    if (h2Match) {
      const heading = h2Match[1].trim();
      if (heading === 'Thuật toán') {
        groupName = 'Thuật toán';
      } else if (heading === 'Chia sẻ kinh nghiệm') {
        groupName = 'Chia sẻ kinh nghiệm';
      } else {
        currentCategoryName = heading;
      }
      continue;
    }

    const h3Match = trimmed.match(/^###\s+(.+)$/);
    if (h3Match) {
      currentCategoryName = h3Match[1].trim();
      continue;
    }

    const linkMatch = trimmed.match(/^[-*]\s+\[([^\]]+)\]\(([^)]+)\)/);
    if (!linkMatch) continue;

    const label = linkMatch[1];
    const href = linkMatch[2];
    const resolved = resolveWikiLink(href, '');
    if (!resolved || resolved.type !== 'article') continue;

    if (articleAssignments.has(resolved.slug)) continue;

    const stars = (label.match(/⭐/g) || []).length || 1;
    const cat = ensureCategory(currentCategoryName, groupName);
    const nextOrder = (articleOrderByCat.get(cat.id) || 0) + 1;
    articleOrderByCat.set(cat.id, nextOrder);

    articleAssignments.set(resolved.slug, {
      categoryId: cat.id,
      categoryName: cat.name,
      groupName: cat.groupName,
      difficulty: stars,
      sortOrder: nextOrder,
    });
  }

  return { categories, articleAssignments };
}

function parseRoadmapMd(resolveWikiLink) {
  const raw = fs.readFileSync(path.join(WIKI_DIR, 'roadmap.md'), 'utf8');
  const { content } = parseFrontmatterSafe(raw);
  const lines = content.split(/\r?\n/);

  const sections = [];
  let currentSection = null;
  let sortOrder = 0;

  for (const line of lines) {
    const trimmed = line.trim();
    const headingMatch = trimmed.match(/^###\s+(?:\*\*)?(.+?)(?:\*\*)?$/);
    if (headingMatch) {
      const rawTitle = headingMatch[1].replace(/\*\*/g, '').trim();
      const loc = ROADMAP_LOCALIZATION[rawTitle] || {
        title: rawTitle,
        subtitle: '',
      };
      currentSection = {
        id: slugifyAscii(rawTitle),
        title: loc.title,
        subtitle: loc.subtitle,
        articleSlugs: [],
      };
      sections.push(currentSection);
      continue;
    }

    if (!currentSection) continue;
    if (trimmed.includes('Placeholder: No corresponding article')) continue;

    const linkMatch = trimmed.match(/^[-*]\s+\[([^\]]+)\]\(([^)]+)\)/);
    if (!linkMatch) continue;

    const resolved = resolveWikiLink(linkMatch[2], '');
    if (resolved && resolved.type === 'article') {
      if (!currentSection.articleSlugs.includes(resolved.slug)) {
        currentSection.articleSlugs.push(resolved.slug);
      }
    }
  }

  return sections
    .filter((s) => s.articleSlugs.length > 0)
    .map((s) => {
      sortOrder += 1;
      return {
        id: s.id,
        title: s.title,
        subtitle: s.subtitle,
        sortOrder,
        articleSlugs: s.articleSlugs,
      };
    });
}

function getFallbackCategory(slug) {
  if (slug.startsWith('algo/math/') || slug.startsWith('algo/algebra/')) {
    return { id: 'algo-math', name: 'Toán học & Số học mở rộng', groupName: 'Thuật toán', iconKey: 'calculate' };
  }
  if (slug.startsWith('algo/')) {
    return { id: 'algo-extra', name: 'Thuật toán bổ sung', groupName: 'Thuật toán', iconKey: 'code' };
  }
  if (slug.startsWith('comp-sci/')) {
    return { id: 'comp-sci', name: 'Khoa học máy tính', groupName: 'Chuyên đề mở rộng', iconKey: 'computer' };
  }
  if (slug.startsWith('languages/cpp/')) {
    return { id: 'languages-cpp', name: 'Ngôn ngữ C++', groupName: 'Chuyên đề mở rộng', iconKey: 'terminal' };
  }
  if (slug.startsWith('translate/')) {
    return { id: 'translate', name: 'Bài dịch chuyên đề', groupName: 'Chuyên đề mở rộng', iconKey: 'translate' };
  }
  if (slug.startsWith('vnoi-magazine/')) {
    return { id: 'vnoi-magazine', name: 'Tạp chí VNOI', groupName: 'Chuyên đề mở rộng', iconKey: 'auto_stories' };
  }
  if (slug.startsWith('news-bulletin/')) {
    return { id: 'news-bulletin', name: 'Bảng tin VNOI', groupName: 'Chuyên đề mở rộng', iconKey: 'newspaper' };
  }
  if (slug.startsWith('interview/') || slug.startsWith('vnoi-interview/')) {
    return { id: 'interview-extra', name: 'Phỏng vấn & Kinh nghiệm', groupName: 'Chia sẻ kinh nghiệm', iconKey: 'mic' };
  }
  return { id: 'others', name: 'Chủ đề khác', groupName: 'Chuyên đề mở rộng', iconKey: 'folder' };
}

/**
 * Temporarily mask fenced code blocks and inline code spans so LaTeX extraction
 * never treats `$` inside code as math, then extract/render LaTeX, then restore
 * original code markdown before running markdown-it.
 */
function preprocessLatexAndProtectCode(markdown, stats) {
  const codeMasks = [];
  const maskToken = (i) => `VNOICODEMASK${i}END`;

  // 1. Mask fenced code blocks (supporting up to 3 spaces or blockquote '>' prefix)
  const lines = markdown.split(/\r?\n/);
  const outLines = [];
  let inFence = false;
  let fenceChar = '';
  let fenceLen = 0;
  let fenceBuffer = [];

  for (let i = 0; i < lines.length; i += 1) {
    const line = lines[i];
    if (!inFence) {
      const openMatch = line.match(/^([ \t]*(?:>[ \t]?)*)([`~]{3,})(.*)$/);
      if (openMatch) {
        const marker = openMatch[2];
        const info = openMatch[3];
        // Backtick info string cannot contain backticks in CommonMark
        if (!(marker[0] === '`' && info.includes('`'))) {
          inFence = true;
          fenceChar = marker[0];
          fenceLen = marker.length;
          fenceBuffer = [line];
          continue;
        }
      }
      outLines.push(line);
    } else {
      fenceBuffer.push(line);
      const closeRe = new RegExp(`^[ \\t]*(?:>[ \\t]?)*${fenceChar}{${fenceLen},}[ \\t]*$`);
      if (closeRe.test(line)) {
        const idx = codeMasks.length;
        codeMasks.push(fenceBuffer.join('\n'));
        outLines.push(maskToken(idx));
        inFence = false;
        fenceBuffer = [];
      }
    }
  }
  if (inFence && fenceBuffer.length > 0) {
    const idx = codeMasks.length;
    codeMasks.push(fenceBuffer.join('\n'));
    outLines.push(maskToken(idx));
  }

  let text = outLines.join('\n');

  // 2. Mask inline code spans (`...`, ``...``, etc.)
  text = text.replace(/(`+)([\s\S]*?)\1/g, (full) => {
    const idx = codeMasks.length;
    codeMasks.push(full);
    return maskToken(idx);
  });

  // 3. Extract and render LaTeX
  const mathItems = [];
  const makeMathPlaceholder = (html, displayMode, rawTex) => {
    const idx = mathItems.length;
    mathItems.push({ html, displayMode, rawTex });
    return displayMode ? `VNOIMATHBLOCK${idx}END` : `VNOIMATHINLINE${idx}END`;
  };

  const renderKatex = (tex, displayMode) => {
    const cleaned = tex
      .split(/\r?\n/)
      .map((l) => l.replace(/^\s*>\s?/, ''))
      .join('\n')
      .trim();
    if (!cleaned) return { html: '', cleaned };
    try {
      const html = katex.renderToString(cleaned, {
        displayMode,
        output: 'html',
        throwOnError: false,
        strict: false,
        trust: false,
      });
      if (html.includes('katex-error')) {
        stats.katexErrors += 1;
      }
      return { html, cleaned };
    } catch (err) {
      stats.katexErrors += 1;
      return { html: `<code class="math-error">${escapeHtml(cleaned)}</code>`, cleaned };
    }
  };

  // Display math $$ ... $$ (multi-line & single-line)
  text = text.replace(/(^|[^\\])\$\$([\s\S]*?[^\\])\$\$/g, (full, prefix, inner) => {
    const { html: rendered, cleaned } = renderKatex(inner, true);
    const wrapped = `<div class="math-display">${rendered}</div>`;
    const token = makeMathPlaceholder(wrapped, true, cleaned);
    return `${prefix}${token}`;
  });

  // Empty $$ $$ edge case
  text = text.replace(/(^|[^\\])\$\$\s*\$\$/g, '$1');

  // Inline math $ ... $ (single line, ignore escaped \$, ignore obvious currency like "$ 5")
  text = text.replace(/(^|[^\\$])\$(?!\s)([^\n$]*?(?:[^\s\\$]))\$(?!\$)/g, (full, prefix, inner) => {
    if (/^\d+(?:[.,]\d+)?\s+[a-zA-ZÀ-ỹ]/.test(inner)) {
      return full;
    }
    const { html: rendered, cleaned } = renderKatex(inner, false);
    return `${prefix}${makeMathPlaceholder(rendered, false, cleaned)}`;
  });

  // 4. Restore code masks back to original raw markdown for markdown-it
  text = text.replace(/VNOICODEMASK(\d+)END/g, (_, idxStr) => codeMasks[Number(idxStr)]);

  return { text, mathItems };
}

function createMarkdownRenderer(codeCounterRef) {
  const md = new MarkdownIt({
    html: true,
    linkify: false,
    typographer: false,
  });

  md.use(markdownItFootnote);

  // Spoiler container: :::spoiler [Title]
  md.use(markdownItContainer, 'spoiler', {
    validate(params) {
      return /^spoiler(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const info = tokens[idx].info.trim();
        const titleRaw = info.replace(/^spoiler\s*/i, '').trim();
        const titleHtml = titleRaw ? md.renderInline(titleRaw) : 'Xem chi tiết';
        return `<details class="vnoi-spoiler"><summary>${titleHtml}</summary><div class="spoiler-body">\n`;
      }
      return '</div></details>\n';
    },
  });

  // Callout containers: :::info, :::warning, :::danger, :::success
  for (const type of ['info', 'warning', 'danger', 'success']) {
    md.use(markdownItContainer, type, {
      validate(params) {
        return params.trim().toLowerCase() === type || params.trim().toLowerCase().startsWith(`${type} `);
      },
      render(tokens, idx) {
        if (tokens[idx].nesting === 1) {
          return `<aside class="callout callout-${type}">\n`;
        }
        return '</aside>\n';
      },
    });
  }

  // Storytelling Math & History containers
  md.use(markdownItContainer, 'story', {
    validate(params) {
      return /^story(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const titleRaw = tokens[idx].info.trim().replace(/^story\s*/i, '').trim();
        const titleHtml = titleRaw ? md.renderInline(titleRaw) : 'Câu chuyện đằng sau bài toán';
        return (
          `<section class="story-card">\n` +
          `  <div class="story-card-header">\n` +
          `    <span class="card-kicker">Câu chuyện lịch sử</span>\n` +
          `    <div class="story-card-title">${titleHtml}</div>\n` +
          `  </div>\n` +
          `  <div class="story-card-body">\n`
        );
      }
      return '  </div>\n</section>\n';
    },
  });

  md.use(markdownItContainer, 'mathematician', {
    validate(params) {
      return /^mathematician(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const infoRaw = tokens[idx].info.trim().replace(/^mathematician\s*/i, '').trim();
        const [namePart, metaPart] = infoRaw.split('|').map((s) => s.trim());
        const nameHtml = namePart ? md.renderInline(namePart) : 'Nhân vật lịch sử';
        const metaHtml = metaPart ? `<div class="bio-meta">${md.renderInline(metaPart)}</div>` : '';
        return (
          `<aside class="bio-card">\n` +
          `  <div class="bio-header">\n` +
          `    <div class="bio-badge" aria-hidden="true">✦</div>\n` +
          `    <div class="bio-title-wrap">\n` +
          `      <div class="card-kicker">Nhà toán học</div>\n` +
          `      <div class="bio-name">${nameHtml}</div>\n` +
          `      ${metaHtml}\n` +
          `    </div>\n` +
          `  </div>\n` +
          `  <div class="bio-body">\n`
        );
      }
      return '  </div>\n</aside>\n';
    },
  });

  md.use(markdownItContainer, 'figure', {
    validate(params) {
      return /^figure(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const infoRaw = tokens[idx].info.trim().replace(/^figure\s*/i, '').trim();
        const [namePart, metaPart] = infoRaw.split('|').map((s) => s.trim());
        const nameHtml = namePart ? md.renderInline(namePart) : 'Nhân vật lịch sử';
        const metaHtml = metaPart ? `<div class="bio-meta">${md.renderInline(metaPart)}</div>` : '';
        return (
          `<aside class="bio-card figure-card">\n` +
          `  <div class="bio-header">\n` +
          `    <div class="bio-badge" aria-hidden="true">❖</div>\n` +
          `    <div class="bio-title-wrap">\n` +
          `      <div class="card-kicker">Nhân vật lịch sử</div>\n` +
          `      <div class="bio-name">${nameHtml}</div>\n` +
          `      ${metaHtml}\n` +
          `    </div>\n` +
          `  </div>\n` +
          `  <div class="bio-body">\n`
        );
      }
      return '  </div>\n</aside>\n';
    },
  });

  md.use(markdownItContainer, 'source', {
    validate(params) {
      return /^source(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const titleRaw = tokens[idx].info.trim().replace(/^source\s*/i, '').trim();
        const titleHtml = titleRaw ? md.renderInline(titleRaw) : 'Chính sử & Tư liệu tham khảo';
        return (
          `<section class="source-card">\n` +
          `  <div class="source-card-header">\n` +
          `    <span class="card-kicker">Chính sử &amp; Tư liệu</span>\n` +
          `    <div class="source-card-title">${titleHtml}</div>\n` +
          `  </div>\n` +
          `  <div class="source-card-body">\n`
        );
      }
      return '  </div>\n</section>\n';
    },
  });

  md.use(markdownItContainer, 'timeline', {
    validate(params) {
      return /^timeline(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const titleRaw = tokens[idx].info.trim().replace(/^timeline\s*/i, '').trim();
        const titleHtml = titleRaw ? md.renderInline(titleRaw) : 'Dòng thời gian lịch sử';
        return (
          `<section class="timeline-card">\n` +
          `  <div class="timeline-header">\n` +
          `    <span class="card-kicker">Cột mốc thời gian</span>\n` +
          `    <div class="timeline-title">${titleHtml}</div>\n` +
          `  </div>\n` +
          `  <div class="timeline-body">\n`
        );
      }
      return '  </div>\n</section>\n';
    },
  });

  md.use(markdownItContainer, 'theorem', {
    validate(params) {
      return /^theorem(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const titleRaw = tokens[idx].info.trim().replace(/^theorem\s*/i, '').trim();
        const titleHtml = titleRaw ? md.renderInline(titleRaw) : 'Định lý & Công thức';
        return (
          `<section class="theorem-card">\n` +
          `  <div class="theorem-header">\n` +
          `    <span class="card-kicker">Định lý cốt lõi</span>\n` +
          `    <div class="theorem-title">${titleHtml}</div>\n` +
          `  </div>\n` +
          `  <div class="theorem-body">\n`
        );
      }
      return '  </div>\n</section>\n';
    },
  });

  md.use(markdownItContainer, 'example', {
    validate(params) {
      return /^example(?:\s|$)/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const titleRaw = tokens[idx].info.trim().replace(/^example\s*/i, '').trim();
        const titleHtml = titleRaw ? md.renderInline(titleRaw) : 'Ví dụ minh họa';
        return (
          `<section class="example-card">\n` +
          `  <div class="example-header">\n` +
          `    <span class="card-kicker">Thực hành từng bước</span>\n` +
          `    <div class="example-title">${titleHtml}</div>\n` +
          `  </div>\n` +
          `  <div class="example-body">\n`
        );
      }
      return '  </div>\n</section>\n';
    },
  });

  // Math interactive visualization: :::visual <id> | <Title>
  md.use(markdownItContainer, 'visual', {
    validate(params) {
      return /^visual\s+\S+/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const infoRaw = tokens[idx].info.trim().replace(/^visual\s*/i, '');
        const [idPart, titlePart] = infoRaw.split('|').map((s) => s.trim());
        const id = (idPart || '').replace(/[^a-z0-9-]/gi, '');
        codeCounterRef.visuals = codeCounterRef.visuals || [];
        codeCounterRef.visuals.push(id);
        const titleHtml = titlePart ? md.renderInline(titlePart) : 'Trực quan hóa tương tác';
        return (
          `<section class="math-visual" data-visual-id="${id}">\n` +
          `  <div class="math-visual-header"><span class="card-kicker">Trực quan hóa tương tác</span>` +
          `<div class="math-visual-title">${titleHtml}</div></div>\n` +
          `  <div class="mv-stage"></div>\n  <div class="mv-controls"></div>\n  <div class="mv-desc-wrap">\n`
        );
      }
      return '  </div>\n</section>\n';
    },
  });

  // Math example diagram: :::diagram <id> | <Caption>  (inlines content/math/diagrams/<id>.svg)
  md.use(markdownItContainer, 'diagram', {
    validate(params) {
      return /^diagram\s+\S+/i.test(params.trim());
    },
    render(tokens, idx) {
      if (tokens[idx].nesting === 1) {
        const infoRaw = tokens[idx].info.trim().replace(/^diagram\s*/i, '');
        const [idPart, capPart] = infoRaw.split('|').map((s) => s.trim());
        const id = (idPart || '').replace(/[^a-z0-9-]/gi, '');
        const svgPath = path.join(CONTENT_DIR, 'math/diagrams', `${id}.svg`);
        let svg = '';
        if (fs.existsSync(svgPath)) {
          svg = fs.readFileSync(svgPath, 'utf8').replace(/<\?xml[^>]*\?>/g, '').trim();
          codeCounterRef.diagrams = (codeCounterRef.diagrams || 0) + 1;
        } else {
          codeCounterRef.missingDiagrams = codeCounterRef.missingDiagrams || [];
          codeCounterRef.missingDiagrams.push(id);
          svg = `<div class="math-error">Thiếu sơ đồ ${id}</div>`;
        }
        const capHtml = capPart ? md.renderInline(capPart) : '';
        return `<figure class="math-diagram" data-diagram-id="${id}">\n${svg}\n<figcaption>${capHtml}</figcaption>\n</figure>\n<div class="mv-diagram-end">\n`;
      }
      return '</div>\n';
    },
  });

  // Transform Wiki.js trailing blockquote classes {.is-info} etc. and > [!NOTE] alerts
  md.core.ruler.after('block', 'vnoi_blockquote_callouts', (state) => {
    const tokens = state.tokens;
    for (let i = 0; i < tokens.length; i += 1) {
      if (tokens[i].type !== 'blockquote_open') continue;

      let depth = 1;
      let closeIdx = -1;
      for (let j = i + 1; j < tokens.length; j += 1) {
        if (tokens[j].type === 'blockquote_open') depth += 1;
        else if (tokens[j].type === 'blockquote_close') {
          depth -= 1;
          if (depth === 0) {
            closeIdx = j;
            break;
          }
        }
      }
      if (closeIdx === -1) continue;

      let calloutType = null;

      // Check GitHub-style alert [!NOTE], [!TIP], [!IMPORTANT], [!WARNING], [!CAUTION]
      for (let k = i + 1; k < closeIdx; k += 1) {
        if (tokens[k].type === 'inline' && tokens[k].content) {
          const alertMatch = tokens[k].content.match(/^\[!(NOTE|TIP|IMPORTANT|WARNING|CAUTION)\]\s*\n?/i);
          if (alertMatch) {
            calloutType = alertMatch[1].toLowerCase();
            tokens[k].content = tokens[k].content.slice(alertMatch[0].length);
          }
          break;
        }
      }

      // Check Wiki.js trailing {.is-info}, {.is-warning}, {.is-success}, {.is-danger}
      if (!calloutType && closeIdx + 1 < tokens.length) {
        if (
          tokens[closeIdx + 1].type === 'paragraph_open' &&
          tokens[closeIdx + 2]?.type === 'inline'
        ) {
          const m = tokens[closeIdx + 2].content.trim().match(/^\{\.is-(info|warning|danger|success)\}$/i);
          if (m) {
            calloutType = m[1].toLowerCase();
            tokens[closeIdx + 1].hidden = true;
            tokens[closeIdx + 2].content = '';
            tokens[closeIdx + 2].hidden = true;
            if (tokens[closeIdx + 3]?.type === 'paragraph_close') {
              tokens[closeIdx + 3].hidden = true;
            }
          }
        }
      }

      if (calloutType) {
        tokens[i].tag = 'aside';
        tokens[i].attrSet('class', `callout callout-${calloutType}`);
        tokens[closeIdx].tag = 'aside';
      }
    }
  });

  // Custom fence renderer matching exact contract
  md.renderer.rules.fence = (tokens, idx) => {
    const token = tokens[idx];
    const rawInfo = (token.info || '').trim();
    let hasLineNumbers = false;
    let langToken = rawInfo;

    if (langToken.endsWith('=')) {
      hasLineNumbers = true;
      langToken = langToken.slice(0, -1).trim();
    } else if (langToken.endsWith('!')) {
      hasLineNumbers = false;
      langToken = langToken.slice(0, -1).trim();
    }
    langToken = langToken.split(/\s+/)[0].toLowerCase();

    const mapped = LANG_MAP.get(langToken);
    let hljsLang = mapped?.id || langToken || 'plaintext';
    let langLabel = mapped?.label || (langToken ? langToken.toUpperCase() : 'Code');

    if (!hljs.getLanguage(hljsLang)) {
      hljsLang = 'plaintext';
      if (!mapped) langLabel = langToken ? langToken.toUpperCase() : 'Code';
    }

    const codeText = token.content;
    let highlighted;
    try {
      if (hljsLang === 'plaintext') {
        highlighted = escapeHtml(codeText);
      } else {
        highlighted = hljs.highlight(codeText, {
          language: hljsLang,
          ignoreIllegals: true,
        }).value;
      }
    } catch {
      highlighted = escapeHtml(codeText);
    }

    let innerHtml = highlighted;
    if (hasLineNumbers) {
      const lines = highlighted.split('\n');
      if (lines.length > 1 && lines[lines.length - 1] === '') {
        lines.pop();
      }
      innerHtml = lines
        .map((line, i) => `<span class="line-num" aria-hidden="true">${i + 1}</span>${line}`)
        .join('\n');
    }

    const codeId = `code-${codeCounterRef.count}`;
    codeCounterRef.count += 1;

    const preClasses = [`hljs`, `language-${escapeHtml(hljsLang)}`];
    if (hasLineNumbers) preClasses.push('has-line-numbers');

    return (
      `<div class="code-block">\n` +
      `  <div class="code-header">\n` +
      `    <span class="code-lang">${escapeHtml(langLabel)}</span>\n` +
      `    <button type="button" class="copy-btn" data-copy-target="${codeId}">Sao chép</button>\n` +
      `  </div>\n` +
      `  <div class="code-scroll"><pre id="${codeId}" class="${preClasses.join(' ')}"><code>${innerHtml}</code></pre></div>\n` +
      `</div>\n`
    );
  };

  // Wrap markdown tables in .table-wrap
  md.renderer.rules.table_open = () => '<div class="table-wrap"><table>\n';
  md.renderer.rules.table_close = () => '</table></div>\n';

  return md;
}

function resolveMediaPath(rawSrc, currentSlug, mediaMap) {
  if (!rawSrc) return null;
  const trimmed = rawSrc.trim();
  if (
    trimmed.startsWith('http://') ||
    trimmed.startsWith('https://') ||
    trimmed.startsWith('data:') ||
    trimmed.startsWith('/assets/wiki/media/')
  ) {
    return trimmed;
  }

  let decoded = trimmed;
  try {
    decoded = decodeURIComponent(trimmed);
  } catch {
    // keep raw
  }
  const qIdx = decoded.indexOf('?');
  if (qIdx >= 0) decoded = decoded.slice(0, qIdx);

  const candidates = [trimmed, decoded, trimmed.toLowerCase(), decoded.toLowerCase()];
  if (!decoded.startsWith('/') && currentSlug) {
    const baseDir = path.posix.dirname(currentSlug);
    const joined = baseDir === '.' ? decoded : path.posix.normalize(path.posix.join(baseDir, decoded));
    candidates.push(joined, `/${joined}`, joined.toLowerCase(), `/${joined.toLowerCase()}`);
  }
  if (decoded.startsWith('./')) {
    const stripped = decoded.slice(2);
    candidates.push(stripped, `/${stripped}`, stripped.toLowerCase(), `/${stripped.toLowerCase()}`);
  }

  for (const c of candidates) {
    if (mediaMap[c]) return mediaMap[c];
  }
  return null;
}

function postProcessHtml(html, mathItems, slug, resolveWikiLink, mediaMap, stats, referencedMedia) {
  // 1. Protect code blocks before text transformations
  let result = html;
  const codeBlockHolders = [];
  result = result.replace(/<div class="code-block">[\s\S]*?<\/div>\s*<\/div>/g, (m) => {
    const idx = codeBlockHolders.length;
    codeBlockHolders.push(m);
    return `VNOIRENDEREDCODE${idx}END`;
  });

  // 2. Replace <big>:new:</big> and :new: outside code blocks
  result = result.replace(/<big>\s*:new:\s*<\/big>|:new:/gi, '<span class="badge-new">Mới</span>');

  // 3. Wrap any raw HTML <table> not already inside .table-wrap
  result = result.replace(/(?<!<div class="table-wrap">)(<table\b[\s\S]*?<\/table>)/gi, (m, tbl, offset, full) => {
    const before = full.slice(Math.max(0, offset - 32), offset);
    if (before.includes('class="table-wrap"')) return tbl;
    return `<div class="table-wrap">${tbl}</div>`;
  });

  // 4. Generate deterministic ASCII heading IDs for h1-h3 and collect TOC (using clean rawTex before KaTeX HTML restoration)
  const toc = [];
  const usedHeadingIds = new Map();
  result = result.replace(/<h([1-3])([^>]*)>([\s\S]*?)<\/h\1>/gi, (full, levelStr, attrs, inner) => {
    const level = Number(levelStr);
    const withReadableMath = inner
      .replace(/VNOIMATH(?:BLOCK|INLINE)(\d+)END/g, (_, idx) => ` ${mathItems[Number(idx)].rawTex} `);
    const titleText = stripHtmlTags(withReadableMath) || `Mục ${toc.length + 1}`;

    let baseId = slugifyAscii(titleText);
    const existingCount = usedHeadingIds.get(baseId) || 0;
    usedHeadingIds.set(baseId, existingCount + 1);
    const finalId = existingCount === 0 ? baseId : `${baseId}-${existingCount + 1}`;

    toc.push({ id: finalId, level, title: titleText });

    const cleanedAttrs = attrs.replace(/\s+id=(?:"[^"]*"|'[^']*')/gi, '');
    return `<h${level}${cleanedAttrs} id="${finalId}">${inner}</h${level}>`;
  });

  // 5. Extract plain text & summary before KaTeX HTML injection (with readable rawTex)
  const readableForSearch = result
    .replace(/<svg\b[\s\S]*?<\/svg>/gi, ' ')
    .replace(/VNOIRENDEREDCODE(\d+)END/g, ' ')
    .replace(/VNOIMATH(?:BLOCK|INLINE)(\d+)END/g, (_, idx) => ` ${mathItems[Number(idx)].rawTex} `);

  // 6. Restore KaTeX placeholders
  result = result.replace(/<p>\s*VNOIMATHBLOCK(\d+)END\s*<\/p>/g, (_, idx) => mathItems[Number(idx)].html);
  result = result.replace(/VNOIMATHBLOCK(\d+)END/g, (_, idx) => mathItems[Number(idx)].html);
  result = result.replace(/VNOIMATHINLINE(\d+)END/g, (_, idx) => mathItems[Number(idx)].html);

  // 7. Rewrite <a href="..."> links
  result = result.replace(/<a\b([^>]*?)href=(["'])([^"']*)\2([^>]*)>/gi, (full, before, quote, href, after) => {
    const trimmed = href.trim();
    if (/^(?:https?:|mailto:|tel:)/i.test(trimmed)) {
      const attrs = `${before}${after}`;
      let updated = full;
      if (!/\bdata-external\b/i.test(attrs)) {
        updated = updated.replace(/<a\b/i, '<a data-external="true"');
      }
      if (/\bclass=(["'])/i.test(attrs)) {
        updated = updated.replace(/\bclass=(["'])([^"']*)\1/i, (_, q, cls) =>
          cls.includes('external-link') ? `class=${q}${cls}${q}` : `class=${q}${cls} external-link${q}`
        );
      } else {
        updated = updated.replace(/<a\b/i, '<a class="external-link"');
      }
      return updated;
    }

    const resolved = resolveWikiLink(trimmed, slug);
    if (!resolved) return full;

    if (resolved.type === 'anchor') {
      return full;
    }

    if (resolved.type === 'article') {
      const anchorSuffix = resolved.anchor ? `#${slugifyAscii(decodeURIComponentSafe(resolved.anchor))}` : '';
      const newHref = `selfstudy://article/${resolved.slug}${anchorSuffix}`;
      return `<a${before}href=${quote}${escapeHtml(newHref)}${quote}${after}>`;
    }

    // Might be a link to an uploaded media/pdf asset
    const asMedia = resolveMediaPath(trimmed, slug, mediaMap);
    if (asMedia) {
      if (asMedia.startsWith('/assets/wiki/media/')) referencedMedia.add(asMedia);
      return `<a${before}href=${quote}${escapeHtml(asMedia)}${quote}${after}>`;
    }

    stats.brokenLinks.push({ article: slug, href: trimmed });
    return full;
  });

  // 8. Rewrite <img src="..."> and <video>/<source src="...">
  result = result.replace(/<img\b([^>]*?)src=(["'])([^"']*)\2([^>]*)>/gi, (full, before, quote, src, after) => {
    const resolvedMedia = resolveMediaPath(src, slug, mediaMap);
    let newSrc = src;
    if (resolvedMedia) {
      newSrc = resolvedMedia;
      if (newSrc.startsWith('/assets/wiki/media/')) referencedMedia.add(newSrc);
    } else if (!/^(?:https?:|data:)/i.test(src.trim())) {
      stats.missingMedia.push({ article: slug, src: src.trim() });
    }

    let tag = `<img${before}src=${quote}${escapeHtml(newSrc)}${quote}${after}>`;
    if (!/\bloading=/i.test(tag)) {
      tag = tag.replace(/<img\b/i, '<img loading="lazy"');
    }
    if (!/\bdecoding=/i.test(tag)) {
      tag = tag.replace(/<img\b/i, '<img decoding="async"');
    }
    return tag;
  });

  result = result.replace(/<(video|source)\b([^>]*?)src=(["'])([^"']*)\3([^>]*)>/gi, (full, tagName, before, quote, src, after) => {
    const resolvedMedia = resolveMediaPath(src, slug, mediaMap);
    let newSrc = src;
    if (resolvedMedia) {
      newSrc = resolvedMedia;
      if (newSrc.startsWith('/assets/wiki/media/')) referencedMedia.add(newSrc);
    } else if (!/^(?:https?:|data:)/i.test(src.trim())) {
      stats.missingMedia.push({ article: slug, src: src.trim() });
    }
    return `<${tagName}${before}src=${quote}${escapeHtml(newSrc)}${quote}${after}>`;
  });

  // Restore rendered code blocks
  result = result.replace(/VNOIRENDEREDCODE(\d+)END/g, (_, idx) => codeBlockHolders[Number(idx)]);

  return { html: result, toc, readableForSearch };
}

function decodeURIComponentSafe(str) {
  try {
    return decodeURIComponent(str);
  } catch {
    return str;
  }
}

function levelDisplayLabel(level) {
  switch ((level || '').toLowerCase()) {
    case 'thcs':
      return 'THCS • Lớp 6–9';
    case 'thpt':
      return 'THPT • Lớp 10–12';
    case 'university':
      return 'Đại học';
    case 'dinh':
      return 'Nhà Đinh • 968–980';
    case 'tien-le':
      return 'Tiền Lê • 980–1009';
    case 'ly':
      return 'Nhà Lý • 1009–1225';
    case 'tran':
      return 'Nhà Trần • 1225–1400';
    case 'ho-minh':
      return 'Hồ và thời Minh thuộc';
    case 'le-so':
      return 'Lam Sơn và Lê sơ';
    case 'mac-trinh-nguyen':
      return 'Mạc, Trịnh–Nguyễn';
    case 'tay-son':
      return 'Tây Sơn';
    case 'nguyen':
      return 'Nhà Nguyễn';
    case 'qing-khai-quoc':
      return 'Thanh • Khai quốc (1616–1661)';
    case 'qing-thinh-the':
      return 'Khang – Ung – Càn (1661–1796)';
    case 'qing-the-che':
      return 'Thể chế & Văn hóa Thanh';
    case 'qing-khung-hoang':
      return 'Thanh • Khủng hoảng (1796–1864)';
    case 'qing-tu-cuong':
      return 'Tự Cường & Duy Tân (1861–1901)';
    case 'qing-sup-do':
      return 'Thanh mạt & Tân Hợi (1901–1912)';
    default:
      return '';
  }
}

function levelSearchTokens(level) {
  switch ((level || '').toLowerCase()) {
    case 'thcs':
      return 'thcs cap 2 trung hoc co so junior high lop 6 7 8 9';
    case 'thpt':
      return 'thpt cap 3 trung hoc pho thong high school lop 10 11 12';
    case 'university':
      return 'dai hoc university cao dang';
    case 'dinh':
      return 'nha dinh dai co viet dinh bo linh dinh tien hoang hoa lu';
    case 'tien-le':
      return 'nha tien le le hoan le dai hanh duong van nga hoa lu';
    case 'ly':
      return 'nha ly dai viet thang long ly thai to ly thuong kiet';
    case 'tran':
      return 'nha tran dai viet dong a tran hung dao tran nhan tong mong nguyen';
    case 'ho-minh':
      return 'nha ho ho quy ly minh thuoc';
    case 'le-so':
      return 'lam son le so';
    case 'mac-trinh-nguyen':
      return 'nha mac le trung hung chua trinh chua nguyen';
    case 'tay-son':
      return 'tay son quang trung';
    case 'nguyen':
      return 'nha nguyen trieu nguyen';
    case 'qing-khai-quoc':
      return 'nha thanh dai thanh trung quoc qing dynasty man chau manchu nurhaci no nhi cap xich hau kim bat ky eight banners hoang thai cuc son hai quan da nhi con thuan tri trinh thanh cong dai loan';
    case 'qing-thinh-the':
      return 'nha thanh dai thanh trung quoc qing dynasty khang hy kangxi ung chinh yongzheng can long qianlong tam phien ni bo so nerchinsk quan co xu thap toan vo cong tu kho toan thu macartney hoa than he shen';
    case 'qing-the-che':
      return 'nha thanh dai thanh trung quoc qing dynasty the che khoa cu bat co ly phien vien quang chau thap tam hanh canton system hong lau mong kinh kich tu cam thanh vien minh vien khao cu hoc';
    case 'qing-khung-hoang':
      return 'nha thanh dai thanh trung quoc qing dynasty bach lien giao nha phien opium war lam tac tu dieu uoc nam kinh thai binh thien quoc taiping hong tu toan tang quoc phien ly hong chuong tu hi cixi';
    case 'qing-tu-cuong':
      return 'nha thanh dai thanh trung quoc qing dynasty dong tri trung hung duong vu tu cuong self strengthening phap thanh giap ngo 1894 ma quan shimonoseki bien phap mau tuat khang huu vi luong khai sieu nghia hoa doan boxer tan suu';
    case 'qing-sup-do':
      return 'nha thanh dai thanh trung quoc qing dynasty thanh mat tan chinh bai bo khoa cu lap hien ton trung son sun yat sen dong minh hoi vu xuong cach mang tan hoi xinhai 1911 vien the khai yuan shikai pho nghi puyi';
    default:
      return '';
  }
}

function buildStoryHeroHtml({ title, subtitle, level, era, mathematician, subjectId }) {
  if (!level && !era && !mathematician) return '';
  const levelLabel = levelDisplayLabel(level);
  const levelClass = level ? `level-${escapeHtml(level.toLowerCase())}` : '';
  const badges = [];
  if (levelLabel) {
    badges.push(`<span class="level-pill ${levelClass}">${escapeHtml(levelLabel)}</span>`);
  }
  if (era) {
    badges.push(`<span class="era-pill">${escapeHtml(era)}</span>`);
  }
  const subtitleHtml = subtitle
    ? `<p class="story-hero-subtitle">${escapeHtml(subtitle)}</p>`
    : '';
  const authorLabel = subjectId === 'history' ? 'Nhân vật tiêu biểu' : 'Nhân vật chính';
  const authorHtml = mathematician
    ? `<div class="story-hero-author">${authorLabel}: <strong>${escapeHtml(mathematician)}</strong></div>`
    : '';

  return `<header class="story-hero">\n` +
    `  <div class="story-hero-meta">${badges.join('')}</div>\n` +
    `  <h1>${escapeHtml(title)}</h1>\n` +
    `  ${subtitleHtml}\n` +
    `  ${authorHtml}\n` +
    `</header>\n`;
}

function buildHtmlDocument(title, bodyHtml, vizInfo = {}) {
  const usesViz = (vizInfo.visuals && vizInfo.visuals.length > 0) || vizInfo.diagrams > 0;
  const vizCss = usesViz ? `\n  <link rel="stylesheet" href="/assets/wiki/reader/math-visuals.css">` : '';
  const vizJs = vizInfo.visuals && vizInfo.visuals.length > 0
    ? `\n  <script defer src="/assets/wiki/reader/math-visuals-core.js"></script>` +
      `\n  <script defer src="/assets/wiki/reader/math-visuals-${vizInfo.pack}.js"></script>`
    : '';
  return `<!DOCTYPE html>
<html lang="vi" data-theme="light">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover, interactive-widget=resizes-content">
  <meta name="color-scheme" content="light dark">
  <meta name="theme-color" media="(prefers-color-scheme: light)" content="#ffffff">
  <meta name="theme-color" media="(prefers-color-scheme: dark)" content="#11161f">
  <title>${escapeHtml(title)}</title>
  <link rel="stylesheet" href="/assets/wiki/vendor/katex/katex.min.css">
  <link rel="stylesheet" href="/assets/wiki/reader/reader.css">${vizCss}
  <script defer src="/assets/wiki/reader/reader.js"></script>${vizJs}
</head>
<body>
  <article class="vnoi-article">
${bodyHtml}
  </article>
</body>
</html>
`;
}

function extractSummaryAndPlainText(readableHtml, description) {
  const plainRaw = stripHtmlTags(readableHtml);
  const plainTextNormalized = normalizeSearchText(plainRaw);

  let summary = (description || '').trim();
  if (!summary) {
    const pMatches = [...readableHtml.matchAll(/<p>([\s\S]*?)<\/p>/gi)];
    for (const m of pMatches) {
      const candidate = stripHtmlTags(m[1]);
      if (candidate.length >= 25) {
        summary = candidate.length > 220 ? `${candidate.slice(0, 217).trimEnd()}...` : candidate;
        break;
      }
    }
    if (!summary) {
      summary = plainRaw.length > 220 ? `${plainRaw.slice(0, 217).trimEnd()}...` : plainRaw;
    }
  }

  const wordCount = plainRaw ? plainRaw.split(/\s+/).filter(Boolean).length : 0;
  return { summary, plainTextNormalized, wordCount };
}

function getDirSizeBytes(dir) {
  let total = 0;
  for (const file of walkDir(dir)) {
    total += fs.statSync(file).size;
  }
  return total;
}

function pruneUnreferencedMedia(mediaDir, referencedMedia) {
  let prunedCount = 0;
  let prunedBytes = 0;
  const files = walkDir(mediaDir);
  for (const file of files) {
    const relPosix = path.relative(mediaDir, file).split(path.sep).join('/');
    const url = `/assets/wiki/media/${relPosix}`;
    if (!referencedMedia.has(url)) {
      prunedBytes += fs.statSync(file).size;
      fs.unlinkSync(file);
      prunedCount += 1;
    }
  }

  function removeEmptyDirs(dir) {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      if (entry.isDirectory()) {
        removeEmptyDirs(path.join(dir, entry.name));
      }
    }
    if (dir !== mediaDir && fs.readdirSync(dir).length === 0) {
      fs.rmdirSync(dir);
    }
  }
  removeEmptyDirs(mediaDir);
  return { prunedCount, prunedBytes };
}

function loadSubjectsAndCustomContent() {
  let subjects = [];
  if (fs.existsSync(SUBJECTS_PATH)) {
    subjects = JSON.parse(fs.readFileSync(SUBJECTS_PATH, 'utf8'));
  }

  const customEntries = []; // { subjectId, slug, absPath }
  const customCategories = [];
  const customRoadmapSections = [];
  const customArticleAssignments = new Map();

  for (const subject of subjects) {
    const subjectDir = path.join(CONTENT_DIR, subject.id);
    const manifestPath = path.join(subjectDir, 'manifest.json');
    if (!fs.existsSync(manifestPath)) continue;

    const manifest = JSON.parse(fs.readFileSync(manifestPath, 'utf8'));
    const catById = new Map();
    for (const cat of manifest.categories || []) {
      const normalizedCat = {
        id: cat.id,
        subjectId: subject.id,
        name: cat.name,
        groupName: cat.groupName || subject.name,
        sortOrder: cat.sortOrder ?? 0,
        iconKey: cat.iconKey || 'category',
      };
      customCategories.push(normalizedCat);
      catById.set(normalizedCat.id, normalizedCat);
    }

    for (const section of manifest.roadmapSections || []) {
      customRoadmapSections.push({
        id: section.id,
        subjectId: subject.id,
        title: section.title,
        subtitle: section.subtitle || '',
        sortOrder: section.sortOrder ?? 0,
        articleSlugs: section.articleSlugs || [],
      });
    }

    const mdFiles = walkDir(subjectDir).filter((f) => f.endsWith('.md'));
    for (const absPath of mdFiles) {
      const rel = path.relative(subjectDir, absPath).split(path.sep).join('/');
      const slug = `${subject.id}/${rel.replace(/\.md$/i, '')}`.normalize('NFC');
      customEntries.push({ subjectId: subject.id, slug, absPath, catById });
    }
  }

  return {
    subjects,
    customEntries,
    customCategories,
    customRoadmapSections,
  };
}

function main() {
  if (!fs.existsSync(WIKI_DIR)) {
    console.error(`Missing vnoi_wiki at ${WIKI_DIR}`);
    process.exit(1);
  }

  // 1. Optimize media via Python script
  execFileSync('python3', [path.join(__dirname, 'optimize_media.py')], {
    stdio: 'inherit',
  });
  const mediaMap = JSON.parse(fs.readFileSync(MEDIA_MAP_PATH, 'utf8'));

  const historyMediaDir = path.join(CONTENT_DIR, 'history/media');
  if (fs.existsSync(historyMediaDir)) {
    fs.cpSync(historyMediaDir, path.join(ASSETS_WIKI_DIR, 'media/history'), { recursive: true });
  }

  // 2. Copy KaTeX vendor CSS & WOFF2 fonts
  copyKatexVendor();

  // 2b. Copy the hand-maintained reader shell into the pack so the
  // downloaded wiki/ tree is self-contained (no-op when out == assets).
  if (fs.existsSync(READER_SHELL_DIR)) {
    const readerDest = path.join(ASSETS_WIKI_DIR, 'reader');
    if (path.resolve(readerDest) !== path.resolve(READER_SHELL_DIR)) {
      fs.rmSync(readerDest, { recursive: true, force: true });
      fs.cpSync(READER_SHELL_DIR, readerDest, { recursive: true });
      console.log(`Copied reader shell to ${readerDest}.`);
    }
  }

  // 3. Clean & prepare output articles dir
  fs.rmSync(ARTICLES_OUT_DIR, { recursive: true, force: true });
  fs.mkdirSync(ARTICLES_OUT_DIR, { recursive: true });

  // 4. Discover custom subject content + VNOI Wiki .md files
  const {
    subjects,
    customEntries,
    customCategories,
    customRoadmapSections,
  } = loadSubjectsAndCustomContent();

  const allVnoiMdFiles = walkDir(WIKI_DIR)
    .filter((f) => f.endsWith('.md'))
    .filter((f) => {
      const rel = path.relative(WIKI_DIR, f).split(path.sep).join('/');
      return !EXCLUDED_META_FILES.has(rel);
    });

  const mdEntries = new Map(); // slug -> { subjectId, absPath, customCatMap? }
  for (const entry of customEntries) {
    mdEntries.set(entry.slug, entry);
  }
  for (const absPath of allVnoiMdFiles) {
    const rel = path.relative(WIKI_DIR, absPath).split(path.sep).join('/');
    const slug = rel.replace(/\.md$/i, '').normalize('NFC');
    if (!mdEntries.has(slug)) {
      mdEntries.set(slug, { subjectId: 'dsa', absPath });
    }
  }

  const resolveWikiLink = buildSlugResolver([...mdEntries.keys()]);

  // 5. Parse VNOI articles.md & roadmap.md (under subjectId = 'dsa')
  const { categories: vnoiCategoriesRaw, articleAssignments } = parseArticlesMd(resolveWikiLink);
  const vnoiCategories = vnoiCategoriesRaw.map((c) => ({
    ...c,
    subjectId: 'dsa',
  }));
  const vnoiRoadmapSections = parseRoadmapMd(resolveWikiLink).map((s) => ({
    ...s,
    subjectId: 'dsa',
  }));

  const categories = [...customCategories, ...vnoiCategories];
  const roadmapSections = [...customRoadmapSections, ...vnoiRoadmapSections];

  const categoryById = new Map(categories.map((c) => [c.id, c]));
  const fallbackOrderByCat = new Map();

  // 6. Process every article
  const usedFilenames = new Set();
  const referencedMedia = new Set();
  const articles = [];
  const stats = {
    brokenLinks: [],
    missingMedia: [],
    katexErrors: 0,
    katexWarnings: 0,
  };

  for (const [slug, entry] of mdEntries.entries()) {
    const { subjectId, absPath } = entry;
    const rawMd = fs.readFileSync(absPath, 'utf8');
    const parsed = parseFrontmatterSafe(rawMd);
    const fm = parsed.data || {};
    let bodyMd = parsed.content || '';

    // Determine title
    let title = typeof fm.title === 'string' ? fm.title.trim() : '';
    if (!title) {
      const h1Match = bodyMd.match(/^#\s+(.+)$/m);
      if (h1Match) {
        title = h1Match[1].replace(/[*_`]/g, '').trim();
      } else {
        title = path.posix.basename(slug).replace(/[-_]+/g, ' ');
      }
    }

    const subtitle = typeof fm.subtitle === 'string' ? fm.subtitle.trim() : '';
    const description = typeof fm.description === 'string' ? fm.description.trim() : '';
    const level = typeof fm.level === 'string' ? fm.level.trim().toLowerCase() : '';
    const era = typeof fm.era === 'string' ? fm.era.trim() : '';
    const figure = typeof fm.figure === 'string' ? fm.figure.trim() : '';
    const mathematician =
      (typeof fm.mathematician === 'string' ? fm.mathematician.trim() : '') || figure;

    let tags = [];
    if (Array.isArray(fm.tags)) {
      tags = fm.tags.map((t) => String(t).trim()).filter(Boolean);
    } else if (typeof fm.tags === 'string' && fm.tags.trim()) {
      tags = fm.tags
        .split(',')
        .map((t) => t.trim())
        .filter(Boolean);
    }

    // Category assignment: frontmatter categoryId (custom subjects), articles.md (VNOI), or fallback
    let assignment = null;
    if (typeof fm.categoryId === 'string' && fm.categoryId.trim() && categoryById.has(fm.categoryId.trim())) {
      const cat = categoryById.get(fm.categoryId.trim());
      assignment = {
        categoryId: cat.id,
        categoryName: cat.name,
        groupName: cat.groupName,
        difficulty: Number(fm.difficulty) || 1,
        sortOrder: Number(fm.sortOrder) || 1,
      };
    } else {
      assignment = articleAssignments.get(slug);
    }

    if (!assignment) {
      const fb = getFallbackCategory(slug);
      if (!categoryById.has(fb.id)) {
        const newCat = {
          id: fb.id,
          subjectId,
          name: fb.name,
          groupName: fb.groupName,
          sortOrder: categories.length + 1,
          iconKey: fb.iconKey,
        };
        categories.push(newCat);
        categoryById.set(fb.id, newCat);
      }
      const nextSort = (fallbackOrderByCat.get(fb.id) || 0) + 1;
      fallbackOrderByCat.set(fb.id, nextSort);
      assignment = {
        categoryId: fb.id,
        categoryName: fb.name,
        groupName: fb.groupName,
        difficulty: Number(fm.difficulty) || 1,
        sortOrder: 1000 + nextSort,
      };
    }

    const heroHtml = buildStoryHeroHtml({
      title,
      subtitle,
      level,
      era,
      mathematician,
      subjectId,
    });
    if (heroHtml) {
      // Remove duplicate leading H1 if present since .story-hero renders the H1
      bodyMd = bodyMd.replace(/^\s*#\s+[^\r\n]+\r?\n+/, '');
    }

    // Render pipeline
    const codeCounterRef = { count: 0, visuals: [], diagrams: 0, missingDiagrams: [] };
    const packMatch = slug.match(/^math\/(thcs|thpt|university)\//);
    const vizPack = packMatch ? (packMatch[1] === 'university' ? 'uni' : packMatch[1]) : '';
    const md = createMarkdownRenderer(codeCounterRef);
    const { text: preprocessedMd, mathItems } = preprocessLatexAndProtectCode(bodyMd, stats);
    const renderedHtml = md.render(preprocessedMd);
    const { html: finalBodyHtml, toc, readableForSearch } = postProcessHtml(
      renderedHtml,
      mathItems,
      slug,
      resolveWikiLink,
      mediaMap,
      stats,
      referencedMedia
    );

    const safeFileName = toSafeArticleFilename(slug, usedFilenames);
    for (const id of codeCounterRef.missingDiagrams) stats.missingMedia.push({ article: slug, src: `diagram:${id}` });
    stats.visuals = (stats.visuals || 0) + codeCounterRef.visuals.length;
    stats.diagrams = (stats.diagrams || 0) + codeCounterRef.diagrams;
    const fullHtml = buildHtmlDocument(title, `${heroHtml}${finalBodyHtml}`, {
      visuals: codeCounterRef.visuals,
      diagrams: codeCounterRef.diagrams,
      pack: vizPack,
    });
    fs.writeFileSync(path.join(ARTICLES_OUT_DIR, `${safeFileName}.html`), fullHtml, 'utf8');

    const { summary, plainTextNormalized: basePlain, wordCount } = extractSummaryAndPlainText(
      readableForSearch,
      description || subtitle
    );
    const extraSearchTokens = normalizeSearchText(
      [subtitle, levelSearchTokens(level), era, mathematician, tags.join(' ')].filter(Boolean).join(' ')
    );
    const plainTextNormalized = [basePlain, extraSearchTokens].filter(Boolean).join(' ').trim();
    const readingMinutes = Math.max(1, Math.ceil(wordCount / 200 + codeCounterRef.count * 0.5));

    articles.push({
      slug,
      subjectId,
      title,
      titleNormalized: normalizeSearchText(title),
      description: description || subtitle,
      summary,
      categoryId: assignment.categoryId,
      categoryName: assignment.categoryName,
      groupName: assignment.groupName,
      level,
      era,
      mathematician,
      difficulty: assignment.difficulty,
      sortOrder: assignment.sortOrder,
      htmlAssetPath: `wiki/articles/${safeFileName}.html`,
      readingMinutes,
      tags,
      toc,
      plainTextNormalized,
    });
  }

  // Prune unreferenced media files from assets/wiki/media/
  const mediaDir = path.join(ASSETS_WIKI_DIR, 'media');
  const { prunedCount, prunedBytes } = pruneUnreferencedMedia(mediaDir, referencedMedia);

  // Sort articles cleanly by category sortOrder, then article sortOrder, then title
  const catOrderLookup = new Map(categories.map((c) => [c.id, c.sortOrder]));
  articles.sort((a, b) => {
    const ca = catOrderLookup.get(a.categoryId) ?? 9999;
    const cb = catOrderLookup.get(b.categoryId) ?? 9999;
    if (ca !== cb) return ca - cb;
    if (a.sortOrder !== b.sortOrder) return a.sortOrder - b.sortOrder;
    return a.title.localeCompare(b.title, 'vi');
  });

  const seed = {
    seedVersion: 7,
    generatedAt: new Date().toISOString(),
    subjects,
    categories,
    roadmapSections,
    articles,
  };

  const jsonStr = JSON.stringify(seed);
  const gzBuffer = zlib.gzipSync(Buffer.from(jsonStr, 'utf8'), { level: 9 });
  fs.writeFileSync(SEED_OUT_PATH, gzBuffer);

  const mediaBytes = getDirSizeBytes(mediaDir);
  const articlesBytes = getDirSizeBytes(ARTICLES_OUT_DIR);
  const totalAssetsBytes = getDirSizeBytes(ASSETS_WIKI_DIR);

  const mathBrokenLinks = stats.brokenLinks.filter((b) => b.article.startsWith('math/'));
  const historyBrokenLinks = stats.brokenLinks.filter((b) => b.article.startsWith('history/'));

  console.log('\n=== Self-Study Wiki Build Summary ===');
  console.log(`Subjects count           : ${subjects.length}`);
  console.log(`Total articles processed : ${articles.length} (Math: ${articles.filter((a) => a.subjectId === 'math').length}, History: ${articles.filter((a) => a.subjectId === 'history').length}, DSA: ${articles.filter((a) => a.subjectId === 'dsa').length})`);
  console.log(`Categories count         : ${categories.length}`);
  console.log(`Roadmap sections count   : ${roadmapSections.length}`);
  console.log(`Broken internal links    : ${stats.brokenLinks.length} (Math: ${mathBrokenLinks.length}, History: ${historyBrokenLinks.length})`);
  console.log(`Missing local media      : ${stats.missingMedia.length}`);
  console.log(`Pruned unreferenced media: ${prunedCount} files (${(prunedBytes / (1024 * 1024)).toFixed(2)} MB)`);
  console.log(`Interactive visuals      : ${stats.visuals || 0}`);
  console.log(`Inline example diagrams  : ${stats.diagrams || 0}`);
  console.log(`KaTeX errors             : ${stats.katexErrors}`);
  console.log(`KaTeX warnings           : ${stats.katexWarnings}`);
  console.log(`media/ size              : ${(mediaBytes / (1024 * 1024)).toFixed(2)} MB (${mediaBytes} bytes)`);
  console.log(`articles/ size           : ${(articlesBytes / (1024 * 1024)).toFixed(2)} MB (${articlesBytes} bytes)`);
  console.log(`wiki_seed.json.gz size   : ${(gzBuffer.length / 1024).toFixed(2)} KB (${gzBuffer.length} bytes)`);
  console.log(`Total assets/wiki size   : ${(totalAssetsBytes / (1024 * 1024)).toFixed(2)} MB (${totalAssetsBytes} bytes)`);

  if (mathBrokenLinks.length > 0) {
    console.log('\nMath broken links:');
    for (const item of mathBrokenLinks) {
      console.log(`  - [${item.article}] -> ${item.href}`);
    }
  }
  if (historyBrokenLinks.length > 0) {
    console.log('\nHistory broken links:');
    for (const item of historyBrokenLinks) {
      console.log(`  - [${item.article}] -> ${item.href}`);
    }
  }
  if (stats.brokenLinks.length > 0) {
    console.log('\nSample broken links (up to 15):');
    for (const item of stats.brokenLinks.slice(0, 15)) {
      console.log(`  - [${item.article}] -> ${item.href}`);
    }
  }
  if (stats.missingMedia.length > 0) {
    console.log('\nSample missing media (up to 15):');
    for (const item of stats.missingMedia.slice(0, 15)) {
      console.log(`  - [${item.article}] -> ${item.src}`);
    }
  }
}

main();
