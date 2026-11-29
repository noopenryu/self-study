(() => {
  'use strict';

  const registry = {};
  const instances = [];
  const reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  function el(tag, cls, text) {
    const e = document.createElement(tag);
    if (cls) e.className = cls;
    if (text !== undefined) e.textContent = text;
    return e;
  }

  function palette() {
    const cs = getComputedStyle(document.documentElement);
    const g = (n, d) => (cs.getPropertyValue(n) || '').trim() || d;
    return {
      bg: g('--viz-bg', '#fff'), panel: g('--viz-panel', '#f6f8fa'), grid: g('--viz-grid', '#dfe4ea'),
      axis: g('--viz-axis', '#5a6577'), ink: g('--viz-ink', '#1a202c'), muted: g('--viz-muted', '#5a6577'),
      primary: g('--viz-primary', '#1a66d9'), secondary: g('--viz-secondary', '#16a34a'),
      tertiary: g('--viz-tertiary', '#d97706'), danger: g('--viz-danger', '#dc2626'),
      fillA: g('--viz-fill-a', 'rgba(26,102,217,0.25)'), fillB: g('--viz-fill-b', 'rgba(22,163,74,0.25)'),
    };
  }

  // Create canvas inside stage; returns {canvas, ctx, w, h} with live w/h updated on resize.
  function setupCanvas(stage, aspect, onResize) {
    const canvas = el('canvas', 'mv-canvas');
    stage.appendChild(canvas);
    const state = { canvas, ctx: canvas.getContext('2d'), w: 300, h: 200, dpr: 1 };
    function resize() {
      const w = Math.max(200, stage.clientWidth || 300);
      const h = Math.round(w * aspect);
      const dpr = window.devicePixelRatio || 1;
      state.w = w; state.h = h; state.dpr = dpr;
      canvas.width = Math.round(w * dpr); canvas.height = Math.round(h * dpr);
      canvas.style.width = w + 'px'; canvas.style.height = h + 'px';
      state.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      if (onResize) onResize();
    }
    if (typeof ResizeObserver !== 'undefined') new ResizeObserver(resize).observe(stage);
    resize();
    return state;
  }

  // Pointer helper: calls cb(x, y, type) in CSS px relative to canvas. type: down|move|up
  function onPointer(canvas, cb) {
    let down = false;
    const pos = (e) => { const r = canvas.getBoundingClientRect(); return [e.clientX - r.left, e.clientY - r.top]; };
    canvas.style.touchAction = 'none';
    canvas.addEventListener('pointerdown', (e) => { down = true; canvas.setPointerCapture(e.pointerId); const p = pos(e); cb(p[0], p[1], 'down'); });
    canvas.addEventListener('pointermove', (e) => { if (!down) return; const p = pos(e); cb(p[0], p[1], 'move'); });
    const up = (e) => { if (!down) return; down = false; const p = pos(e); cb(p[0], p[1], 'up'); };
    canvas.addEventListener('pointerup', up); canvas.addEventListener('pointercancel', up);
  }

  function slider(controls, label, min, max, step, value, onInput, fmt) {
    const wrap = el('label', 'mv-slider');
    const name = el('span', 'mv-slider-label', label);
    const val = el('span', 'mv-slider-value');
    const input = el('input');
    input.type = 'range'; input.min = min; input.max = max; input.step = step; input.value = value;
    const show = () => { val.textContent = fmt ? fmt(+input.value) : input.value; };
    input.addEventListener('input', () => { show(); onInput(+input.value); });
    show();
    const top = el('span', 'mv-slider-top'); top.append(name, val);
    wrap.append(top, input);
    controls.appendChild(wrap);
    return { input, set(v) { input.value = v; show(); } };
  }

  function button(controls, label, onClick, cls) {
    const b = el('button', 'mv-btn' + (cls ? ' ' + cls : ''), label);
    b.type = 'button';
    b.addEventListener('click', () => onClick(b));
    controls.appendChild(b);
    return b;
  }

  function segmented(controls, options, selected, onChange) {
    const row = el('div', 'mv-seg');
    const btns = options.map((o) => {
      const b = el('button', 'mv-seg-btn' + (o.id === selected ? ' active' : ''), o.label);
      b.type = 'button';
      b.addEventListener('click', () => {
        btns.forEach((x) => x.classList.remove('active')); b.classList.add('active'); onChange(o.id);
      });
      row.appendChild(b); return b;
    });
    controls.appendChild(row);
    return row;
  }

  function readout(root) {
    const r = el('div', 'mv-readout');
    root.appendChild(r);
    return { set(html) { r.innerHTML = html; }, el: r };
  }

  // Animation loop that runs only when visible. step(dtSeconds) called each frame while playing.
  function createLoop(host, step) {
    const loop = { playing: false, visible: true, raf: 0, last: 0 };
    function frame(t) {
      loop.raf = 0;
      if (!loop.playing || !loop.visible || document.hidden) return;
      const dt = Math.min(0.05, (t - loop.last) / 1000 || 0.016);
      loop.last = t;
      step(dt);
      loop.raf = requestAnimationFrame(frame);
    }
    loop.kick = () => { if (!loop.raf && loop.playing && loop.visible && !document.hidden) { loop.last = performance.now(); loop.raf = requestAnimationFrame(frame); } };
    loop.play = () => { loop.playing = true; loop.kick(); };
    loop.pause = () => { loop.playing = false; };
    loop.toggle = () => { loop.playing ? loop.pause() : loop.play(); return loop.playing; };
    if (typeof IntersectionObserver !== 'undefined') {
      new IntersectionObserver((es) => { loop.visible = es[0].isIntersecting; loop.kick(); }).observe(host);
    }
    document.addEventListener('visibilitychange', loop.kick);
    return loop;
  }

  // Standard Play/Pause button bound to a loop.
  function playButton(controls, loop, playLabel, pauseLabel) {
    const pl = playLabel || '▶ Chạy', pa = pauseLabel || '⏸ Dừng';
    const b = button(controls, loop.playing ? pa : pl, () => { b.textContent = loop.toggle() ? pa : pl; }, 'mv-btn-primary');
    return b;
  }

  // Drawing helpers
  function line(ctx, x1, y1, x2, y2, color, w, dash) {
    ctx.save(); ctx.strokeStyle = color; ctx.lineWidth = w || 1.5; if (dash) ctx.setLineDash(dash);
    ctx.beginPath(); ctx.moveTo(x1, y1); ctx.lineTo(x2, y2); ctx.stroke(); ctx.restore();
  }
  function arrow(ctx, x1, y1, x2, y2, color, w) {
    line(ctx, x1, y1, x2, y2, color, w || 2);
    const a = Math.atan2(y2 - y1, x2 - x1), s = 9;
    ctx.save(); ctx.fillStyle = color; ctx.beginPath(); ctx.moveTo(x2, y2);
    ctx.lineTo(x2 - s * Math.cos(a - 0.4), y2 - s * Math.sin(a - 0.4));
    ctx.lineTo(x2 - s * Math.cos(a + 0.4), y2 - s * Math.sin(a + 0.4)); ctx.closePath(); ctx.fill(); ctx.restore();
  }
  function text(ctx, str, x, y, color, size, align) {
    ctx.save(); ctx.fillStyle = color; ctx.font = (size || 13) + 'px -apple-system, Roboto, sans-serif';
    ctx.textAlign = align || 'left'; ctx.textBaseline = 'middle'; ctx.fillText(str, x, y); ctx.restore();
  }
  function dot(ctx, x, y, r, color) {
    ctx.save(); ctx.fillStyle = color; ctx.beginPath(); ctx.arc(x, y, r, 0, Math.PI * 2); ctx.fill(); ctx.restore();
  }
  function poly(ctx, pts, fill, stroke, w) {
    ctx.save(); ctx.beginPath(); pts.forEach((p, i) => (i ? ctx.lineTo(p[0], p[1]) : ctx.moveTo(p[0], p[1]))); ctx.closePath();
    if (fill) { ctx.fillStyle = fill; ctx.fill(); }
    if (stroke) { ctx.strokeStyle = stroke; ctx.lineWidth = w || 1.5; ctx.stroke(); }
    ctx.restore();
  }
  // Cartesian view: map math coords <-> pixels. view={x0,x1,y0,y1}
  function makeView(state, v, pad) {
    const p = pad === undefined ? 24 : pad;
    return {
      X: (x) => p + ((x - v.x0) / (v.x1 - v.x0)) * (state.w - 2 * p),
      Y: (y) => state.h - p - ((y - v.y0) / (v.y1 - v.y0)) * (state.h - 2 * p),
      invX: (px) => v.x0 + ((px - p) / (state.w - 2 * p)) * (v.x1 - v.x0),
      invY: (py) => v.y0 + ((state.h - p - py) / (state.h - 2 * p)) * (v.y1 - v.y0),
    };
  }
  function axes(ctx, state, view, v, pal, gridStep) {
    ctx.clearRect(0, 0, state.w, state.h);
    if (gridStep) {
      for (let x = Math.ceil(v.x0 / gridStep) * gridStep; x <= v.x1; x += gridStep) line(ctx, view.X(x), view.Y(v.y0), view.X(x), view.Y(v.y1), pal.grid, 1);
      for (let y = Math.ceil(v.y0 / gridStep) * gridStep; y <= v.y1; y += gridStep) line(ctx, view.X(v.x0), view.Y(y), view.X(v.x1), view.Y(y), pal.grid, 1);
    }
    if (v.y0 <= 0 && v.y1 >= 0) line(ctx, view.X(v.x0), view.Y(0), view.X(v.x1), view.Y(0), pal.axis, 1.5);
    if (v.x0 <= 0 && v.x1 >= 0) line(ctx, view.X(0), view.Y(v.y0), view.X(0), view.Y(v.y1), pal.axis, 1.5);
  }
  function curve(ctx, view, fn, x0, x1, color, w, n) {
    ctx.save(); ctx.strokeStyle = color; ctx.lineWidth = w || 2; ctx.beginPath();
    const N = n || 200; let started = false;
    for (let i = 0; i <= N; i++) {
      const x = x0 + ((x1 - x0) * i) / N, y = fn(x);
      if (!isFinite(y)) { started = false; continue; }
      const px = view.X(x), py = view.Y(y);
      if (started) ctx.lineTo(px, py); else { ctx.moveTo(px, py); started = true; }
    }
    ctx.stroke(); ctx.restore();
  }

  function register(id, factory) { registry[id] = factory; }

  function expandable(root) {
    const btn = el('button', 'mv-expand', '⤢');
    btn.type = 'button'; btn.setAttribute('aria-label', 'Phóng to');
    btn.addEventListener('click', () => {
      const on = root.classList.toggle('mv-fullscreen');
      btn.textContent = on ? '✕' : '⤢';
      window.dispatchEvent(new Event('resize'));
    });
    root.appendChild(btn);
  }

  function boot() {
    document.querySelectorAll('.math-visual[data-visual-id]').forEach((root) => {
      const id = root.getAttribute('data-visual-id');
      const factory = registry[id];
      const stage = root.querySelector('.mv-stage');
      const controls = root.querySelector('.mv-controls');
      if (!factory || !stage || !controls) { if (stage) stage.textContent = 'Chưa có hoạt ảnh: ' + id; return; }
      try {
        const api = factory({ root, stage, controls, helpers: H, reduceMotion }) || {};
        instances.push(api);
        expandable(root);
      } catch (e) { stage.textContent = 'Lỗi hoạt ảnh: ' + e.message; }
    });
  }

  function redrawAll() { instances.forEach((i) => i.redraw && i.redraw()); }
  window.addEventListener('selfstudy:themechange', () => setTimeout(redrawAll, 30));
  window.addEventListener('resize', () => setTimeout(redrawAll, 60));

  const H = { el, palette, setupCanvas, onPointer, slider, button, segmented, readout, createLoop, playButton, line, arrow, text, dot, poly, makeView, axes, curve };
  window.MathVisuals = { register, H, boot };

  // Packs are deferred scripts loaded after core; boot after all have run.
  window.addEventListener('DOMContentLoaded', () => setTimeout(boot, 0));
})();
