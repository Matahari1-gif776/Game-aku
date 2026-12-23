package com.matahari.gameaku;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class SnakeView extends View {
    private static final int COLS = 15;
    private static final int ROWS = 22;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final LinkedList<Point> snake = new LinkedList<>();
    private final Random random = new Random();
    private final SharedPreferences prefs;

    private Point food;
    private int dx, dy, nextDx, nextDy;
    private int score, best;
    private boolean started, over;
    private float downX, downY;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            step();
            invalidate();
            // makin tinggi skor, makin laju
            postDelayed(this, Math.max(80, 180 - score * 4));
        }
    };

    public SnakeView(Context context) {
        super(context);
        prefs = context.getSharedPreferences("snake", Context.MODE_PRIVATE);
        best = prefs.getInt("best", 0);
        reset();
    }

    public void resume() {
        removeCallbacks(tick);
        postDelayed(tick, 180);
    }

    public void pause() {
        removeCallbacks(tick);
    }

    private void reset() {
        snake.clear();
        snake.add(new Point(7, 11));
        snake.add(new Point(6, 11));
        snake.add(new Point(5, 11));
        dx = nextDx = 1;
        dy = nextDy = 0;
        score = 0;
        over = false;
        started = false;
        placeFood();
    }

    private void placeFood() {
        List<Point> free = new ArrayList<>();
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                Point p = new Point(x, y);
                if (!snake.contains(p)) free.add(p);
            }
        }
        food = free.isEmpty() ? null : free.get(random.nextInt(free.size()));
    }

    private void step() {
        if (!started || over) return;
        dx = nextDx;
        dy = nextDy;
        Point head = new Point(snake.getFirst().x + dx, snake.getFirst().y + dy);
        boolean eat = head.equals(food);
        if (!eat) snake.removeLast();
        if (head.x < 0 || head.y < 0 || head.x >= COLS || head.y >= ROWS || snake.contains(head)) {
            over = true;
            return;
        }
        snake.addFirst(head);
        if (eat) {
            score++;
            if (score > best) {
                best = score;
                prefs.edit().putInt("best", best).apply();
            }
            placeFood();
            if (food == null) over = true;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            float mx = event.getX() - downX;
            float my = event.getY() - downY;
            if (over) {
                reset();
            } else if (Math.max(Math.abs(mx), Math.abs(my)) > 30) {
                if (Math.abs(mx) > Math.abs(my)) {
                    turn(mx > 0 ? 1 : -1, 0);
                } else {
                    turn(0, my > 0 ? 1 : -1);
                }
                started = true;
            } else {
                started = true;
            }
            invalidate();
        }
        return true;
    }

    private void turn(int x, int y) {
        // ular tak boleh pusing balik terus
        if (x == -dx && y == -dy) return;
        nextDx = x;
        nextDy = y;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(Color.rgb(16, 20, 24));

        float top = getHeight() * 0.1f;
        float cell = Math.min(getWidth() / (float) COLS, (getHeight() - top) / ROWS);
        float left = (getWidth() - cell * COLS) / 2;

        paint.setColor(Color.rgb(30, 38, 46));
        canvas.drawRect(left, top, left + cell * COLS, top + cell * ROWS, paint);

        if (food != null) {
            paint.setColor(Color.rgb(240, 80, 80));
            canvas.drawCircle(left + (food.x + 0.5f) * cell, top + (food.y + 0.5f) * cell, cell * 0.4f, paint);
        }

        paint.setColor(Color.rgb(90, 210, 120));
        for (Point p : snake) {
            canvas.drawRect(left + p.x * cell + 2, top + p.y * cell + 2,
                    left + (p.x + 1) * cell - 2, top + (p.y + 1) * cell - 2, paint);
        }

        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(getWidth() * 0.055f);
        canvas.drawText("Skor: " + score + "    Terbaik: " + best, getWidth() / 2f, top * 0.65f, paint);

        if (over) {
            canvas.drawText("Game over! Tap untuk main lagi", getWidth() / 2f, getHeight() / 2f, paint);
        } else if (!started) {
            canvas.drawText("Swipe untuk mula", getWidth() / 2f, getHeight() * 0.65f, paint);
        }
    }
}
