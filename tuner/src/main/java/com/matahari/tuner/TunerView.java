package com.matahari.tuner;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class TunerView extends View {
    private static final String[] NAMES = {"E2", "A2", "D3", "G3", "B3", "E4"};
    private static final double[] HZ = {82.41, 110.00, 146.83, 196.00, 246.94, 329.63};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String message = "Petik satu tali";
    private int string = -1;
    private double hz, cents;

    public TunerView(Context context) {
        super(context);
        paint.setTextAlign(Paint.Align.CENTER);
    }

    public void setMessage(String text) {
        message = text;
        invalidate();
    }

    public void setPitch(double value) {
        int nearest = 0;
        double best = Double.MAX_VALUE;
        for (int i = 0; i < HZ.length; i++) {
            double c = 1200 * Math.log(value / HZ[i]) / Math.log(2);
            if (Math.abs(c) < Math.abs(best)) {
                best = c;
                nearest = i;
            }
        }
        // lembutkan gerakan jarum untuk tali yang sama
        cents = nearest == string ? cents * 0.5 + best * 0.5 : best;
        string = nearest;
        hz = value;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        canvas.drawColor(Color.rgb(16, 20, 24));
        boolean inTune = string >= 0 && Math.abs(cents) <= 5;
        int color = inTune ? Color.rgb(90, 210, 120) : Color.rgb(240, 170, 60);

        // senarai tali
        paint.setTextSize(w * 0.06f);
        for (int i = 0; i < NAMES.length; i++) {
            paint.setColor(i == string ? color : Color.GRAY);
            canvas.drawText(NAMES[i], w * (i + 0.5f) / NAMES.length, h * 0.12f, paint);
        }

        paint.setColor(string >= 0 ? color : Color.WHITE);
        paint.setTextSize(w * 0.35f);
        canvas.drawText(string >= 0 ? NAMES[string] : "--", w / 2, h * 0.36f, paint);

        // meter -50 hingga +50 cent
        float y = h * 0.55f, left = w * 0.08f, right = w * 0.92f;
        paint.setColor(Color.GRAY);
        paint.setStrokeWidth(6);
        canvas.drawLine(left, y, right, y, paint);
        canvas.drawLine(w / 2, y - 40, w / 2, y + 40, paint);
        if (string >= 0) {
            float x = w / 2 + (float) (Math.max(-50, Math.min(50, cents)) / 50) * (right - left) / 2;
            paint.setColor(color);
            paint.setStrokeWidth(14);
            canvas.drawLine(x, y - 90, x, y + 90, paint);
        }

        paint.setColor(Color.WHITE);
        paint.setTextSize(w * 0.065f);
        String advice = message;
        if (string >= 0) {
            advice = inTune ? "Ngam!" : cents < 0 ? "Rendah: ketatkan tali" : "Tinggi: longgarkan tali";
            canvas.drawText(String.format("%.1f Hz   (%+.0f cent)", hz, cents), w / 2, h * 0.75f, paint);
        }
        canvas.drawText(advice, w / 2, h * 0.68f, paint);

        // versi dan kredit
        paint.setColor(Color.rgb(233, 214, 170));
        paint.setTextSize(w * 0.045f);
        canvas.drawText("Bujangga Tuner v" + BuildConfig.VERSION_NAME, w / 2, h * 0.89f, paint);
        paint.setColor(Color.GRAY);
        paint.setTextSize(w * 0.035f);
        canvas.drawText("by Ams Jelapang", w / 2, h * 0.93f, paint);
    }
}
