// Kesan pitch guna algoritma YIN, dengan tapisan bunyi. Pulangkan Hz, atau -1 kalau tiada nada jelas.
const SETTLE = 512; // sampel awal dibuang sementara penapis stabil

// Penapis Butterworth tertib kedua (low-pass atau high-pass)
function filterSignal(s, rate, cutoff, highPass) {
  const w = 2 * Math.PI * cutoff / rate;
  const alpha = Math.sin(w) / Math.SQRT2, cos = Math.cos(w), a0 = 1 + alpha;
  const b0 = highPass ? (1 + cos) / 2 : (1 - cos) / 2;
  const b1 = highPass ? -(1 + cos) : 1 - cos;
  let x1 = 0, x2 = 0, y1 = 0, y2 = 0;
  for (let i = 0; i < s.length; i++) {
    const x = s[i];
    const y = (b0 * x + b1 * x1 + b0 * x2 + 2 * cos * y1 - (1 - alpha) * y2) / a0;
    x2 = x1; x1 = x; y2 = y1; y1 = y;
    s[i] = y;
  }
}

function detectPitch(input, rate) {
  const s = Float64Array.from(input);
  filterSignal(s, rate, 1200, false);
  filterSignal(s, rate, 35, true);

  const minLag = Math.floor(rate / 500), maxLag = Math.floor(rate / 45);
  const end = s.length - maxLag, win = end - SETTLE;
  let energy = 0;
  for (let i = SETTLE; i < end; i++) energy += s[i] * s[i];
  if (Math.sqrt(energy / win) < 0.005) return -1;

  const raw = new Float64Array(maxLag + 1), d = new Float64Array(maxLag + 1);
  d[0] = 1;
  let sum = 0;
  for (let lag = 1; lag <= maxLag; lag++) {
    let diff = 0;
    for (let i = SETTLE; i < end; i++) { const x = s[i] - s[i + lag]; diff += x * x; }
    raw[lag] = diff;
    sum += diff;
    d[lag] = sum === 0 ? 1 : diff * lag / sum;
  }
  for (let lag = minLag; lag < maxLag; lag++) {
    if (d[lag] < 0.15) {
      while (lag + 1 < maxLag && d[lag + 1] < d[lag]) lag++;
      // perhalusi guna perbezaan asal supaya bacaan tak senget
      while (lag + 1 < maxLag && raw[lag + 1] < raw[lag]) lag++;
      while (lag > 1 && raw[lag - 1] < raw[lag]) lag--;
      const a = raw[lag - 1], b = raw[lag], c = raw[lag + 1], div = a - 2 * b + c;
      return rate / (lag + (div === 0 ? 0 : 0.5 * (a - c) / div));
    }
  }
  return -1;
}
if (typeof module !== "undefined") module.exports = detectPitch;
