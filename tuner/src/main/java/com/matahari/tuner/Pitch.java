package com.matahari.tuner;

/** Kesan pitch guna algoritma YIN, dengan tapisan bunyi. */
public final class Pitch {
    private static final int SETTLE = 512; // sampel awal dibuang sementara penapis stabil

    /** Pulangkan frekuensi dalam Hz, atau -1 kalau tiada nada jelas. */
    public static double detect(short[] input, int rate) {
        double[] s = new double[input.length];
        for (int i = 0; i < s.length; i++) s[i] = input[i];
        filter(s, rate, 1200, false);
        filter(s, rate, 35, true);

        int minLag = rate / 500;
        int maxLag = rate / 45;
        int window = s.length - SETTLE - maxLag;

        double energy = 0;
        for (int i = SETTLE; i < SETTLE + window; i++) energy += s[i] * s[i];
        if (Math.sqrt(energy / window) < 160) return -1; // terlalu senyap

        double[] raw = new double[maxLag + 1];
        double[] d = new double[maxLag + 1];
        d[0] = 1;
        double sum = 0;
        for (int lag = 1; lag <= maxLag; lag++) {
            double diff = 0;
            for (int i = SETTLE; i < SETTLE + window; i++) {
                double x = s[i] - s[i + lag];
                diff += x * x;
            }
            raw[lag] = diff;
            sum += diff;
            d[lag] = sum == 0 ? 1 : diff * lag / sum;
        }

        for (int lag = minLag; lag < maxLag; lag++) {
            if (d[lag] < 0.15) {
                while (lag + 1 < maxLag && d[lag + 1] < d[lag]) lag++;
                // perhalusi guna perbezaan asal supaya bacaan tak senget
                while (lag + 1 < maxLag && raw[lag + 1] < raw[lag]) lag++;
                while (lag > 1 && raw[lag - 1] < raw[lag]) lag--;
                double a = raw[lag - 1], b = raw[lag], c = raw[lag + 1];
                double div = a - 2 * b + c;
                double shift = div == 0 ? 0 : 0.5 * (a - c) / div;
                return rate / (lag + shift);
            }
        }
        return -1;
    }

    /** Penapis Butterworth tertib kedua (low-pass atau high-pass). */
    private static void filter(double[] s, int rate, double cutoff, boolean highPass) {
        double w = 2 * Math.PI * cutoff / rate;
        double alpha = Math.sin(w) / Math.sqrt(2), cos = Math.cos(w), a0 = 1 + alpha;
        double b0 = highPass ? (1 + cos) / 2 : (1 - cos) / 2;
        double b1 = highPass ? -(1 + cos) : 1 - cos;
        double x1 = 0, x2 = 0, y1 = 0, y2 = 0;
        for (int i = 0; i < s.length; i++) {
            double x = s[i];
            double y = (b0 * x + b1 * x1 + b0 * x2 + 2 * cos * y1 - (1 - alpha) * y2) / a0;
            x2 = x1;
            x1 = x;
            y2 = y1;
            y1 = y;
            s[i] = y;
        }
    }
}
