package com.matahari.tuner;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

public class TunerView extends View {
    private final SharedPreferences prefs;
    private final RectF chip = new RectF();
    private final double[] recent = new double[3];
    private int count;
    private int selected;
    private Tuning tuning;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String message = "Petik satu tali";
    private int string = -1;
    private double hz, cents;

    public TunerView(Context context) {
        super(context);
        paint.setTextAlign(Paint.Align.CENTER);
        prefs = context.getSharedPreferences("tuner", Context.MODE_PRIVATE);
        select(prefs.getInt("tuning", 0));
    }

    private void select(int index) {
        selected = index >= 0 && index < Tuning.ALL.length ? index : 0;
        tuning = Tuning.ALL[selected];
        string = -1;
        count = 0;
        prefs.edit().putInt("tuning", selected).apply();
        invalidate();
    }

    private void showPicker() {
        String[] items = new String[Tuning.ALL.length];
        for (int i = 0; i < items.length; i++) {
            items[i] = Tuning.ALL[i].label + "  (" + String.join(" ", Tuning.ALL[i].names).replaceAll("[0-9]", "") + ")";
        }
        new AlertDialog.Builder(getContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Pilih tuning")
                .setSingleChoiceItems(items, selected, (dialog, which) -> {
                    select(which);
                    dialog.dismiss();
                })
                .show();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!chip.contains(event.getX(), event.getY())) return super.onTouchEvent(event);
        if (event.getAction() == MotionEvent.ACTION_UP) showPicker();
        return true;
    }

    public void setMessage(String text) {
        message = text;
        invalidate();
    }

    public void setPitch(double reading) {
        // median 3 bacaan terakhir untuk buang lompatan sekali-sekala
        recent[count++ % 3] = reading;
        double value = reading;
        if (count >= 3) {
            double a = recent[0], b = recent[1], c = recent[2];
            value = Math.max(Math.min(a, b), Math.min(Math.max(a, b), c));
        }
        int nearest = 0;
        double best = Double.MAX_VALUE;
        for (int i = 0; i < 6; i++) {
            double c = 1200 * Math.log(value / tuning.hz[i]) / Math.log(2);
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

    private static final int CREAM = Color.rgb(233, 214, 170);
    private static final int DIM = Color.rgb(120, 108, 86);
    private static final int WOOD = Color.rgb(46, 33, 24);
    private static final int RUST = Color.rgb(165, 72, 42);
    private static final int GREEN = Color.rgb(140, 220, 90);

    private final RectF rect = new RectF();
    private final Typeface serif = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC);

    private static int zone(double c) {
        double a = Math.abs(c);
        if (a <= 10) return GREEN;
        if (a <= 25) return Color.rgb(230, 215, 80);
        if (a <= 38) return Color.rgb(240, 165, 50);
        return Color.rgb(225, 100, 40);
    }

    private void text(Canvas canvas, String s, float x, float y, float size, int color, Typeface face) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTypeface(face);
        canvas.drawText(s, x, y, paint);
    }

    private void line(Canvas canvas, float x1, float y1, float x2, float y2, float width, int color) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        canvas.drawLine(x1, y1, x2, y2, paint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float u = Math.min(w, h / 1.9f);
        float mid = w / 2;
        canvas.drawColor(Color.rgb(17, 15, 13));

        // bingkai krim
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(u * 0.008f);
        paint.setColor(CREAM);
        rect.set(u * 0.025f, u * 0.025f, w - u * 0.025f, h - u * 0.025f);
        canvas.drawRoundRect(rect, u * 0.08f, u * 0.08f, paint);

        text(canvas, "Bujangga", mid, h * 0.075f, u * 0.11f, CREAM, serif);
        text(canvas, "\u2014  T U N E R  \u2014", mid, h * 0.075f + u * 0.065f, u * 0.038f, CREAM, Typeface.DEFAULT);

        // meter lengkung: -50 hingga +50 cent
        boolean found = string >= 0;
        boolean inTune = found && Math.abs(cents) <= 5;
        float cy = h * 0.37f, r = u * 0.40f;
        for (int c = -50; c <= 50; c += 5) {
            double a = Math.toRadians(c * 1.4);
            float sin = (float) Math.sin(a), cos = (float) Math.cos(a);
            float inner = c % 25 == 0 ? r * 0.86f : r * 0.91f;
            line(canvas, mid + sin * inner, cy - cos * inner, mid + sin * r, cy - cos * r, u * 0.016f, zone(c));
        }
        line(canvas, mid, cy - r * 1.06f, mid, cy - r * 1.14f, u * 0.025f, GREEN);
        if (found) {
            double a = Math.toRadians(Math.max(-50, Math.min(50, cents)) * 1.4);
            float sin = (float) Math.sin(a), cos = (float) Math.cos(a);
            line(canvas, mid + sin * r * 0.66f, cy - cos * r * 0.66f,
                    mid + sin * r * 1.04f, cy - cos * r * 1.04f, u * 0.022f, inTune ? GREEN : CREAM);
        }

        text(canvas, found ? tuning.names[string] : "--", mid, h * 0.39f, u * 0.22f, inTune ? GREEN : CREAM, serif);
        if (found) {
            text(canvas, String.format("%.1f Hz   (%+.0f cent)", hz, cents), mid, h * 0.44f, u * 0.045f, DIM, Typeface.DEFAULT);
        }
        String advice = !found ? message : inTune ? "Ngam!" : cents < 0 ? "Rendah: ketatkan tali" : "Tinggi: longgarkan tali";
        text(canvas, advice, mid, h * 0.487f, u * 0.055f, inTune ? GREEN : CREAM, Typeface.DEFAULT_BOLD);

        // kepala gitar
        rect.set(mid - u * 0.18f, h * 0.52f, mid + u * 0.18f, h * 0.80f);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(WOOD);
        canvas.drawRoundRect(rect, u * 0.07f, u * 0.07f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(u * 0.008f);
        paint.setColor(CREAM);
        canvas.drawRoundRect(rect, u * 0.07f, u * 0.07f, paint);

        // tali 0-2 di kiri (E2 paling bawah), 3-5 di kanan
        for (int i = 0; i < 6; i++) {
            boolean leftSide = i < 3;
            int row = leftSide ? 2 - i : i - 3;
            float y = h * (0.565f + 0.0925f * row);
            float side = leftSide ? -1 : 1;
            float peg = mid + side * u * 0.31f;
            float post = mid + side * u * (0.14f - 0.04f * row);
            int color = i == string ? (inTune ? GREEN : Color.rgb(240, 165, 50)) : CREAM;
            float nut = mid + side * u * (0.11f - 0.04f * row);
            line(canvas, post, y, nut, h * 0.80f, u * 0.005f, color);
            line(canvas, post, y, peg, y, u * 0.015f, DIM);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(post, y, u * 0.022f, paint);
            canvas.drawCircle(peg, y, u * 0.063f, paint);
            text(canvas, tuning.names[i], peg, y + u * 0.018f, u * 0.05f, WOOD, Typeface.DEFAULT_BOLD);
        }

        // butang pilih tuning
        chip.set(mid - u * 0.3f, h * 0.84f - u * 0.048f, mid + u * 0.3f, h * 0.84f + u * 0.048f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(u * 0.008f);
        paint.setColor(RUST);
        canvas.drawRoundRect(chip, u * 0.048f, u * 0.048f, paint);
        text(canvas, tuning.label + "  \u25BE", mid, h * 0.84f + u * 0.018f, u * 0.05f, CREAM, Typeface.DEFAULT_BOLD);

        // versi dan kredit
        text(canvas, "Bujangga Tuner v" + BuildConfig.VERSION_NAME, mid, h * 0.905f, u * 0.045f, CREAM, Typeface.DEFAULT);
        text(canvas, "by Ams Jelapang", mid, h * 0.94f, u * 0.035f, DIM, Typeface.DEFAULT);
    }
}
