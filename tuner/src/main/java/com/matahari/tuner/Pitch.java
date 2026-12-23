package com.matahari.tuner;

/** Kesan pitch guna algoritma YIN. */
public final class Pitch {
    /** Pulangkan frekuensi dalam Hz, atau -1 kalau tiada nada jelas. */
    public static double detect(short[] s, int rate) {
        int minLag = rate / 500;
        int maxLag = rate / 60;
        int window = s.length - maxLag;

        double energy = 0;
        for (int i = 0; i < window; i++) energy += (double) s[i] * s[i];
        if (Math.sqrt(energy / window) < 200) return -1; // terlalu senyap

        double[] d = new double[maxLag + 1];
        d[0] = 1;
        double sum = 0;
        for (int lag = 1; lag <= maxLag; lag++) {
            double diff = 0;
            for (int i = 0; i < window; i++) {
                double x = s[i] - s[i + lag];
                diff += x * x;
            }
            sum += diff;
            d[lag] = sum == 0 ? 1 : diff * lag / sum;
        }

        for (int lag = minLag; lag < maxLag; lag++) {
            if (d[lag] < 0.15) {
                while (lag + 1 < maxLag && d[lag + 1] < d[lag]) lag++;
                double a = d[lag - 1], b = d[lag], c = d[lag + 1];
                double div = a - 2 * b + c;
                double shift = div == 0 ? 0 : 0.5 * (a - c) / div;
                return rate / (lag + shift);
            }
        }
        return -1;
    }
}
