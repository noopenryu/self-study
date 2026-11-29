(() => {
  'use strict';
  const MV = window.MathVisuals;
  if (!MV) return;
  const fmt = (v, d) => v.toFixed(d === undefined ? 2 : d).replace('.', ',');

  // ---------- 1. Pythagoras rearrangement ----------
  MV.register('pythagoras-rearrangement', ({ root, stage, controls, helpers: H, reduceMotion }) => {
    let a = 3, b = 4, t = 0, dir = 1;
    let st = null, out = null;
    st = H.setupCanvas(stage, 0.62, () => { if (st && out) redraw(); });
    out = H.readout(root);
    const loop = H.createLoop(root, (dt) => {
      t += dir * dt * 0.5;
      if (t >= 1) { t = 1; dir = -1; loop.pause(); pb.textContent = '▶ Chạy'; }
      if (t <= 0) { t = 0; dir = 1; }
      redraw();
    });
    const sa = H.slider(controls, 'Cạnh a', 1, 12, 1, a, (v) => { a = v; redraw(); });
    const sb = H.slider(controls, 'Cạnh b', 1, 12, 1, b, (v) => { b = v; redraw(); });
    H.segmented(controls, [{ id: '3,4', label: '3-4-5' }, { id: '5,12', label: '5-12-13' }, { id: '8,15', label: '8-15-17' }], '3,4', (id) => {
      const p = id.split(',').map(Number); a = p[0]; b = p[1]; sa.set(a); sb.set(b); redraw();
    });
    const pb = H.button(controls, '▶ Chạy', () => {
      if (reduceMotion) { t = t > 0.5 ? 0 : 1; redraw(); return; }
      if (t >= 1) { dir = -1; } else if (t <= 0) { dir = 1; }
      pb.textContent = loop.toggle() ? '⏸ Dừng' : '▶ Chạy';
    }, 'mv-btn-primary');
    H.button(controls, 'Đặt lại', () => { t = 0; dir = 1; loop.pause(); pb.textContent = '▶ Chạy'; redraw(); });
    const ease = (x) => x * x * (3 - 2 * x);

    function rightV(tri) {
      for (let i = 0; i < 3; i++) {
        const p = tri[i], q = tri[(i + 1) % 3], r = tri[(i + 2) % 3];
        if (Math.abs((q[0] - p[0]) * (r[0] - p[0]) + (q[1] - p[1]) * (r[1] - p[1])) < 1e-6) return [p, q, r];
      }
      return tri;
    }
    function redraw() {
      const pal = H.palette(), ctx = st.ctx, W = st.w, Hh = st.h;
      ctx.clearRect(0, 0, W, Hh);
      const s = a + b, c = Math.hypot(a, b);
      const side = Math.min(W * 0.8, Hh - 24);
      const u = side / s, ox = (W - side) / 2, oy = (Hh - side) / 2;
      const e = ease(t);
      const P = (p) => [ox + p[0] * u, oy + p[1] * u];
      const mix = (p, q) => [p[0] + (q[0] - p[0]) * e, p[1] + (q[1] - p[1]) * e];
      ctx.save(); ctx.strokeStyle = pal.axis; ctx.lineWidth = 1; ctx.setLineDash([4, 4]);
      ctx.strokeRect(ox, oy, side, side); ctx.restore();
      // Layout 2 (a^2 + b^2): two a x b rectangles leave squares [b,s]x[0,a] and [0,b]x[a,s].
      const L2 = [
        [[0, 0], [b, 0], [b, a]], [[0, 0], [0, a], [b, a]],
        [[b, a], [s, a], [s, s]], [[b, a], [b, s], [s, s]],
      ];
      // Layout 1 (c^2): four corner triangles leave a tilted square of side c.
      const L1 = [
        [[0, 0], [b, 0], [0, a]], [[b, 0], [s, 0], [s, b]],
        [[s, b], [s, s], [a, s]], [[a, s], [0, s], [0, a]],
      ];
      const sqA = [[b, 0], [s, 0], [s, a], [b, a]].map(P);
      const sqB = [[0, a], [b, a], [b, s], [0, s]].map(P);
      ctx.save(); ctx.globalAlpha = e; H.poly(ctx, [[b, 0], [s, b], [a, s], [0, a]].map(P), pal.fillB, pal.secondary, 2); ctx.restore();
      ctx.save(); ctx.globalAlpha = 1 - e; H.poly(ctx, sqA, pal.fillA, pal.primary, 2); H.poly(ctx, sqB, pal.fillA, pal.primary, 2); ctx.restore();
      L2.forEach((tri, i) => {
        const f = rightV(tri), g = rightV(L1[i]);
        const lf = Math.hypot(f[1][0] - f[0][0], f[1][1] - f[0][1]);
        const lg = Math.hypot(g[1][0] - g[0][0], g[1][1] - g[0][1]);
        const g2 = Math.abs(lf - lg) < 1e-6 ? g : [g[0], g[2], g[1]];
        H.poly(ctx, [0, 1, 2].map((k) => P(mix(f[k], g2[k]))), i % 2 ? pal.fillB : pal.fillA, pal.ink, 1.5);
      });
      if (e < 0.5) {
        H.text(ctx, 'a²', P([b + a / 2, a / 2])[0], P([b + a / 2, a / 2])[1], pal.primary, 14, 'center');
        H.text(ctx, 'b²', P([b / 2, a + b / 2])[0], P([b / 2, a + b / 2])[1], pal.primary, 14, 'center');
      } else {
        H.text(ctx, 'c²', P([s / 2, s / 2])[0], P([s / 2, s / 2])[1], pal.secondary, 15, 'center');
      }
      out.set(`a = <b>${a}</b>, b = <b>${b}</b>, c = √(a²+b²) = <b>${fmt(c)}</b><br>` +
        `a² + b² = ${a * a} + ${b * b} = <b>${a * a + b * b}</b> &nbsp;|&nbsp; c² = <b>${fmt(c * c)}</b>` +
        (Math.abs(c - Math.round(c)) < 1e-9 ? ' &nbsp;✓ bộ ba Pythagoras' : ''));
    }
    redraw();
    return { redraw };
  });

  // ---------- 2. Thales: sun & shadow ----------
  MV.register('thales-sun-shadow', ({ root, stage, controls, helpers: H }) => {
    let ang = 40, mode = 'sun';
    let st = null, out = null;
    st = H.setupCanvas(stage, 0.66, () => { if (st && out) redraw(); });
    out = H.readout(root);
    const HP = 146, hs = 2, base = 230; // pyramid height 146 m, stick 2 m (stick drawn exaggerated)
    H.segmented(controls, [{ id: 'sun', label: 'Bóng nắng' }, { id: 'par', label: 'Đường song song' }], 'sun', (id) => { mode = id; sl.input.parentNode.style.display = id === 'sun' ? '' : 'none'; sl2.input.parentNode.style.display = id === 'par' ? '' : 'none'; redraw(); });
    const sl = H.slider(controls, 'Góc mặt trời', 15, 75, 1, ang, (v) => { ang = v; redraw(); }, (v) => v + '°');
    let k = 0.4;
    const sl2 = H.slider(controls, 'Vị trí đường cắt AM/AB', 0.1, 0.9, 0.05, k, (v) => { k = v; redraw(); }, (v) => fmt(v));
    sl2.input.parentNode.style.display = 'none';

    function redraw() {
      const pal = H.palette(), ctx = st.ctx, W = st.w, Hh = st.h;
      ctx.clearRect(0, 0, W, Hh);
      if (mode === 'sun') {
        const gy = Hh * 0.82, sc = Hh * 0.5 / HP;
        const r = ang * Math.PI / 180, t = Math.tan(r);
        const S = HP / t, s = hs / t; // pyramid shadow, stick shadow
        const px = W * 0.1 + 0.0, half = 0; void half; void base;
        const sunScale = Math.min(sc, (W * 0.55) / (HP / Math.tan(15 * Math.PI / 180)));
        const sx = Math.min(sunScale, sc);
        const p0 = W * 0.12;
        H.line(ctx, 0, gy, W, gy, pal.axis, 2);
        // pyramid at p0 (triangle) with vertical axis
        const pH = HP * sx, pS = S * sx;
        H.poly(ctx, [[p0 - pH * 0.6, gy], [p0 + pH * 0.6, gy], [p0, gy - pH]], pal.fillA, pal.primary, 2);
        H.line(ctx, p0, gy, p0, gy - pH, pal.primary, 2, [5, 4]);
        // sun ray at top
        H.line(ctx, p0, gy - pH, p0 + pS, gy, pal.tertiary, 2);
        H.line(ctx, p0, gy, p0 + pS, gy, pal.danger, 4);
        // stick: placed right after the shadow tip region, scaled larger for visibility
        const stickPx = Math.max(24, hs * sx * 18);
        const kx = Math.max(p0 + pS + 28, W * 0.62);
        const ss = stickPx / t;
        H.line(ctx, kx, gy, kx, gy - stickPx, pal.secondary, 4);
        H.line(ctx, kx, gy - stickPx, kx + ss, gy, pal.tertiary, 2);
        H.line(ctx, kx, gy, kx + ss, gy, pal.danger, 4);
        // sun
        H.dot(ctx, W - 30, 28, 12, pal.tertiary);
        H.text(ctx, 'H', p0 - 10, gy - pH / 2, pal.primary, 14, 'right');
        H.text(ctx, 'S', p0 + pS / 2, gy + 14, pal.danger, 14, 'center');
        H.text(ctx, 'h', kx - 8, gy - stickPx / 2, pal.secondary, 14, 'right');
        H.text(ctx, 's', kx + ss / 2, gy + 14, pal.danger, 14, 'center');
        H.text(ctx, 'Kim tự tháp', p0, gy + 32, pal.muted, 12, 'center');
        H.text(ctx, 'Cây gậy (phóng to)', kx, gy + 32, pal.muted, 12, 'center');
        out.set(`Góc nắng <b>${ang}°</b>: bóng tháp S = <b>${fmt(S, 1)} m</b>, bóng gậy (h = ${hs} m) s = <b>${fmt(s)} m</b>.<br>` +
          `H/h = <b>${fmt(HP / hs, 1)}</b> = S/s = <b>${fmt(S / s, 1)}</b> — hai tam giác đồng dạng, tỉ số không đổi theo góc nắng.`);
      } else {
        const A = [W * 0.5, Hh * 0.1], B = [W * 0.15, Hh * 0.88], C = [W * 0.88, Hh * 0.88];
        const M = [A[0] + (B[0] - A[0]) * k, A[1] + (B[1] - A[1]) * k];
        const N = [A[0] + (C[0] - A[0]) * k, A[1] + (C[1] - A[1]) * k];
        H.poly(ctx, [A, B, C], pal.fillA, pal.primary, 2);
        H.poly(ctx, [A, M, N], pal.fillB, pal.secondary, 2);
        H.line(ctx, M[0], M[1], N[0], N[1], pal.tertiary, 3);
        [['A', A, 0, -14], ['B', B, -12, 12], ['C', C, 12, 12], ['M', M, -14, 0], ['N', N, 14, 0]].forEach((q) => {
          H.dot(ctx, q[1][0], q[1][1], 4, pal.ink); H.text(ctx, q[0], q[1][0] + q[2], q[1][1] + q[3], pal.ink, 14, 'center');
        });
        out.set(`MN ∥ BC ⇒ AM/AB = AN/AC = MN/BC = <b>${fmt(k)}</b>. Kéo thanh trượt: đường cắt di chuyển nhưng các tỉ số luôn bằng nhau.`);
      }
    }
    redraw();
    return { redraw };
  });

  // ---------- 3. Archimedes polygons ----------
  MV.register('archimedes-polygons', ({ root, stage, controls, helpers: H }) => {
    let n = 6;
    let st = null, out = null;
    st = H.setupCanvas(stage, 0.78, () => { if (st && out) redraw(); });
    out = H.readout(root);
    H.segmented(controls, [6, 12, 24, 48, 96].map((v) => ({ id: String(v), label: 'n = ' + v })), '6', (id) => { n = +id; redraw(); });

    function redraw() {
      const pal = H.palette(), ctx = st.ctx, W = st.w, Hh = st.h;
      ctx.clearRect(0, 0, W, Hh);
      const cx = W / 2, cy = Hh / 2, R = Math.min(W, Hh) * 0.4;
      const ring = (rad, rot) => Array.from({ length: n }, (_, i) => { const a = rot + (2 * Math.PI * i) / n; return [cx + rad * Math.cos(a), cy + rad * Math.sin(a)]; });
      const rot = -Math.PI / 2;
      H.poly(ctx, ring(R / Math.cos(Math.PI / n), rot + Math.PI / n), pal.fillB, pal.secondary, 1.5);
      H.poly(ctx, ring(R, rot), pal.fillA, pal.primary, 1.5);
      ctx.save(); ctx.strokeStyle = pal.ink; ctx.lineWidth = 2; ctx.beginPath(); ctx.arc(cx, cy, R, 0, Math.PI * 2); ctx.stroke(); ctx.restore();
      H.dot(ctx, cx, cy, 2.5, pal.ink);
      H.line(ctx, cx, cy, cx + R, cy, pal.ink, 1.5, [4, 3]);
      H.text(ctx, 'r = 1', cx + R / 2, cy - 10, pal.ink, 12, 'center');
      // perimeter / diameter, circle radius 1: inscribed perimeter = 2n sin(pi/n), circumscribed = 2n tan(pi/n)
      const lo = n * Math.sin(Math.PI / n), hi = n * Math.tan(Math.PI / n);
      out.set(`Đa giác nội tiếp (xanh dương): chu vi/đường kính = <b>${lo.toFixed(5).replace('.', ',')}</b><br>` +
        `Đa giác ngoại tiếp (xanh lá): <b>${hi.toFixed(5).replace('.', ',')}</b><br>` +
        `⇒ <b>${lo.toFixed(4).replace('.', ',')} &lt; π &lt; ${hi.toFixed(4).replace('.', ',')}</b>` +
        (n === 96 ? ' &nbsp;(Archimedes: 3<sup>10</sup>⁄<sub>71</sub> &lt; π &lt; 3<sup>1</sup>⁄<sub>7</sub>)' : ''));
    }
    redraw();
    return { redraw };
  });

  // ---------- 4. Sieve of Eratosthenes ----------
  MV.register('eratosthenes-sieve', ({ root, stage, controls, helpers: H, reduceMotion }) => {
    let N = 30, state, timer = 0;
    let st = null, out = null;
    st = H.setupCanvas(stage, 0.7, () => { if (st && out) redraw(); });
    out = H.readout(root);
    const loop = H.createLoop(root, (dt) => {
      acc += dt;
      if (acc > 0.5) { acc = 0; if (!stepSieve()) { loop.pause(); pb.textContent = '▶ Chạy'; } }
    });
    let acc = 0;
    function reset() {
      state = { mark: new Array(N + 1).fill(0), p: 0, done: false, cur: 0 }; // mark: 0 unknown, 1 composite, 2 prime
      state.mark[0] = state.mark[1] = 1;
      loop.pause(); if (typeof pb !== 'undefined') pb.textContent = '▶ Chạy';
      redraw();
    }
    function stepSieve() {
      if (state.done) return false;
      let p = state.cur + 1;
      while (p <= N && state.mark[p] !== 0) p++;
      if (p * p > N) {
        for (let i = 2; i <= N; i++) if (state.mark[i] === 0) state.mark[i] = 2;
        state.done = true; state.cur = p; redraw(); return false;
      }
      state.mark[p] = 2; state.cur = p;
      for (let m = p * p; m <= N; m += p) if (state.mark[m] === 0) state.mark[m] = 1;
      redraw();
      return true;
    }
    H.segmented(controls, [{ id: '30', label: 'N = 30' }, { id: '100', label: 'N = 100' }], '30', (id) => { N = +id; reset(); });
    H.button(controls, 'Bước tiếp', () => { loop.pause(); pb.textContent = '▶ Chạy'; stepSieve(); });
    const pb = H.button(controls, '▶ Chạy', () => {
      if (reduceMotion) { while (stepSieve()); return; }
      pb.textContent = loop.toggle() ? '⏸ Dừng' : '▶ Chạy';
    }, 'mv-btn-primary');
    H.button(controls, 'Đặt lại', reset);

    function redraw() {
      if (!state) return;
      const pal = H.palette(), ctx = st.ctx, W = st.w, Hh = st.h;
      ctx.clearRect(0, 0, W, Hh);
      const cols = N === 30 ? 6 : 10, rows = Math.ceil(N / cols);
      const cw = (W - 16) / cols, ch = Math.min(cw, (Hh - 16) / rows);
      const x0 = 8, y0 = (Hh - ch * rows) / 2;
      for (let i = 1; i <= N; i++) {
        const c = (i - 1) % cols, r = Math.floor((i - 1) / cols);
        const x = x0 + c * cw, y = y0 + r * ch, m = state.mark[i];
        const isCur = i === state.cur && !state.done;
        if (m === 2) H.poly(ctx, [[x + 2, y + 2], [x + cw - 2, y + 2], [x + cw - 2, y + ch - 2], [x + 2, y + ch - 2]], isCur ? pal.fillA : pal.fillB, isCur ? pal.tertiary : pal.secondary, isCur ? 3 : 1.5);
        const col = m === 2 ? pal.ink : m === 1 ? pal.grid : pal.muted;
        H.text(ctx, String(i), x + cw / 2, y + ch / 2, col, Math.min(15, ch * 0.45), 'center');
        if (m === 1 && i > 1) H.line(ctx, x + cw * 0.25, y + ch * 0.5, x + cw * 0.75, y + ch * 0.5, pal.danger, 1.2);
      }
      const root2 = Math.sqrt(N);
      const primes = state.mark.reduce((s, v) => s + (v === 2 ? 1 : 0), 0);
      out.set(state.done
        ? `Xong! Vì <b>${state.cur}² &gt; ${N}</b>, mọi số chưa bị gạch đều là nguyên tố: <b>${primes}</b> số nguyên tố ≤ ${N}.`
        : (state.cur ? `Đang xét số nguyên tố <b>${state.cur}</b>: gạch các bội số từ ${state.cur}² = ${state.cur * state.cur}.<br>` : '') +
          `Chỉ cần sàng đến √${N} ≈ <b>${fmt(root2)}</b>.`);
    }
    reset();
    return { redraw };
  });

  // ---------- 5. Completing the square ----------
  MV.register('completing-the-square', ({ root, stage, controls, helpers: H }) => {
    let B = 10, C = -39;
    let st = null, out = null;
    st = H.setupCanvas(stage, 1.05, () => { if (st && out) redraw(); });
    out = H.readout(root);
    H.slider(controls, 'Hệ số b (x² + bx + c)', -14, 14, 1, B, (v) => { B = v; redraw(); });
    H.slider(controls, 'Hệ số c', -60, 60, 1, C, (v) => { C = v; redraw(); });
    H.button(controls, 'x² + 10x = 39', () => { B = 10; C = -39; syncs.forEach((s, i) => s.set(i ? C : B)); redraw(); });
    const syncs = [];
    controls.querySelectorAll('input[type=range]').forEach((inp) => syncs.push({ set(v) { inp.value = v; inp.dispatchEvent(new Event('input')); } }));

    function redraw() {
      const pal = H.palette(), ctx = st.ctx, W = st.w, Hh = st.h;
      ctx.clearRect(0, 0, W, Hh);
      // top half: geometry for x^2 + Bx with x fixed visually (x = 4 units demo); bottom: parabola
      const topH = Hh * 0.46;
      const x = 4, hb = Math.abs(B) / 2;
      const total = x + hb;
      const u = Math.min((W - 40) / (total + 1), (topH - 24) / (total + 0.5));
      const ox = (W - total * u) / 2, oy = 12;
      const px = (a) => ox + a * u, py = (a) => oy + a * u;
      const sq = (x0, y0, x1, y1, fill, stroke) => H.poly(ctx, [[px(x0), py(y0)], [px(x1), py(y0)], [px(x1), py(y1)], [px(x0), py(y1)]], fill, stroke, 1.5);
      sq(0, 0, x, x, pal.fillA, pal.primary);
      sq(x, 0, total, x, pal.fillB, pal.secondary);
      sq(0, x, x, total, pal.fillB, pal.secondary);
      ctx.save(); ctx.setLineDash([5, 4]); sq(x, x, total, total, 'transparent', pal.danger); ctx.restore();
      H.text(ctx, 'x²', px(x / 2), py(x / 2), pal.primary, 14, 'center');
      H.text(ctx, 'b/2·x', px(x + hb / 2), py(x / 2), pal.ink, 12, 'center');
      H.text(ctx, 'b/2·x', px(x / 2), py(x + hb / 2), pal.ink, 12, 'center');
      H.text(ctx, '(b/2)²', px(x + hb / 2), py(x + hb / 2), pal.danger, 12, 'center');
      // parabola y = x^2 + Bx + C
      const f = (t) => t * t + B * t + C;
      const vx = -B / 2, vy = f(vx);
      const D = B * B - 4 * C;
      const span = Math.max(8, Math.abs(vx) + 6);
      const v = { x0: vx - span, x1: vx + span, y0: Math.min(-8, vy - 4), y1: Math.max(30, 30) };
      const top = topH + 6;
      const view = H.makeView({ w: W, h: Hh - top }, v, 18);
      ctx.save(); ctx.translate(0, top);
      H.axes(ctx, { w: W, h: Hh - top }, view, v, pal, 0);
      ctx.restore();
      ctx.save(); ctx.translate(0, top);
      ctx.beginPath(); ctx.rect(0, 0, W, Hh - top); ctx.clip();
      H.curve(ctx, view, f, v.x0, v.x1, pal.primary, 2.5, 160);
      H.dot(ctx, view.X(vx), view.Y(vy), 4, pal.tertiary);
      if (D >= 0) {
        const r1 = vx - Math.sqrt(D) / 2, r2 = vx + Math.sqrt(D) / 2;
        H.dot(ctx, view.X(r1), view.Y(0), 5, pal.danger); H.dot(ctx, view.X(r2), view.Y(0), 5, pal.danger);
      }
      ctx.restore();
      const rt = D > 0 ? `x₁ = <b>${fmt(vx + Math.sqrt(D) / 2)}</b>, x₂ = <b>${fmt(vx - Math.sqrt(D) / 2)}</b>` : D === 0 ? `nghiệm kép x = <b>${fmt(vx)}</b>` : 'vô nghiệm thực';
      out.set(`x² ${B < 0 ? '−' : '+'} ${Math.abs(B)}x ${C < 0 ? '−' : '+'} ${Math.abs(C)} = 0 &nbsp;⇒ &nbsp;(x ${vx < 0 ? '+' : '−'} ${Math.abs(vx)})² = ${fmt(B * B / 4 - C, B % 2 ? 2 : 0)}<br>` +
        `Δ = b² − 4c = <b>${D}</b> ⇒ ${rt}.`);
    }
    redraw();
    return { redraw };
  });
})();
