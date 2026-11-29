(() => {
  'use strict';

  const root = document.documentElement;
  const copyTimers = new WeakMap();

  function normalizeCssSize(value) {
    if (typeof value === 'number' && Number.isFinite(value)) {
      return `${value}px`;
    }
    if (typeof value === 'string' && value.trim()) {
      return value.trim();
    }
    return null;
  }

  function syncThemeMeta(themeName) {
    const colorMap = {
      light: '#ffffff',
      sepia: '#f4ecd8',
      dark: '#11161f',
      amoled: '#000000',
    };
    const isDark = themeName === 'dark' || themeName === 'amoled';
    const resolvedColor = colorMap[themeName] || '#ffffff';
    document.querySelectorAll('meta[name="theme-color"]').forEach((meta) => {
      meta.setAttribute('content', resolvedColor);
    });
    const schemeMeta = document.querySelector('meta[name="color-scheme"]');
    if (schemeMeta) {
      schemeMeta.setAttribute('content', isDark ? 'dark' : 'light');
    }
  }

  function applyStyle(styleInput) {
    let style = styleInput;
    if (typeof styleInput === 'string') {
      try {
        style = JSON.parse(styleInput);
      } catch {
        return;
      }
    }
    if (!style || typeof style !== 'object') return;

    if (style.theme) {
      const themeName = String(style.theme);
      root.setAttribute('data-theme', themeName);
      syncThemeMeta(themeName);
      window.dispatchEvent(new CustomEvent('selfstudy:themechange', { detail: { theme: themeName } }));
    }
    const fontSize = normalizeCssSize(style.fontSize);
    if (fontSize) {
      root.style.setProperty('--font-size', fontSize);
    }
    if (style.lineHeight !== undefined && style.lineHeight !== null) {
      root.style.setProperty('--line-height', String(style.lineHeight));
    }
    if (typeof style.fontFamily === 'string' && style.fontFamily.trim()) {
      root.style.setProperty('--font-family', style.fontFamily.trim());
    }
    const safeTop = normalizeCssSize(style.safeTop);
    if (safeTop) {
      root.style.setProperty('--safe-top', safeTop);
    }
    const safeBottom = normalizeCssSize(style.safeBottom);
    if (safeBottom) {
      root.style.setProperty('--safe-bottom', safeBottom);
    }
    const safeLeft = normalizeCssSize(style.safeLeft);
    if (safeLeft) {
      root.style.setProperty('--safe-left', safeLeft);
    }
    const safeRight = normalizeCssSize(style.safeRight);
    if (safeRight) {
      root.style.setProperty('--safe-right', safeRight);
    }
  }

  let suppressScrollReportUntil = 0;
  let lastScrollY = window.scrollY || 0;
  let rafScheduled = false;

  function scrollToRatio(ratio) {
    const clamped = Math.max(0, Math.min(1, Number(ratio) || 0));
    const maxScroll = Math.max(
      0,
      document.documentElement.scrollHeight - window.innerHeight
    );
    const targetY = maxScroll * clamped;
    suppressScrollReportUntil = Date.now() + 250;
    window.scrollTo({ top: targetY, behavior: 'auto' });
    lastScrollY = window.scrollY || targetY;
  }

  function scrollToHeading(id) {
    if (!id) return;
    const target = document.getElementById(id);
    if (target) {
      suppressScrollReportUntil = Date.now() + 450;
      target.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }

  window.VnoiReader = {
    applyStyle,
    scrollToRatio,
    scrollToHeading,
  };
  window.SelfStudyReader = window.VnoiReader;

  function extractCodeText(preEl) {
    const clone = preEl.cloneNode(true);
    const lineNums = clone.querySelectorAll('.line-num');
    lineNums.forEach((node) => node.remove());
    return clone.textContent || '';
  }

  function handleCopyClick(btn) {
    const targetId = btn.getAttribute('data-copy-target');
    if (!targetId) return;
    const preEl = document.getElementById(targetId);
    if (!preEl) return;

    const text = extractCodeText(preEl);
    if (window.AndroidBridge && typeof window.AndroidBridge.copyCode === 'function') {
      window.AndroidBridge.copyCode(text);
    } else if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
      navigator.clipboard.writeText(text).catch(() => {});
    }

    const prevTimer = copyTimers.get(btn);
    if (prevTimer) {
      clearTimeout(prevTimer);
    }
    if (!btn.dataset.originalLabel) {
      btn.dataset.originalLabel = btn.textContent || 'Sao chép';
    }
    btn.textContent = 'Đã chép ✓';
    const timer = setTimeout(() => {
      btn.textContent = btn.dataset.originalLabel || 'Sao chép';
      copyTimers.delete(btn);
    }, 1500);
    copyTimers.set(btn, timer);
  }

  // Click delegation for copy buttons, images, and content taps
  document.addEventListener('click', (event) => {
    const target = event.target instanceof Element ? event.target : null;
    if (!target) return;

    const copyBtn = target.closest('.copy-btn');
    if (copyBtn) {
      event.preventDefault();
      handleCopyClick(copyBtn);
      return;
    }

    const img = target.closest('img');
    if (img) {
      if (window.AndroidBridge && typeof window.AndroidBridge.openImage === 'function') {
        window.AndroidBridge.openImage(
          img.getAttribute('src') || '',
          img.getAttribute('alt') || ''
        );
      }
      return;
    }

    if (
      target.closest('a, button, summary, details, img, video, pre, .copy-btn, .math-visual, .math-diagram, input, select, label, canvas, svg')
    ) {
      return;
    }

    const selection = window.getSelection ? window.getSelection().toString() : '';
    if (selection && selection.length > 0) {
      return;
    }

    if (window.AndroidBridge && typeof window.AndroidBridge.onContentTap === 'function') {
      window.AndroidBridge.onContentTap();
    }
  });

  // Scroll progress tracking throttled via requestAnimationFrame
  function reportScrollProgress() {
    rafScheduled = false;
    const currentY = window.scrollY || 0;
    if (Date.now() < suppressScrollReportUntil) {
      lastScrollY = currentY;
      return;
    }
    const maxScroll = Math.max(
      0,
      document.documentElement.scrollHeight - window.innerHeight
    );
    const ratio = maxScroll > 0 ? Math.max(0, Math.min(1, currentY / maxScroll)) : 0;
    const scrollingDown = currentY > lastScrollY;
    lastScrollY = currentY;

    if (window.AndroidBridge && typeof window.AndroidBridge.onScrollProgress === 'function') {
      window.AndroidBridge.onScrollProgress(ratio, scrollingDown);
    }
  }

  window.addEventListener(
    'scroll',
    () => {
      if (!rafScheduled) {
        rafScheduled = true;
        window.requestAnimationFrame(reportScrollProgress);
      }
    },
    { passive: true }
  );

  // Active heading observer
  function initHeadingObserver() {
    const headings = Array.from(document.querySelectorAll('h1[id], h2[id], h3[id]'));
    if (headings.length === 0 || typeof IntersectionObserver === 'undefined') return;

    let lastReportedId = null;
    const observer = new IntersectionObserver(
      (entries) => {
        const visible = entries
          .filter((entry) => entry.isIntersecting)
          .sort((a, b) => a.boundingClientRect.top - b.boundingClientRect.top);
        if (visible.length > 0) {
          const id = visible[0].target.id;
          if (id && id !== lastReportedId) {
            lastReportedId = id;
            if (window.AndroidBridge && typeof window.AndroidBridge.onActiveHeading === 'function') {
              window.AndroidBridge.onActiveHeading(id);
            }
          }
        }
      },
      {
        root: null,
        rootMargin: '-8% 0px -72% 0px',
        threshold: 0,
      }
    );

    headings.forEach((h) => observer.observe(h));
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initHeadingObserver);
  } else {
    initHeadingObserver();
  }
})();
