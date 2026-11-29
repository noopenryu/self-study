(() => {
  'use strict';
  const MV = window.MathVisuals;
  if (!MV) return;
  const TAU = Math.PI * 2;
  const fmt = (v, d) => (+v).toFixed(d === undefined ? 2 : d).replace('.', ',');
  const clamp = (v, a, b) => Math.max(a, Math.min(b, v));
  const integrate = (f, a, b, n) => { let s = 0; const dx = (b - a) / n; for (let i = 0; i < n; i++) s += f(a + (i + 0.5) * dx) * dx; return s; };

  // ---------- 1. Thước logarit ----------
  MV.register('log-slide-rule', ({ root, stage, controls, helpers: H }) => {
    let mode = 'rule', a = 4, b = 16 / 4 * 1.5, t = 2;
    let st;
    function redrawRule(pal) {
      const { ctx, w, h } = st, pad = 24, W = w - 2 * pad;
      const X = (lg) => pad + (lg / 2) * W; // log10 từ 0..2 (1..100)
      const y0 = h * 0.45;
      H.line(ctx, pad, y0, pad + W, y0, pal.axis, 2);
      [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 20, 30, 50, 100].forEach((n) => {
        const x = X(Math.log10(n));
        H.line(ctx, x, y0 - 6, x, y0 + 6, pal.axis, 1.5);
        H.text(ctx, String(n), x, y0 + 20, pal.muted, 11, 'center');
      });
      const la = Math.log10(a), lb = Math.log10(b), lp = la + lb;
      ctx.fillStyle = pal.fillA; ctx.fillRect(X(0), y0 - 44, X(la) - X(0), 28);
      ctx.fillStyle = pal.fillB; ctx.fillRect(X(la), y0 - 80, X(lp) - X(la), 28);
      H.line(ctx, X(0), y0 - 30, X(la), y0 - 30, pal.primary, 3);
      H.line(ctx, X(la), y0 - 66, X(lp), y0 - 66, pal.secondary, 3);
      H.line(ctx, X(la), y0 - 66, X(la), y0, pal.grid, 1, [3, 3]);
      H.line(ctx, X(lp), y0 - 66, X(lp), y0, pal.tertiary, 2, [4, 3]);
      H.text(ctx, 'log a = ' + fmt(la, 3), (X(0) + X(la)) / 2, y0 - 30, pal.primary, 12, 'center');
      H.text(ctx, 'log b = ' + fmt(lb, 3), (X(la) + X(lp)) / 2, y0 - 66, pal.secondary, 12, 'center');
      H.dot(ctx, X(lp), y0, 6, pal.tertiary);
      H.text(ctx, 'a×b = ' + fmt(a * b, 2), X(lp), y0 + 40, pal.tertiary, 14, 'center');
      H.text(ctx, 'Cộng hai đoạn dài ⇒ nhân hai số', pad, h - 14, pal.muted, 12);
    }
    function redrawMirror(pal) {
      const { ctx } = st, v = { x0: -1, x1: 5, y0: -1, y1: 5 };
      const view = H.makeView(st, v, 24);
      H.axes(ctx, st, view, v, pal, 1);
      H.line(ctx, view.X(-1), view.Y(-1), view.X(5), view.Y(5), pal.muted, 1.5, [5, 4]);
      H.curve(ctx, view, (x) => Math.pow(2, x), -1, 2.4, pal.primary, 2.5);
      H.curve(ctx, view, (x) => (x > 0 ? Math.log2(x) : NaN), 0.02, 5, pal.secondary, 2.5);
      const p = Math.pow(2, t);
      H.line(ctx, view.X(t), view.Y(t), view.X(p), view.Y(t), pal.tertiary, 1.5, [3, 3]);
      H.line(ctx, view.X(p), view.Y(t), view.X(p), view.Y(p), pal.tertiary, 1.5, [3, 3]);
      H.dot(ctx, view.X(t), view.Y(p), 5, pal.primary);
      H.dot(ctx, view.X(p), view.Y(t), 5, pal.secondary);
      H.text(ctx, 'y = 2ˣ', view.X(1.2), view.Y(4.3), pal.primary, 13);
      H.text(ctx, 'y = log₂x', view.X(3.3), view.Y(0.4), pal.secondary, 13);
      H.text(ctx, 'y = x', view.X(4.2), view.Y(4.7), pal.muted, 12);
    }
    function redraw() {
      if (!st) return;
      const pal = H.palette(); st.ctx.clearRect(0, 0, st.w, st.h);
      if (mode === 'rule') redrawRule(pal); else redrawMirror(pal);
      ro.set(mode === 'rule'
        ? `<b>${fmt(a, 1)} × ${fmt(b, 1)} = ${fmt(a * b, 2)}</b> · log ${fmt(a, 1)} + log ${fmt(b, 1)} = ${fmt(Math.log10(a) + Math.log10(b), 3)}`
        : `2<sup>${fmt(t, 1)}</sup> = ${fmt(Math.pow(2, t), 2)} ⇔ log₂ ${fmt(Math.pow(2, t), 2)} = ${fmt(t, 1)} (hai đồ thị đối xứng qua y = x)`);
    }
    const ro = H.readout(root);
    const ctlBox = H.el('div', 'mv-sub');
    function build() {
      ctlBox.innerHTML = '';
      if (mode === 'rule') {
        H.slider(ctlBox, 'a', 1, 10, 0.1, a, (v) => { a = v; redraw(); }, (v) => fmt(v, 1));
        H.slider(ctlBox, 'b', 1, 10, 0.1, b, (v) => { b = v; redraw(); }, (v) => fmt(v, 1));
      } else H.slider(ctlBox, 'x', -1, 2.3, 0.1, t, (v) => { t = v; redraw(); }, (v) => fmt(v, 1));
    }
    H.segmented(controls, [{ id: 'rule', label: 'Thước trượt' }, { id: 'mirror', label: '2ˣ ↔ log₂x' }], mode, (m) => { mode = m; build(); redraw(); });
    controls.appendChild(ctlBox); build();
    st = H.setupCanvas(stage, 0.62, redraw); redraw();
    return { redraw };
  });

  // ---------- 2. Đường tròn đơn vị → sóng ----------
  MV.register('unit-circle-wave', ({ root, stage, controls, helpers: H, reduceMotion }) => {
    let th = 0.9, show = 'both', st;
    const loop = H.createLoop(stage, (dt) => { th = (th + dt * 1.1) % TAU; redraw(); });
    function geo() {
      const r = Math.min(st.h * 0.36, st.w * 0.19), cx = r + 24, cy = st.h / 2;
      return { r, cx, cy, wx0: cx + r + 36, wx1: st.w - 14 };
    }
    function redraw() {
      if (!st) return;
      const pal = H.palette(), { ctx, w, h } = st, g = geo();
      ctx.clearRect(0, 0, w, h);
      H.line(ctx, g.cx - g.r - 10, g.cy, g.cx + g.r + 10, g.cy, pal.axis, 1);
      H.line(ctx, g.cx, g.cy - g.r - 10, g.cx, g.cy + g.r + 10, pal.axis, 1);
      ctx.strokeStyle = pal.muted; ctx.lineWidth = 1.5; ctx.beginPath(); ctx.arc(g.cx, g.cy, g.r, 0, TAU); ctx.stroke();
      const px = g.cx + g.r * Math.cos(th), py = g.cy - g.r * Math.sin(th);
      ctx.save(); ctx.strokeStyle = pal.tertiary; ctx.lineWidth = 2; ctx.beginPath(); ctx.arc(g.cx, g.cy, 18, 0, -th, true); ctx.stroke(); ctx.restore();
      H.line(ctx, g.cx, g.cy, px, py, pal.ink, 2);
      if (show !== 'cos') H.line(ctx, px, py, px, g.cy, pal.primary, 2.5);
      if (show !== 'sin') H.line(ctx, g.cx, g.cy, px, g.cy, pal.secondary, 2.5);
      H.dot(ctx, px, py, 7, pal.tertiary);
      H.text(ctx, 'θ', g.cx + 26, g.cy - 8, pal.tertiary, 13);
      // sóng
      const W = g.wx1 - g.wx0, X = (a) => g.wx0 + (a / TAU) * W;
      H.line(ctx, g.wx0, g.cy, g.wx1, g.cy, pal.axis, 1);
      H.line(ctx, g.wx0, g.cy - g.r, g.wx0, g.cy + g.r, pal.axis, 1);
      [[0, '0'], [Math.PI, 'π'], [TAU, '2π']].forEach(([a, s]) => H.text(ctx, s, X(a), g.cy + g.r + 14, pal.muted, 11, 'center'));
      const wave = (fn, col) => {
        ctx.save(); ctx.strokeStyle = col; ctx.lineWidth = 2.5; ctx.beginPath();
        for (let i = 0; i <= 120; i++) { const a = (TAU * i) / 120, x = X(a), y = g.cy - g.r * fn(a); i ? ctx.lineTo(x, y) : ctx.moveTo(x, y); }
        ctx.stroke(); ctx.restore();
      };
      if (show !== 'cos') { wave(Math.sin, pal.primary); H.dot(ctx, X(th), g.cy - g.r * Math.sin(th), 5, pal.primary); H.line(ctx, px, py, X(th), py, pal.grid, 1, [3, 3]); }
      if (show !== 'sin') { wave(Math.cos, pal.secondary); H.dot(ctx, X(th), g.cy - g.r * Math.cos(th), 5, pal.secondary); }
      H.line(ctx, X(th), g.cy - g.r - 6, X(th), g.cy + g.r + 6, pal.grid, 1, [3, 3]);
      ro.set(`θ = <b>${fmt(th * 180 / Math.PI, 0)}°</b> (${fmt(th, 2)} rad) · <span class="k-a">sin θ = ${fmt(Math.sin(th))}</span> · <span class="k-b">cos θ = ${fmt(Math.cos(th))}</span> · sin² + cos² = ${fmt(Math.sin(th) ** 2 + Math.cos(th) ** 2)}`);
    }
    const ro = H.readout(root);
    H.playButton(controls, loop);
    H.segmented(controls, [{ id: 'both', label: 'sin & cos' }, { id: 'sin', label: 'sin' }, { id: 'cos', label: 'cos' }], show, (s) => { show = s; redraw(); });
    const sl = H.slider(controls, 'θ', 0, 360, 1, th * 180 / Math.PI, (v) => { th = v * Math.PI / 180; redraw(); }, (v) => v + '°');
    st = H.setupCanvas(stage, 0.5, redraw);
    H.onPointer(st.canvas, (x, y) => {
      const g = geo(); if (x > g.cx + g.r + 20) return;
      loop.pause(); th = (Math.atan2(g.cy - y, x - g.cx) + TAU) % TAU; sl.set(Math.round(th * 180 / Math.PI)); redraw();
    });
    redraw();
    return { redraw };
  });

  // ---------- 3. Số phức: nhân là xoay ----------
  MV.register('complex-rotation', ({ root, stage, controls, helpers: H }) => {
    let mode = 'i', z1 = [1.5, 1], z2 = [1, 0.8], ang = 0.6, st, drag = null;
    const v = { x0: -4, x1: 4, y0: -3, y1: 3 };
    let view;
    const loop = H.createLoop(stage, (dt) => { ang = (ang + dt * 0.9) % TAU; redraw(); });
    const cm = (a, b) => [a[0] * b[0] - a[1] * b[1], a[0] * b[1] + a[1] * b[0]];
    const sg = (n) => (n < 0 ? '−' : '+') + ' ' + fmt(Math.abs(n));
    const cs = (z) => fmt(z[0]) + ' ' + sg(z[1]) + 'i';
    function vec(ctx, z, col, label, pal) {
      H.arrow(ctx, view.X(0), view.Y(0), view.X(z[0]), view.Y(z[1]), col, 2.5);
      H.dot(ctx, view.X(z[0]), view.Y(z[1]), 5, col);
      H.text(ctx, label, view.X(z[0]) + 8, view.Y(z[1]) - 10, col, 13);
    }
    function redraw() {
      if (!st) return;
      const pal = H.palette(), { ctx } = st; view = H.makeView(st, v, 24);
      H.axes(ctx, st, view, v, pal, 1);
      ctx.save(); ctx.strokeStyle = pal.grid; ctx.lineWidth = 1.5; ctx.beginPath(); ctx.arc(view.X(0), view.Y(0), view.X(1) - view.X(0), 0, TAU); ctx.stroke(); ctx.restore();
      H.text(ctx, 'Thực', view.X(3.9), view.Y(0) + 14, pal.muted, 11, 'right'); H.text(ctx, 'Ảo (i)', view.X(0) + 6, view.Y(2.85), pal.muted, 11);
      let info = '';
      if (mode === 'i') {
        const r = [-z1[1], z1[0]];
        vec(ctx, z1, pal.primary, 'z', pal); vec(ctx, r, pal.secondary, 'i·z', pal);
        info = `z = ${cs(z1)} → i·z = ${cs(r)} : xoay <b>90°</b>, độ dài giữ nguyên. i² = −1 ⇒ xoay 2 lần = 180°.`;
      } else if (mode === 'mul') {
        const p = cm(z1, z2);
        vec(ctx, z1, pal.primary, 'z₁', pal); vec(ctx, z2, pal.secondary, 'z₂', pal); vec(ctx, p, pal.tertiary, 'z₁·z₂', pal);
        const m1 = Math.hypot(...z1), m2 = Math.hypot(...z2), a1 = Math.atan2(z1[1], z1[0]) * 180 / Math.PI, a2 = Math.atan2(z2[1], z2[0]) * 180 / Math.PI;
        info = `|z₁||z₂| = ${fmt(m1 * m2)} = |z₁z₂| · arg: ${fmt(a1, 0)}° + ${fmt(a2, 0)}° = ${fmt(a1 + a2, 0)}° (nhân = nhân độ dài, cộng góc). Kéo z₁, z₂.`;
      } else {
        const z = [Math.cos(ang), Math.sin(ang)];
        H.line(ctx, view.X(z[0]), view.Y(z[1]), view.X(z[0]), view.Y(0), pal.primary, 2, [4, 3]);
        vec(ctx, z, pal.tertiary, 'e^{iθ}', pal);
        info = `e<sup>iθ</sup> = cos θ + i sin θ = ${cs(z)} · θ = ${fmt(ang * 180 / Math.PI, 0)}° ${Math.abs(ang - Math.PI) < 0.08 ? '· e<sup>iπ</sup> = −1 !' : ''}`;
      }
      ro.set(info);
    }
    const ro = H.readout(root);
    const sub = H.el('div', 'mv-sub');
    H.segmented(controls, [{ id: 'i', label: '× i' }, { id: 'mul', label: 'z₁ · z₂' }, { id: 'euler', label: 'e^{iθ}' }], mode, (m) => {
      mode = m; sub.innerHTML = '';
      if (m === 'euler') { H.playButton(sub, loop); H.slider(sub, 'θ', 0, 360, 1, ang * 180 / Math.PI, (x) => { loop.pause(); ang = x * Math.PI / 180; redraw(); }, (x) => x + '°'); } else loop.pause();
      redraw();
    });
    controls.appendChild(sub);
    st = H.setupCanvas(stage, 0.66, redraw);
    H.onPointer(st.canvas, (x, y, type) => {
      if (mode === 'euler') return;
      const p = [view.invX(x), view.invY(y)];
      if (type === 'down') { drag = mode === 'mul' && Math.hypot(p[0] - z2[0], p[1] - z2[1]) < Math.hypot(p[0] - z1[0], p[1] - z1[1]) ? z2 : z1; }
      if (drag) { drag[0] = clamp(Math.round(p[0] * 4) / 4, -3.5, 3.5); drag[1] = clamp(Math.round(p[1] * 4) / 4, -2.6, 2.6); }
      if (type === 'up') drag = null;
      redraw();
    });
    redraw();
    return { redraw };
  });

  // ---------- 4. Kính hiển vi giới hạn ----------
  MV.register('limit-microscope', ({ root, stage, controls, helpers: H }) => {
    const FN = {
      rat: { f: (x) => (Math.abs(x - 2) < 1e-9 ? NaN : (x * x - 4) / (x - 2)), a: 2, L: 4, v: { x0: 0, x1: 4, y0: 1, y1: 7 }, name: '(x²−4)/(x−2)', em: 2 },
      sinc: { f: (x) => (Math.abs(x) < 1e-9 ? NaN : Math.sin(x) / x), a: 0, L: 1, v: { x0: -6, x1: 6, y0: -0.4, y1: 1.4 }, name: 'sin x / x', em: 0.8 },
    };
    let key = 'rat', eps = 0.8, del = 0.4, st;
    const ok = (F, d, e) => { for (let i = 1; i <= 400; i++) { const dx = (d * i) / 400; if (Math.abs(F.f(F.a + dx) - F.L) >= e || Math.abs(F.f(F.a - dx) - F.L) >= e) return false; } return true; };
    function redraw() {
      if (!st) return;
      const pal = H.palette(), { ctx } = st, F = FN[key], view = H.makeView(st, F.v, 24);
      H.axes(ctx, st, view, F.v, pal, key === 'rat' ? 1 : 0.5);
      ctx.fillStyle = pal.fillB; ctx.fillRect(view.X(F.v.x0), view.Y(F.L + eps), view.X(F.v.x1) - view.X(F.v.x0), view.Y(F.L - eps) - view.Y(F.L + eps));
      ctx.fillStyle = pal.fillA; ctx.fillRect(view.X(F.a - del), view.Y(F.v.y1), view.X(F.a + del) - view.X(F.a - del), view.Y(F.v.y0) - view.Y(F.v.y1));
      H.line(ctx, view.X(F.v.x0), view.Y(F.L), view.X(F.v.x1), view.Y(F.L), pal.secondary, 1.5, [5, 4]);
      H.curve(ctx, view, F.f, F.v.x0, F.v.x1, pal.ink, 2.5, 400);
      ctx.save(); ctx.strokeStyle = pal.danger; ctx.lineWidth = 2; ctx.beginPath(); ctx.arc(view.X(F.a), view.Y(F.L), 6, 0, TAU); ctx.fillStyle = pal.bg; ctx.fill(); ctx.stroke(); ctx.restore();
      const good = ok(F, del, eps);
      H.text(ctx, 'L = ' + F.L, view.X(F.v.x1) - 4, view.Y(F.L) - 10, pal.secondary, 12, 'right');
      H.text(ctx, 'f(x) = ' + F.name, 30, 16, pal.ink, 13);
      ro.set(`ε = <b>${fmt(eps)}</b> · δ = <b>${fmt(del)}</b> → ` + (good
        ? '<b class="k-b">Thắng:</b> mọi x trong dải δ (x ≠ a) đều cho f(x) nằm trong dải ε.'
        : '<b class="k-d">Chưa:</b> có x trong dải δ mà f(x) văng ra ngoài dải ε — hãy thu nhỏ δ.'));
    }
    const ro = H.readout(root);
    const sub = H.el('div', 'mv-sub');
    let se, sd;
    function build() {
      sub.innerHTML = ''; const F = FN[key];
      se = H.slider(sub, 'ε', 0.05, key === 'rat' ? 2 : 0.9, 0.05, eps, (x) => { eps = x; redraw(); }, (x) => fmt(x));
      sd = H.slider(sub, 'δ', 0.02, key === 'rat' ? 1.8 : 3, 0.02, del, (x) => { del = x; redraw(); }, (x) => fmt(x));
      H.button(sub, '🔍 Tự tìm δ', () => { let d = 0.02; while (d < 3 && ok(F, d + 0.02, eps)) d += 0.02; del = Math.max(0.02, d); sd.set(del); redraw(); });
    }
    H.segmented(controls, [{ id: 'rat', label: '(x²−4)/(x−2)' }, { id: 'sinc', label: 'sin x / x' }], key, (k) => { key = k; eps = FN[k].em; del = eps / 2; build(); redraw(); });
    controls.appendChild(sub); build();
    st = H.setupCanvas(stage, 0.6, redraw); redraw();
    return { redraw };
  });

  // ---------- 5. Cát tuyến → tiếp tuyến & Định lý cơ bản ----------
  MV.register('secant-to-tangent-ftc', ({ root, stage, controls, helpers: H }) => {
    let tab = 'tan', h = 1.6, x0 = 1.5, X = 3, st;
    const f1 = (x) => x * x, df1 = (x) => 2 * x;
    const f2 = (x) => 2 + Math.sin(1.2 * x), A2 = (x) => 2 * x + (1 - Math.cos(1.2 * x)) / 1.2;
    function drawTan(pal) {
      const { ctx } = st, v = { x0: -0.5, x1: 4, y0: -1, y1: 12 }, view = H.makeView(st, v, 26);
      H.axes(ctx, st, view, v, pal, 1);
      H.curve(ctx, view, f1, -0.5, 4, pal.ink, 2.5);
      const x1 = x0 + h, m = (f1(x1) - f1(x0)) / h, ext = (x, mm, col, w) => H.line(ctx, view.X(-0.5), view.Y(f1(x0) + mm * (-0.5 - x0)), view.X(4), view.Y(f1(x0) + mm * (4 - x0)), col, w);
      ext(0, df1(x0), pal.secondary, 1.5);
      ext(0, m, pal.tertiary, 2.5);
      H.line(ctx, view.X(x0), view.Y(f1(x0)), view.X(x1), view.Y(f1(x0)), pal.muted, 1, [3, 3]);
      H.line(ctx, view.X(x1), view.Y(f1(x0)), view.X(x1), view.Y(f1(x1)), pal.muted, 1, [3, 3]);
      H.dot(ctx, view.X(x0), view.Y(f1(x0)), 5, pal.primary); H.dot(ctx, view.X(x1), view.Y(f1(x1)), 5, pal.tertiary);
      H.text(ctx, 'h', view.X(x0 + h / 2), view.Y(f1(x0)) + 12, pal.muted, 12, 'center');
      ro.set(`f(x) = x², x₀ = ${fmt(x0, 1)}, h = <b>${fmt(h)}</b> · độ dốc cát tuyến = (f(x₀+h) − f(x₀))/h = <b class="k-c">${fmt(m, 3)}</b> → độ dốc tiếp tuyến f′(x₀) = <b class="k-b">${fmt(df1(x0), 2)}</b>`);
    }
    function drawFtc(pal) {
      const { ctx, w, h: H0 } = st, half = H0 / 2;
      const draw = (top, v, fn, fill, col, label, shadeTo) => {
        const sub = { w, h: half }, vw = H.makeView(sub, v, 22), Y = (y) => top + vw.Y(y);
        const view = { X: vw.X, Y };
        ctx.save(); ctx.strokeStyle = pal.axis; ctx.lineWidth = 1.2; ctx.beginPath(); ctx.moveTo(view.X(0), Y(v.y0)); ctx.lineTo(view.X(0), Y(v.y1)); ctx.moveTo(view.X(0), Y(0)); ctx.lineTo(view.X(v.x1), Y(0)); ctx.stroke(); ctx.restore();
        if (fill) { ctx.fillStyle = pal.fillA; ctx.beginPath(); ctx.moveTo(view.X(0), Y(0)); for (let i = 0; i <= 60; i++) { const x = (X * i) / 60; ctx.lineTo(view.X(x), Y(fn(x))); } ctx.lineTo(view.X(X), Y(0)); ctx.closePath(); ctx.fill(); }
        H.curve(ctx, view, fn, 0, shadeTo, col, 2.5);
        H.dot(ctx, view.X(X), Y(fn(X)), 5, col);
        H.text(ctx, label, view.X(0) + 8, top + 12, col, 12);
        return view;
      };
      draw(0, { x0: 0, x1: 6, y0: -0.5, y1: 3.4 }, f2, true, pal.primary, 'f(x) — hàm tốc độ', 6);
      const vb = draw(half, { x0: 0, x1: 6, y0: -0.5, y1: 14 }, A2, false, pal.secondary, 'A(x) — diện tích tích lũy', X);
      const d = 0.01, slope = (A2(X + d) - A2(X)) / d;
      ro.set(`x = ${fmt(X, 1)} · A(x) = <b>${fmt(A2(X))}</b> · độ dốc A′(x) ≈ <b class="k-b">${fmt(slope, 3)}</b> = f(x) = <b class="k-a">${fmt(f2(X), 3)}</b> ✓ (đạo hàm của diện tích chính là chiều cao)`);
    }
    function redraw() { if (!st) return; const pal = H.palette(); st.ctx.clearRect(0, 0, st.w, st.h); if (tab === 'tan') drawTan(pal); else drawFtc(pal); }
    const ro = H.readout(root);
    const sub = H.el('div', 'mv-sub');
    function build() {
      sub.innerHTML = '';
      if (tab === 'tan') {
        H.slider(sub, 'h', 0.01, 2.2, 0.01, h, (v) => { h = v; redraw(); }, (v) => fmt(v));
        H.button(sub, 'h → 0', () => { const id = setInterval(() => { h = Math.max(0.01, h * 0.88); redraw(); if (h <= 0.011) { clearInterval(id); build(); } }, 40); });
      } else H.slider(sub, 'x', 0.2, 6, 0.05, X, (v) => { X = v; redraw(); }, (v) => fmt(v, 1));
    }
    H.segmented(controls, [{ id: 'tan', label: 'Cát tuyến → tiếp tuyến' }, { id: 'ftc', label: 'Quét diện tích A(x)' }], tab, (t) => { tab = t; build(); st.canvas.style.height = ''; redraw(); });
    controls.appendChild(sub); build();
    st = H.setupCanvas(stage, 0.66, redraw); redraw();
    return { redraw };
  });

  // ---------- 6. Tiếp tuyến lăn & bánh răng ----------
  MV.register('optimization-gears-peak', ({ root, stage, controls, helpers: H }) => {
    let tab = 'peak', x0 = -2.2, T1 = 20, T2 = 12, T4 = 15, phase = 0, st;
    const f = (x) => x * x * x / 3 - 2 * x, df = (x) => x * x - 2;
    const loop = H.createLoop(stage, (dt) => { phase += dt * 1.2; redraw(); });
    function drawPeak(pal) {
      const { ctx } = st, v = { x0: -3.2, x1: 3.2, y0: -3, y1: 3 }, view = H.makeView(st, v, 26);
      H.axes(ctx, st, view, v, pal, 1);
      H.curve(ctx, view, f, -3.2, 3.2, pal.ink, 2.5);
      const m = df(x0), y0 = f(x0), flat = Math.abs(m) < 0.2, col = flat ? pal.danger : pal.tertiary;
      H.line(ctx, view.X(x0 - 1), view.Y(y0 - m), view.X(x0 + 1), view.Y(y0 + m), col, 3);
      H.dot(ctx, view.X(x0), view.Y(y0), 6, col);
      const r = Math.sqrt(2);
      [[-r, 'cực đại'], [r, 'cực tiểu']].forEach(([x, s]) => { H.dot(ctx, view.X(x), view.Y(f(x)), 3, pal.muted); H.text(ctx, s, view.X(x), view.Y(f(x)) + (x < 0 ? -14 : 16), pal.muted, 11, 'center'); });
      ro.set(`f(x) = x³/3 − 2x · x = ${fmt(x0, 2)} · f′(x) = <b class="${flat ? 'k-d' : 'k-c'}">${fmt(m, 2)}</b> ` + (flat ? `→ tiếp tuyến nằm ngang: <b>${x0 < 0 ? 'cực đại' : 'cực tiểu'}</b> (f″ ${x0 < 0 ? '< 0' : '> 0'})` : (m > 0 ? '→ đang leo dốc' : '→ đang xuống dốc')));
    }
    function gear(ctx, cx, cy, r, teeth, ang, col, fill, pal) {
      ctx.save(); ctx.translate(cx, cy); ctx.rotate(ang);
      ctx.beginPath();
      for (let i = 0; i < teeth * 2; i++) { const a = (Math.PI * i) / teeth, rr = i % 2 ? r * 0.86 : r * 1.06; const a2 = a + Math.PI / teeth; ctx.lineTo(rr * Math.cos(a), rr * Math.sin(a)); ctx.lineTo(rr * Math.cos(a2), rr * Math.sin(a2)); }
      ctx.closePath(); ctx.fillStyle = fill; ctx.fill(); ctx.strokeStyle = col; ctx.lineWidth = 2; ctx.stroke();
      ctx.beginPath(); ctx.moveTo(0, 0); ctx.lineTo(r * 0.8, 0); ctx.strokeStyle = col; ctx.lineWidth = 3; ctx.stroke();
      ctx.restore();
      H.dot(ctx, cx, cy, 3, pal.ink);
    }
    function drawGears(pal) {
      const { ctx, w, h } = st, t3 = 8;
      const kk = Math.min((w - 24) / (T1 + T2 / 2 + t3 / 2 + T4), 6);
      const r1 = T1 * kk / 2, r2 = T2 * kk / 2, r3 = t3 * kk / 2, r4 = T4 * kk / 2;
      const cy = h / 2, c1 = 12 + r1, c2 = c1 + r1 + r2, c4 = c2 + r3 + r4;
      const a1 = phase, a2 = -a1 * T1 / T2, a4 = -a2 * t3 / T4;
      gear(ctx, c1, cy, r1, T1, a1, pal.primary, pal.fillA, pal);
      gear(ctx, c2, cy, r2, T2, a2, pal.secondary, pal.fillB, pal);
      gear(ctx, c2, cy, r3, t3, a2, pal.ink, pal.panel, pal);
      gear(ctx, c4, cy, r4, T4, a4, pal.tertiary, pal.fillA, pal);
      H.text(ctx, 'x', c1, cy + r1 + 16, pal.primary, 13, 'center');
      H.text(ctx, 'u', c2, cy + r2 + 16, pal.secondary, 13, 'center');
      H.text(ctx, 'y', c4, cy + r4 + 16, pal.tertiary, 13, 'center');
      const dudx = T1 / T2, dydu = t3 / T4;
      ro.set(`<span class="k-b">du/dx = ${T1}/${T2} = ${fmt(dudx)}</span> · <span class="k-c">dy/du = ${t3}/${T4} = ${fmt(dydu)}</span> → dy/dx = du/dx · dy/du = <b>${fmt(dudx * dydu, 3)}</b> (nhân các tỉ số truyền)`);
    }
    function redraw() { if (!st) return; const pal = H.palette(); st.ctx.clearRect(0, 0, st.w, st.h); if (tab === 'peak') drawPeak(pal); else drawGears(pal); }
    const ro = H.readout(root);
    const sub = H.el('div', 'mv-sub');
    function build() {
      sub.innerHTML = ''; loop.pause();
      if (tab === 'peak') H.slider(sub, 'x', -3, 3, 0.02, x0, (v) => { x0 = v; redraw(); }, (v) => fmt(v, 2));
      else {
        H.playButton(sub, loop, '▶ Quay', '⏸ Dừng');
        H.slider(sub, 'Răng x', 8, 30, 1, T1, (v) => { T1 = v; redraw(); });
        H.slider(sub, 'Răng u', 8, 30, 1, T2, (v) => { T2 = v; redraw(); });
        H.slider(sub, 'Răng y', 8, 30, 1, T4, (v) => { T4 = v; redraw(); });
      }
    }
    H.segmented(controls, [{ id: 'peak', label: 'Tiếp tuyến lăn' }, { id: 'gear', label: 'Bánh răng (chain rule)' }], tab, (t) => { tab = t; build(); redraw(); });
    controls.appendChild(sub); build();
    st = H.setupCanvas(stage, 0.6, redraw); redraw();
    return { redraw };
  });

  // ---------- 7. Tổng Riemann & khối tròn xoay ----------
  MV.register('riemann-and-revolution', ({ root, stage, controls, helpers: H }) => {
    let tab = 'sum', n = 8, side = 'M', st;
    const f = (x) => 1 + 0.5 * Math.sin(1.3 * x) + 0.2 * x, A = 0, B = 4;
    const exactA = integrate(f, A, B, 4000), exactV = Math.PI * integrate((x) => f(x) * f(x), A, B, 4000);
    const xs = (i) => A + ((B - A) * i) / n;
    function drawSum(pal) {
      const { ctx } = st, v = { x0: -0.3, x1: 4.3, y0: -0.2, y1: 2.6 }, view = H.makeView(st, v, 26);
      H.axes(ctx, st, view, v, pal, 1);
      let sum = 0; const dx = (B - A) / n;
      for (let i = 0; i < n; i++) {
        const xl = xs(i), xr = xs(i + 1), hh = f(side === 'L' ? xl : side === 'R' ? xr : (xl + xr) / 2); sum += hh * dx;
        ctx.fillStyle = pal.fillA; ctx.fillRect(view.X(xl), view.Y(hh), view.X(xr) - view.X(xl), view.Y(0) - view.Y(hh));
        ctx.strokeStyle = pal.primary; ctx.lineWidth = 1; ctx.strokeRect(view.X(xl), view.Y(hh), view.X(xr) - view.X(xl), view.Y(0) - view.Y(hh));
      }
      H.curve(ctx, view, f, A, B, pal.ink, 2.5);
      ro.set(`n = <b>${n}</b> hình chữ nhật (${side === 'L' ? 'trái' : side === 'R' ? 'phải' : 'giữa'}) · tổng = <b>${fmt(sum, 4)}</b> · tích phân đúng = ${fmt(exactA, 4)} · sai lệch ${fmt(Math.abs(sum - exactA), 4)}`);
    }
    function drawRev(pal) {
      const { ctx } = st, v = { x0: -0.3, x1: 4.3, y0: -2.2, y1: 2.2 }, view = H.makeView(st, v, 26);
      H.axes(ctx, st, view, v, pal, 1);
      let vol = 0; const dx = (B - A) / n;
      for (let i = 0; i < n; i++) {
        const xl = xs(i), xr = xs(i + 1), r = f((xl + xr) / 2); vol += Math.PI * r * r * dx;
        ctx.fillStyle = i % 2 ? pal.fillB : pal.fillA; ctx.fillRect(view.X(xl), view.Y(r), view.X(xr) - view.X(xl), view.Y(-r) - view.Y(r));
        ctx.strokeStyle = pal.muted; ctx.lineWidth = 1; ctx.beginPath(); ctx.ellipse(view.X(xr), view.Y(0), Math.max(2, (view.X(xr) - view.X(xl)) * 0.18), view.Y(0) - view.Y(f(xr)), 0, 0, TAU); ctx.stroke();
      }
      H.curve(ctx, view, f, A, B, pal.ink, 2.5); H.curve(ctx, view, (x) => -f(x), A, B, pal.ink, 2.5);
      ro.set(`n = <b>${n}</b> lát đồng xu · V ≈ π·Σ f(xᵢ)²·Δx = <b>${fmt(vol, 3)}</b> · V đúng = π∫f² = ${fmt(exactV, 3)}`);
    }
    function redraw() { if (!st) return; const pal = H.palette(); st.ctx.clearRect(0, 0, st.w, st.h); if (tab === 'sum') drawSum(pal); else drawRev(pal); }
    const ro = H.readout(root);
    const sub = H.el('div', 'mv-sub');
    function build() {
      sub.innerHTML = '';
      H.slider(sub, 'n', 1, 60, 1, n, (x) => { n = x; redraw(); });
      if (tab === 'sum') H.segmented(sub, [{ id: 'L', label: 'Trái' }, { id: 'M', label: 'Giữa' }, { id: 'R', label: 'Phải' }], side, (s) => { side = s; redraw(); });
    }
    H.segmented(controls, [{ id: 'sum', label: 'Tổng Riemann' }, { id: 'rev', label: 'Khối tròn xoay' }], tab, (t) => { tab = t; build(); redraw(); });
    controls.appendChild(sub); build();
    st = H.setupCanvas(stage, 0.58, redraw); redraw();
    return { redraw };
  });

  // ---------- 8. Lưới 1000 người & Bayes ----------
  MV.register('bayes-population-grid', ({ root, stage, controls, helpers: H }) => {
    let prev = 1, sens = 99, spec = 95, st;
    const N = 1000, COLS = 40, ROWS = 25;
    function counts() {
      const sick = Math.round((N * prev) / 100), tp = Math.round((sick * sens) / 100), fn = sick - tp;
      const healthy = N - sick, fp = Math.round((healthy * (100 - spec)) / 100), tn = healthy - fp;
      return { sick, tp, fn, healthy, fp, tn };
    }
    function redraw() {
      if (!st) return;
      const pal = H.palette(), { ctx, w, h } = st, c = counts();
      ctx.clearRect(0, 0, w, h);
      const gh = h - 28, cell = Math.min((w - 12) / COLS, gh / ROWS), ox = (w - cell * COLS) / 2, oy = 4;
      const kinds = [[c.tp, pal.primary, 'TP'], [c.fn, pal.muted, 'FN'], [c.fp, pal.tertiary, 'FP'], [c.tn, pal.grid, 'TN']];
      let idx = 0;
      kinds.forEach(([cnt, col]) => {
        for (let j = 0; j < cnt; j++, idx++) {
          const cx = ox + (idx % COLS) * cell + cell / 2, cy = oy + Math.floor(idx / COLS) * cell + cell / 2;
          H.dot(ctx, cx, cy, cell * 0.36, col);
        }
      });
      const ly = h - 12; let lx = 8;
      [['● Dương tính thật ' + c.tp, pal.primary], ['● Âm tính giả ' + c.fn, pal.muted], ['● Dương tính giả ' + c.fp, pal.tertiary], ['● Âm tính thật ' + c.tn, pal.axis]].forEach(([s, col]) => {
        H.text(ctx, s, lx, ly, col, 11); lx += s.length * 6.2 + 12;
      });
      const pos = c.tp + c.fp, post = pos ? (100 * c.tp) / pos : 0;
      ro.set(`Trong ${N} người: ${c.sick} bệnh · ${c.healthy} khỏe. Có <b>${pos}</b> ca dương tính, trong đó thật sự bệnh: <b class="k-a">${c.tp}</b>, báo nhầm: <b class="k-c">${c.fp}</b> → P(bệnh | +) = ${c.tp}/${pos} = <b>${fmt(post, 1)}%</b>`);
    }
    const ro = H.readout(root);
    const sl = [];
    sl.push(H.slider(controls, 'Tỉ lệ mắc bệnh', 0.1, 30, 0.1, prev, (v) => { prev = v; redraw(); }, (v) => fmt(v, 1) + '%'));
    sl.push(H.slider(controls, 'Độ nhạy', 50, 100, 1, sens, (v) => { sens = v; redraw(); }, (v) => v + '%'));
    sl.push(H.slider(controls, 'Độ đặc hiệu', 50, 100, 1, spec, (v) => { spec = v; redraw(); }, (v) => v + '%'));
    H.button(controls, 'Đặt lại: 1% / 99% / 95%', () => { prev = 1; sens = 99; spec = 95; sl.forEach((x, i) => x.set([1, 99, 95][i])); redraw(); });
    st = H.setupCanvas(stage, 0.68, redraw); redraw();
    return { redraw };
  });
})();
