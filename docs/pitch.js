// Kesan pitch guna algoritma YIN. Pulangkan Hz, atau -1 kalau tiada nada jelas.
function detectPitch(s, rate) {
  const minLag = Math.floor(rate / 500), maxLag = Math.floor(rate / 60);
  const win = s.length - maxLag;
  let energy = 0;
  for (let i = 0; i < win; i++) energy += s[i] * s[i];
  if (Math.sqrt(energy / win) < 0.005) return -1;

  const d = new Float64Array(maxLag + 1);
  d[0] = 1;
  let sum = 0;
  for (let lag = 1; lag <= maxLag; lag++) {
    let diff = 0;
    for (let i = 0; i < win; i++) { const x = s[i] - s[i + lag]; diff += x * x; }
    sum += diff;
    d[lag] = sum === 0 ? 1 : diff * lag / sum;
  }
  for (let lag = minLag; lag < maxLag; lag++) {
    if (d[lag] < 0.15) {
      while (lag + 1 < maxLag && d[lag + 1] < d[lag]) lag++;
      const a = d[lag - 1], b = d[lag], c = d[lag + 1], div = a - 2 * b + c;
      return rate / (lag + (div === 0 ? 0 : 0.5 * (a - c) / div));
    }
  }
  return -1;
}
if (typeof module !== "undefined") module.exports = detectPitch;
