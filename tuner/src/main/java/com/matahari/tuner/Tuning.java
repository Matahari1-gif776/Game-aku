package com.matahari.tuner;

/** Senarai tuning gitar 6 tali, dari tali paling tebal ke paling halus. */
public final class Tuning {
    public final String label;
    public final String[] names;
    public final double[] hz = new double[6];

    private Tuning(String label, String notes, int... midi) {
        this.label = label;
        this.names = notes.split(" ");
        for (int i = 0; i < 6; i++) hz[i] = 440 * Math.pow(2, (midi[i] - 69) / 12.0);
    }

    public static final Tuning[] ALL = {
        new Tuning("Standard E", "E2 A2 D3 G3 B3 E4", 40, 45, 50, 55, 59, 64),
        new Tuning("Eb Standard", "Eb2 Ab2 Db3 Gb3 Bb3 Eb4", 39, 44, 49, 54, 58, 63),
        new Tuning("D Standard", "D2 G2 C3 F3 A3 D4", 38, 43, 48, 53, 57, 62),
        new Tuning("Drop D", "D2 A2 D3 G3 B3 E4", 38, 45, 50, 55, 59, 64),
        new Tuning("Drop C#", "C#2 G#2 C#3 F#3 A#3 D#4", 37, 44, 49, 54, 58, 63),
        new Tuning("Drop C", "C2 G2 C3 F3 A3 D4", 36, 43, 48, 53, 57, 62),
        new Tuning("Drop B", "B1 F#2 B2 E3 G#3 C#4", 35, 42, 47, 52, 56, 61),
    };
}
