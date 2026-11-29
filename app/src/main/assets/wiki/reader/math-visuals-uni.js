(() => {
  'use strict';
  const MV = window.MathVisuals;
  if (!MV) return;
  const H = MV.H;
  const TAU = Math.PI * 2;
  const fmt = (v, d) => v.toFixed(d === undefined ? 2 : d).replace('.', ',');

  // ---------- 1. Taylor ----------
  MV.register('taylor-poly-fit', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.62);
    const out = H.readout(root);
    let fn = 'sin', deg = 3, anim = 0;
    const fact = (n) => { let r = 1; for (let i = 2; i <= n; i++) r *= i; return r; };
    const F = {
      sin: { f: Math.sin, name: 'sin x', c: (k) => (k % 2 ? ((k - 1) / 2 % 2 ? -1 : 1) / fact(k) : 0), v: { x0: -7, x1: 7, y0: -3, y1: 3 } },
      cos: { f: Math.cos, name: 'cos x', c: (k) => (k % 2 ? 0 : (k / 2 % 2 ? -1 : 1) / fact(k)), v: { x0: -7, x1: 7, y0: -3, y1: 3 } },
      exp: { f: Math.exp, name: 'eˣ', c: (k) => 1 / fact(k), v: { x0: -4, x1: 4, y0: -2, y1: 12 } },
    };
    const poly = (x) => { let s = 0; for (let k = 0; k <= deg; k++) s += F[fn].c(k) * Math.pow(x, k); return s; };
    function redraw() {
      const pal = H.palette(), ctx = st.ctx, v = F[fn].v;
      const view = H.makeView(st, v, 18);
      H.axes(ctx, st, view, v, pal, fn === 'exp' ? 2 : 1);
      ctx.save(); ctx.beginPath(); ctx.rect(0, 0, st.w, st.h); ctx.clip();
      H.curve(ctx, view, F[fn].f, v.x0, v.x1, pal.primary, 2.5, 300);
      H.curve(ctx, view, (x) => { const y = poly(x); return Math.abs(y) > 1e3 ? NaN : y; }, v.x0, v.x1, pal.tertiary, 2.5, 300);
      ctx.restore();
      H.line(ctx, view.X(0), view.Y(v.y0), view.X(0), view.Y(v.y1), pal.axis, 1);
      H.text(ctx, F[fn].name, 10, 12, pal.primary, 13);
      H.text(ctx, 'đa thức bậc ' + deg, 10, 30, pal.tertiary, 13);
      const x = fn === 'exp' ? 1 : 2, err = Math.abs(F[fn].f(x) - poly(x));
      H.dot(ctx, view.X(x), view.Y(F[fn].f(x)), 4, pal.danger);
      out.set('Tại x = ' + x + ': thật = <b>' + fmt(F[fn].f(x), 5) + '</b>, đa thức = <b>' + fmt(poly(x), 5) + '</b>, sai số = <b>' + err.toExponential(2).replace('.', ',') + '</b>');
    }
    const sl = H.slider(controls, 'Bậc đa thức', 0, 11, 1, deg, (v) => { deg = v; redraw(); });
    H.segmented(controls, [{ id: 'sin', label: 'sin' }, { id: 'cos', label: 'cos' }, { id: 'exp', label: 'eˣ' }], fn, (id) => { fn = id; redraw(); });
    const loop = H.createLoop(root, (dt) => { anim += dt; if (anim > 0.7) { anim = 0; deg = deg >= 11 ? 0 : deg + 1; sl.set(deg); redraw(); } });
    H.playButton(controls, loop);
    redraw();
    return { redraw };
  });

  // ---------- 2. Gradient descent ----------
  MV.register('gradient-descent-contour', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.75);
    const out = H.readout(root);
    const v = { x0: -3, x1: 3, y0: -2, y1: 2 };
    let eta = 0.1, path = [[2, 1]], acc = 0;
    const f = (x, y) => x * x + 3 * y * y;
    const stepOnce = () => { const [x, y] = path[path.length - 1]; if (path.length > 60) return; path.push([x - eta * 2 * x, y - eta * 6 * y]); };
    function redraw() {
      const pal = H.palette(), ctx = st.ctx;
      const view = H.makeView(st, v, 14);
      H.axes(ctx, st, view, v, pal, 0);
      [0.5, 1, 2, 4, 7, 10, 14].forEach((k) => {
        ctx.save(); ctx.strokeStyle = pal.grid; ctx.lineWidth = 1.5; ctx.beginPath();
        for (let i = 0; i <= 80; i++) { const a = (i / 80) * TAU, px = view.X(Math.sqrt(k) * Math.cos(a)), py = view.Y(Math.sqrt(k / 3) * Math.sin(a)); i ? ctx.lineTo(px, py) : ctx.moveTo(px, py); }
        ctx.stroke(); ctx.restore();
      });
      H.dot(ctx, view.X(0), view.Y(0), 4, pal.primary);
      ctx.save(); ctx.strokeStyle = pal.secondary; ctx.lineWidth = 2; ctx.beginPath();
      path.forEach((p, i) => (i ? ctx.lineTo(view.X(p[0]), view.Y(p[1])) : ctx.moveTo(view.X(p[0]), view.Y(p[1])))); ctx.stroke(); ctx.restore();
      path.forEach((p, i) => H.dot(ctx, view.X(p[0]), view.Y(p[1]), i === path.length - 1 ? 6 : 3, i === 0 ? pal.danger : pal.secondary));
      const [x, y] = path[path.length - 1];
      if (isFinite(x) && Math.abs(x) < 50) H.arrow(ctx, view.X(x), view.Y(y), view.X(x - 0.12 * 2 * x), view.Y(y - 0.12 * 6 * y), pal.tertiary, 2);
      H.text(ctx, 'f = x² + 3y²', 8, 10, pal.muted, 12);
      out.set('Bước <b>' + (path.length - 1) + '</b>: (x, y) = (' + fmt(x) + '; ' + fmt(y) + '), f = <b>' + fmt(f(x, y)) + '</b>, ∇f = (' + fmt(2 * x) + '; ' + fmt(6 * y) + ')' + (eta > 0.33 ? ' — <b>η quá lớn: văng ra xa!</b>' : ''));
    }
    const reset = (x, y) => { path = [[x, y]]; redraw(); };
    H.onPointer(st.canvas, (px, py, t) => { if (t === 'up') return; const view = H.makeView(st, v, 14); reset(Math.max(-2.9, Math.min(2.9, view.invX(px))), Math.max(-1.9, Math.min(1.9, view.invY(py)))); });
    H.slider(controls, 'Tốc độ học η', 0.02, 0.4, 0.01, eta, (e) => { eta = e; path = [path[0]]; redraw(); }, (e) => fmt(e));
    const loop = H.createLoop(root, (dt) => { acc += dt; if (acc > 0.45) { acc = 0; stepOnce(); redraw(); } });
    H.playButton(controls, loop);
    H.button(controls, 'Bước +1', () => { stepOnce(); redraw(); });
    H.button(controls, 'Đặt lại', () => reset(2, 1));
    redraw();
    return { redraw };
  });

  // ---------- 3. ODE slope field ----------
  MV.register('ode-slope-field', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.7);
    const out = H.readout(root);
    const P = {
      decay: { name: 'y′ = −0,14·y', f: (t, y) => -0.14 * y, v: { x0: 0, x1: 20, y0: 0, y1: 100 }, init: [0, 100], eq: 'Phân rã: y = y₀·e^(−kt)' },
      cool: { name: 'T′ = −k(T − 25)', f: (t, y) => -0.0875 * (y - 25), v: { x0: 0, x1: 30, y0: 0, y1: 100 }, init: [0, 90], eq: 'Nguội Newton: T → 25°C' },
      logi: { name: 'P′ = 0,5·P(1 − P/10)', f: (t, y) => 0.5 * y * (1 - y / 10), v: { x0: 0, x1: 20, y0: 0, y1: 14 }, init: [0, 1], eq: 'Logistic: P → 10 (sức chứa)' },
    };
    let key = 'cool', ic = P.cool.init.slice();
    function redraw() {
      const pal = H.palette(), ctx = st.ctx, m = P[key], v = m.v;
      const view = H.makeView(st, v, 22);
      H.axes(ctx, st, view, v, pal, 0);
      const nx = 18, ny = 11;
      for (let i = 0; i <= nx; i++) for (let j = 0; j <= ny; j++) {
        const t = v.x0 + ((v.x1 - v.x0) * i) / nx, y = v.y0 + ((v.y1 - v.y0) * j) / ny;
        const sl = m.f(t, y), dx = 1, dy = (sl * (st.w - 44) / (v.x1 - v.x0)) / ((st.h - 44) / (v.y1 - v.y0));
        const a = Math.atan2(-dy * ((st.h - 44) / (v.y1 - v.y0)) / ((st.w - 44) / (v.x1 - v.x0)) * 0 - (sl * ((st.h - 44) / (v.y1 - v.y0))), (st.w - 44) / (v.x1 - v.x0));
        const cx = view.X(t), cy = view.Y(y), L = Math.min((st.w - 44) / nx, 40) * 0.34;
        H.line(ctx, cx - L * Math.cos(a), cy - L * Math.sin(a), cx + L * Math.cos(a), cy + L * Math.sin(a), pal.grid, 1.5);
      }
      // RK4 integration of the solution
      const pts = [], h = (v.x1 - v.x0) / 300; let t = ic[0], y = ic[1];
      for (let i = 0; i < 301 && t <= v.x1; i++) {
        pts.push([t, y]);
        const k1 = m.f(t, y), k2 = m.f(t + h / 2, y + h * k1 / 2), k3 = m.f(t + h / 2, y + h * k2 / 2), k4 = m.f(t + h, y + h * k3);
        y += (h * (k1 + 2 * k2 + 2 * k3 + k4)) / 6; t += h;
      }
      ctx.save(); ctx.beginPath(); ctx.rect(0, 0, st.w, st.h); ctx.clip(); ctx.strokeStyle = pal.primary; ctx.lineWidth = 3; ctx.beginPath();
      pts.forEach((p, i) => (i ? ctx.lineTo(view.X(p[0]), view.Y(p[1])) : ctx.moveTo(view.X(p[0]), view.Y(p[1])))); ctx.stroke(); ctx.restore();
      H.dot(ctx, view.X(ic[0]), view.Y(ic[1]), 7, pal.danger);
      H.text(ctx, 'thời gian t', st.w - 8, st.h - 8, pal.muted, 11, 'right');
      out.set('<b>' + m.name + '</b> — ' + m.eq + '. Điều kiện đầu: (0; <b>' + fmt(ic[1], 1) + '</b>). Kéo chấm đỏ lên/xuống.');
    }
    H.onPointer(st.canvas, (px, py, tp) => {
      if (tp === 'up') return; const m = P[key], view = H.makeView(st, m.v, 22);
      ic[1] = Math.max(m.v.y0 + (m.v.y1 - m.v.y0) * 0.01, Math.min(m.v.y1, view.invY(py))); redraw();
    });
    H.segmented(controls, [{ id: 'decay', label: 'Phân rã' }, { id: 'cool', label: 'Nguội Newton' }, { id: 'logi', label: 'Logistic' }], key, (id) => { key = id; ic = P[id].init.slice(); redraw(); });
    redraw();
    return { redraw };
  });

  // ---------- 4. Matrix eigen ----------
  MV.register('matrix-eigen-transform', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.78);
    const out = H.readout(root);
    const MS = { A: { m: [4, 1, 2, 3], n: 'A = [[4, 1], [2, 3]]' }, rot: { m: [0, -1, 1, 0], n: 'Xoay 90°' }, shear: { m: [1, 1, 0, 1], n: 'Trượt [[1, 1], [0, 1]]' }, scale: { m: [2, 0, 0, 0.5], n: 'Co giãn [[2, 0], [0, 0,5]]' } };
    let key = 'A', tt = 1, ang = 0.3;
    const S = 1 / 9;
    function redraw() {
      const pal = H.palette(), ctx = st.ctx, M = MS[key].m;
      const u = (Math.min(st.w, st.h / 0.78 * 0.78) / 2) * S * 1.5 / 1.5 * 1.0;
      const cx = st.w / 2, cy = st.h / 2, un = st.h / 11;
      const a = 1 + (M[0] - 1) * tt, b = M[1] * tt, c = M[2] * tt, d = 1 + (M[3] - 1) * tt;
      const P = (x, y) => [cx + (a * x + b * y) * un, cy - (c * x + d * y) * un];
      ctx.clearRect(0, 0, st.w, st.h);
      for (let i = -12; i <= 12; i++) {
        const col = i === 0 ? pal.axis : pal.grid;
        let p = P(i, -12), q = P(i, 12); H.line(ctx, p[0], p[1], q[0], q[1], col, i === 0 ? 1.5 : 1);
        p = P(-12, i); q = P(12, i); H.line(ctx, p[0], p[1], q[0], q[1], col, i === 0 ? 1.5 : 1);
      }
      const eig = (key === 'A') ? [[1, 1, pal.primary, 5], [1, -2, pal.secondary, 2]] : (key === 'shear' ? [[1, 0, pal.primary, 1]] : (key === 'scale' ? [[1, 0, pal.primary, 2], [0, 1, pal.secondary, 0.5]] : []));
      eig.forEach((e) => { const l = 6 / Math.hypot(e[0], e[1]); H.line(ctx, cx - e[0] * l * un, cy + e[1] * l * un, cx + e[0] * l * un, cy - e[1] * l * un, e[2], 1.5, [6, 4]); });
      let p = P(1, 0); H.arrow(ctx, cx, cy, p[0], p[1], pal.danger, 2.5); H.text(ctx, 'e₁', p[0] + 8, p[1] - 8, pal.danger, 12);
      p = P(0, 1); H.arrow(ctx, cx, cy, p[0], p[1], pal.tertiary, 2.5); H.text(ctx, 'e₂', p[0] + 8, p[1] - 8, pal.tertiary, 12);
      const vx = Math.cos(ang), vy = Math.sin(ang), tp = P(vx, vy);
      H.arrow(ctx, cx, cy, tp[0], tp[1], pal.ink, 3);
      const ex = Math.hypot(M[0] * vx + M[1] * vy, M[2] * vx + M[3] * vy);
      let near = '';
      eig.forEach((e, i) => { const th = Math.atan2(e[1], e[0]); let df = Math.abs(((ang - th + Math.PI * 3) % Math.PI) - Math.PI / 2); df = Math.PI / 2 - df; if (df < 0.08) near = ' — <b>trùng hướng riêng λ = ' + fmt(e[3], 1) + '!</b>'; });
      out.set(MS[key].n + ', t = ' + fmt(tt) + '. Vector thử dài ' + fmt(ex) + ' lần' + near);
    }
    H.slider(controls, 'Biến đổi I → A', 0, 1, 0.01, tt, (v) => { tt = v; redraw(); }, (v) => fmt(v));
    H.segmented(controls, Object.keys(MS).map((k) => ({ id: k, label: k === 'A' ? 'A' : MS[k].n.split(' ')[0] })), key, (id) => { key = id; redraw(); });
    const loop = H.createLoop(root, (dt) => { ang += dt * 0.5; redraw(); });
    H.playButton(controls, loop, '▶ Quay vector', '⏸ Dừng');
    redraw();
    return { redraw };
  });

  // ---------- 5. Square symmetry group ----------
  MV.register('square-symmetry-group', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.8);
    const out = H.readout(root);
    let d4 = false;
    // state: perm of corner colors: pos[i] = color index at position i (0=TL,1=TR,2=BR,3=BL)
    let cur = [0, 1, 2, 3], from = [0, 1, 2, 3], prog = 1, lastOp = 'r0', sel = null;
    const rot = (p) => [p[3], p[0], p[1], p[2]];                    // r1: rotate 90° clockwise
    const flipH = (p) => [p[1], p[0], p[3], p[2]];                  // s: reflect across vertical axis
    const names4 = ['r0', 'r1', 'r2', 'r3'], names8 = ['r0', 'r1', 'r2', 'r3', 's0', 's1', 's2', 's3'];
    const apply = (name, p) => { const k = +name[1]; let q = p.slice(); if (name[0] === 's') q = flipH(q); for (let i = 0; i < (name[0] === 's' ? 0 : k); i++) q = rot(q); if (name[0] === 's') for (let i = 0; i < k; i++) q = rot(q); return q; };
    const key = (p) => p.join('');
    function whichOp(p) { return names8.find((n) => key(apply(n, [0, 1, 2, 3])) === key(p)); }
    // composite: apply op a then op b to the square
    const comp = (a, b) => whichOp(apply(b, apply(a, [0, 1, 2, 3])));
    function redraw() {
      const pal = H.palette(), ctx = st.ctx; ctx.clearRect(0, 0, st.w, st.h);
      const ops = d4 ? names8 : names4, n = ops.length;
      const sqW = Math.min(st.w * 0.4, st.h * 0.55), sx = st.w * 0.22, sy = st.h * 0.42;
      // square (animate interpolation by angle for rotation, fade otherwise)
      const cols = [pal.primary, pal.secondary, pal.tertiary, pal.danger];
      const corners = [[-1, -1], [1, -1], [1, 1], [-1, 1]];
      const ease = prog * prog * (3 - 2 * prog);
      const draw = (p, alpha) => {
        ctx.save(); ctx.globalAlpha = alpha; ctx.translate(sx, sy);
        const h = sqW / 2; ctx.strokeStyle = pal.ink; ctx.lineWidth = 2; ctx.strokeRect(-h, -h, sqW, sqW);
        corners.forEach((c, i) => { H.dot(ctx, c[0] * h * 0.8, c[1] * h * 0.8, 11, cols[p[i]]); H.text(ctx, 'ABCD'[p[i]], c[0] * h * 0.8, c[1] * h * 0.8, '#fff', 12, 'center'); });
        ctx.restore();
      };
      draw(from, 1 - ease); draw(cur, ease);
      H.text(ctx, 'vừa làm: ' + lastOp, sx, sy + sqW / 2 + 22, pal.muted, 13, 'center');
      // Cayley table
      const tx = st.w * 0.46, ty = 14, tw = st.w * 0.52, cell = Math.min(tw / (n + 1), (st.h - 28) / (n + 1));
      const tcol = (i) => tx + (i + 1) * cell, trow = (i) => ty + (i + 1) * cell;
      H.text(ctx, '∗', tx + cell / 2, ty + cell / 2, pal.muted, 12, 'center');
      ops.forEach((o, i) => { H.text(ctx, o, tcol(i) + cell / 2, ty + cell / 2, pal.muted, 11, 'center'); H.text(ctx, o, tx + cell / 2, trow(i) + cell / 2, pal.muted, 11, 'center'); });
      const rowIdx = sel ? ops.indexOf(sel[0]) : -1, colIdx = sel && sel[1] ? ops.indexOf(sel[1]) : -1;
      ops.forEach((a, i) => ops.forEach((b, j) => {
        const r = comp(a, b), hi = (i === rowIdx && j === colIdx);
        if (hi) { ctx.fillStyle = pal.fillA; ctx.fillRect(tcol(j), trow(i), cell, cell); }
        else if (i === rowIdx || j === colIdx) { ctx.fillStyle = pal.fillB; ctx.globalAlpha = 0.5; ctx.fillRect(tcol(j), trow(i), cell, cell); ctx.globalAlpha = 1; }
        ctx.strokeStyle = pal.grid; ctx.strokeRect(tcol(j), trow(i), cell, cell);
        H.text(ctx, r, tcol(j) + cell / 2, trow(i) + cell / 2, hi ? pal.primary : pal.ink, 11, 'center');
      }));
    }
    let animT = 0;
    function doOp(name) {
      const prev = lastOp === 'r0' && sel === null ? 'r0' : (sel ? sel[1] || sel[0] : 'r0');
      from = cur; cur = apply(name, cur); prog = reduceMotionFlag ? 1 : 0; animT = 0;
      const first = whichOp(from);
      lastOp = name; sel = [first, name]; loop.play(); redraw();
      const res = comp(first, name);
      out.set('Làm <b>' + first + '</b> rồi <b>' + name + '</b> = <b>' + res + '</b>' + (d4 && (comp(first, name) !== comp(name, first)) ? ' — <b>không giao hoán</b>: ' + name + '∗' + first + ' = ' + comp(name, first) : ''));
    }
    const reduceMotionFlag = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const loop = H.createLoop(root, (dt) => { animT += dt; prog = Math.min(1, animT / 0.5); redraw(); if (prog >= 1) loop.pause(); });
    const btnRow = H.el('div', 'mv-seg'); controls.appendChild(btnRow);
    const rebuild = () => {
      btnRow.innerHTML = '';
      (d4 ? names8 : names4).slice(1).forEach((n) => { const b = H.el('button', 'mv-seg-btn', n); b.type = 'button'; b.addEventListener('click', () => doOp(n)); btnRow.appendChild(b); });
    };
    rebuild();
    H.button(controls, 'Đặt lại', () => { cur = [0, 1, 2, 3]; from = cur; prog = 1; lastOp = 'r0'; sel = null; out.set('Bấm một phép để làm. Phép tiếp theo sẽ được ghép sau phép trước.'); redraw(); });
    H.segmented(controls, [{ id: 'z4', label: 'Z4 (xoay)' }, { id: 'd4', label: 'D4 (xoay + lật)' }], 'z4', (id) => { d4 = id === 'd4'; cur = [0, 1, 2, 3]; from = cur; prog = 1; sel = null; lastOp = 'r0'; rebuild(); redraw(); });
    out.set('Bấm một phép: ô tương ứng trong bảng Cayley sáng lên (hàng = phép làm trước, cột = phép làm sau).');
    redraw();
    return { redraw };
  });

  // ---------- 6. Fourier epicycles ----------
  MV.register('fourier-epicycles-wave', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.62);
    const out = H.readout(root);
    let N = 3, time = 0, trail = [];
    const harm = () => { const a = []; for (let i = 0; i < N; i++) a.push(2 * i + 1); return a; };
    function redraw() {
      const pal = H.palette(), ctx = st.ctx; ctx.clearRect(0, 0, st.w, st.h);
      const R = Math.min(st.h * 0.2, st.w * 0.14), ox = st.w * 0.2, oy = st.h * 0.42, gx = st.w * 0.42, gw = st.w * 0.55;
      let x = ox, y = oy;
      harm().forEach((n, i) => {
        const r = (R * 4) / (n * Math.PI) * 0.78;
        ctx.save(); ctx.strokeStyle = pal.grid; ctx.lineWidth = 1; ctx.beginPath(); ctx.arc(x, y, r, 0, TAU); ctx.stroke(); ctx.restore();
        const nx = x + r * Math.cos(n * time), ny = y - r * Math.sin(n * time);
        H.line(ctx, x, y, nx, ny, pal.secondary, 1.5); x = nx; y = ny;
      });
      H.dot(ctx, x, y, 4, pal.danger);
      H.line(ctx, ox, oy - R * 1.3, gx, oy - R * 1.3, pal.axis, 0);
      H.line(ctx, x, y, gx, y, pal.tertiary, 1, [3, 3]);
      const amp = R * 4 / Math.PI * 0.78;
      H.line(ctx, gx, oy, gx + gw, oy, pal.axis, 1);
      H.line(ctx, gx, oy - amp * 1.1, gx, oy + amp * 1.1, pal.axis, 1);
      const sqY = (t) => ((((t % TAU) + TAU) % TAU) < Math.PI ? 1 : -1);
      ctx.save(); ctx.strokeStyle = pal.grid; ctx.lineWidth = 2; ctx.beginPath();
      for (let i = 0; i <= 120; i++) { const t = (i / 120) * 3 * Math.PI; const xx = gx + (i / 120) * gw * 0.95, yy = oy - sqY(-t + 0.0001) * -amp * 0.78; i ? ctx.lineTo(xx, yy) : ctx.moveTo(xx, yy); }
      ctx.stroke(); ctx.restore();
      trail.unshift(y); if (trail.length > 160) trail.pop();
      ctx.save(); ctx.strokeStyle = pal.primary; ctx.lineWidth = 2.5; ctx.beginPath();
      trail.forEach((yy, i) => { const xx = gx + i * (gw / 170); i ? ctx.lineTo(xx, yy) : ctx.moveTo(xx, yy); }); ctx.stroke(); ctx.restore();
      // spectrum
      const bx = st.w * 0.08, by = st.h * 0.97, bw = Math.min(26, st.w * 0.06), bh = st.h * 0.28;
      H.text(ctx, 'phổ biên độ 4/(nπ)', bx, by - bh - 14, pal.muted, 11);
      for (let n = 1; n <= 11; n++) {
        const act = n % 2 === 1 && n <= 2 * N - 1, v = n % 2 ? 4 / (n * Math.PI) : 0, hh = (v / 1.28) * bh;
        ctx.fillStyle = act ? pal.secondary : pal.grid; ctx.fillRect(bx + (n - 1) * (bw + 4), by - Math.max(hh, 1.5), bw, Math.max(hh, 1.5));
        H.text(ctx, '' + n, bx + (n - 1) * (bw + 4) + bw / 2, by + 0, pal.muted, 9, 'center');
      }
      out.set('Dùng <b>' + N + '</b> sóng sin lẻ: ' + harm().map((n) => 'sin ' + (n > 1 ? n : '') + 'x/' + n).join(' + ').replace(/\/1\b/, '') + '. Góc Gibbs vẫn vọt ~9%.');
    }
    H.slider(controls, 'Số hài', 1, 20, 1, N, (v) => { N = v; trail = []; redraw(); });
    const loop = H.createLoop(root, (dt) => { time += dt * 1.2; redraw(); });
    H.playButton(controls, loop);
    // always show at least one still frame
    redraw();
    return { redraw };
  });

  // ---------- 7. Konigsberg ----------
  MV.register('konigsberg-interactive', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.8);
    const out = H.readout(root);
    const nodes = { A: [0.5, 0.5], B: [0.5, 0.14], C: [0.5, 0.86], D: [0.84, 0.5] };
    const base = [['A', 'B', 1], ['A', 'B', -1], ['A', 'C', 1], ['A', 'C', -1], ['A', 'D', 0], ['B', 'D', 0], ['C', 'D', 0]];
    const extra = ['B', 'C', 0];
    let eight = false, used = new Set(), at = null, hover = null;
    const edges = () => (eight ? base.concat([extra]) : base);
    const deg = () => { const d = { A: 0, B: 0, C: 0, D: 0 }; edges().forEach((e) => { d[e[0]]++; d[e[1]]++; }); return d; };
    const pos = (k) => [nodes[k][0] * st.w * (k === 'D' ? 1 : 0.94), nodes[k][1] * st.h];
    function geom(e) { const p = pos(e[0]), q = pos(e[1]); const dx = q[0] - p[0], dy = q[1] - p[1], L = Math.hypot(dx, dy) || 1; const off = e[2] * 26; return { p, q, c: [(p[0] + q[0]) / 2 - (dy / L) * off, (p[1] + q[1]) / 2 + (dx / L) * off] }; }
    const bez = (g, t) => [(1 - t) * (1 - t) * g.p[0] + 2 * (1 - t) * t * g.c[0] + t * t * g.q[0], (1 - t) * (1 - t) * g.p[1] + 2 * (1 - t) * t * g.c[1] + t * t * g.q[1]];
    function redraw() {
      const pal = H.palette(), ctx = st.ctx; ctx.clearRect(0, 0, st.w, st.h);
      const d = deg();
      edges().forEach((e, i) => {
        const g = geom(e), u = used.has(i);
        ctx.save(); ctx.strokeStyle = u ? pal.secondary : (e === extra ? pal.tertiary : pal.ink); ctx.lineWidth = u ? 5 : 3.5;
        if (e === extra && !u) ctx.setLineDash([7, 5]);
        ctx.beginPath(); ctx.moveTo(g.p[0], g.p[1]); ctx.quadraticCurveTo(g.c[0], g.c[1], g.q[0], g.q[1]); ctx.stroke(); ctx.restore();
      });
      Object.keys(nodes).forEach((k) => {
        const p = pos(k), odd = d[k] % 2 === 1;
        H.dot(ctx, p[0], p[1], 20, k === at ? pal.secondary : pal.panel);
        ctx.save(); ctx.strokeStyle = pal.ink; ctx.lineWidth = 2; ctx.beginPath(); ctx.arc(p[0], p[1], 20, 0, TAU); ctx.stroke(); ctx.restore();
        H.text(ctx, k, p[0], p[1], k === at ? pal.bg : pal.ink, 16, 'center');
        const bx = p[0] + (k === 'D' ? 0 : 34), by = p[1] + (k === 'D' ? -34 : (k === 'B' ? -4 : 4));
        H.dot(ctx, bx, by, 13, odd ? pal.danger : pal.secondary);
        H.text(ctx, '' + d[k], bx, by, '#fff', 13, 'center');
      });
      const odds = Object.keys(d).filter((k) => d[k] % 2).length;
      const left = edges().length - used.size;
      let msg = 'Badge đỏ = đỉnh bậc lẻ (' + odds + '), xanh = bậc chẵn. ' + (odds === 0 || odds === 2 ? '<b>Có đường đi Euler!</b>' : '<b>Không có đường đi Euler</b> (cần ≤ 2 đỉnh lẻ).');
      if (at) msg += ' Đang ở <b>' + at + '</b>, còn ' + left + ' cầu' + (left === 0 ? ' — <b>đi hết rồi!</b>' : '.');
      else msg += ' Chạm một cây cầu để bắt đầu đi.';
      out.set(msg);
    }
    H.onPointer(st.canvas, (px, py, tp) => {
      if (tp !== 'down') return;
      let best = -1, bd = 22;
      edges().forEach((e, i) => { const g = geom(e); for (let s = 0; s <= 20; s++) { const p = bez(g, s / 20), dd = Math.hypot(p[0] - px, p[1] - py); if (dd < bd) { bd = dd; best = i; } } });
      if (best < 0 || used.has(best)) return;
      const e = edges()[best];
      if (at === null) { at = e[1]; used.add(best); at = e[1]; }
      else if (at === e[0]) { at = e[1]; used.add(best); }
      else if (at === e[1]) { at = e[0]; used.add(best); }
      else { out.set('Bạn đang ở <b>' + at + '</b>: chỉ đi được cầu nối với ' + at + '.'); return; }
      redraw();
    });
    H.button(controls, 'Đặt lại lối đi', () => { used = new Set(); at = null; redraw(); });
    const tb = H.button(controls, '＋ Thêm cầu thứ 8 (B–C)', () => { eight = !eight; used = new Set(); at = null; tb.textContent = eight ? '− Bỏ cầu thứ 8' : '＋ Thêm cầu thứ 8 (B–C)'; redraw(); }, 'mv-btn-primary');
    redraw();
    return { redraw };
  });

  // ---------- 8. CLT / Galton ----------
  MV.register('clt-galton-simulator', ({ root, stage, controls, helpers: H }) => {
    const st = H.setupCanvas(stage, 0.66);
    const out = H.readout(root);
    const D = {
      coin: { name: 'Đồng xu', s: () => (Math.random() < 0.5 ? 1 : 0), mu: 0.5, sd: 0.5 },
      die: { name: 'Xúc xắc', s: () => 1 + Math.floor(Math.random() * 6), mu: 3.5, sd: Math.sqrt(35 / 12) },
      skew: { name: 'Lệch (mũ)', s: () => Math.min(10, -Math.log(1 - Math.random()) * 1.5), mu: 1.5 * (1 - Math.exp(-6.67)) , sd: 1.5 },
    };
    let kind = 'coin', n = 10, data = [], acc = 0;
    const BINS = 31;
    function sample() { const d = D[kind]; let s = 0; for (let i = 0; i < n; i++) s += d.s(); return s / n; }
    function add(k) { for (let i = 0; i < k; i++) data.push(sample()); if (data.length > 20000) data.splice(0, data.length - 20000); redraw(); }
    function redraw() {
      const pal = H.palette(), ctx = st.ctx; ctx.clearRect(0, 0, st.w, st.h);
      const d = D[kind], se = d.sd / Math.sqrt(n), lo = d.mu - 4 * se, hi = d.mu + 4 * se;
      const px = 14, pw = st.w - 2 * px, base = st.h - 26, ph = st.h - 56;
      H.line(ctx, px, base, px + pw, base, pal.axis, 1.5);
      const bins = new Array(BINS).fill(0); let sum = 0;
      data.forEach((x) => { sum += x; const b = Math.floor(((x - lo) / (hi - lo)) * BINS); if (b >= 0 && b < BINS) bins[b]++; });
      const bw = (hi - lo) / BINS, total = Math.max(1, data.length);
      const dens = bins.map((c) => c / total / bw), peak = 1 / (se * Math.sqrt(TAU));
      const maxd = Math.max(peak, ...dens) * 1.1;
      dens.forEach((v, i) => { const h = (v / maxd) * ph; ctx.fillStyle = pal.fillA; ctx.fillRect(px + (i * pw) / BINS + 1, base - h, pw / BINS - 2, h); ctx.strokeStyle = pal.primary; ctx.lineWidth = 1; ctx.strokeRect(px + (i * pw) / BINS + 1, base - h, pw / BINS - 2, h); });
      ctx.save(); ctx.strokeStyle = pal.danger; ctx.lineWidth = 2.5; ctx.beginPath();
      for (let i = 0; i <= 160; i++) { const x = lo + ((hi - lo) * i) / 160, y = Math.exp(-0.5 * ((x - d.mu) / se) ** 2) * peak; const X = px + (i / 160) * pw, Y = base - (y / maxd) * ph; i ? ctx.lineTo(X, Y) : ctx.moveTo(X, Y); }
      ctx.stroke(); ctx.restore();
      H.text(ctx, fmt(lo, 2), px, base + 14, pal.muted, 11); H.text(ctx, fmt(d.mu, 2), px + pw / 2, base + 14, pal.muted, 11, 'center'); H.text(ctx, fmt(hi, 2), px + pw, base + 14, pal.muted, 11, 'right');
      H.text(ctx, 'cột: trung bình của ' + n + ' lần; đường đỏ: N(μ, σ²/n)', 8, 10, pal.muted, 12);
      out.set('<b>' + d.name + '</b>, n = <b>' + n + '</b>, số mẫu: <b>' + data.length + '</b>' + (data.length ? ', TB mẫu = ' + fmt(sum / data.length, 3) + ' (μ = ' + fmt(d.mu, 3) + ')' : '') + ', σ/√n = ' + fmt(se, 3));
    }
    H.segmented(controls, [{ id: 'coin', label: 'Đồng xu' }, { id: 'die', label: 'Xúc xắc' }, { id: 'skew', label: 'Lệch' }], kind, (id) => { kind = id; data = []; redraw(); });
    H.slider(controls, 'Cỡ mẫu n', 1, 100, 1, n, (v) => { n = v; data = []; redraw(); });
    H.button(controls, '+1', () => add(1));
    H.button(controls, '+100', () => add(100));
    H.button(controls, 'Xóa', () => { data = []; redraw(); });
    const loop = H.createLoop(root, (dt) => { acc += dt; if (acc > 0.05) { acc = 0; add(25); } });
    H.playButton(controls, loop, '▶ Tự động', '⏸ Dừng');
    redraw();
    return { redraw };
  });
})();
