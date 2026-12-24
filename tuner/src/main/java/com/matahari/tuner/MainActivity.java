package com.matahari.tuner;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.view.WindowManager;

public class MainActivity extends Activity {
    private static final int RATE = 44100;
    private static final int SIZE = 8192;
    private static final int HOP = 2048; // baca semula setiap ~46 ms

    private TunerView view;
    private volatile boolean running;
    private Thread thread;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        view = new TunerView(this);
        setContentView(view);
        if (!allowed()) requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
    }

    private boolean allowed() {
        return checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        if (allowed()) start();
        else view.setMessage("Benarkan mikrofon dalam Settings");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (allowed()) start();
    }

    @Override
    protected void onPause() {
        stop();
        super.onPause();
    }

    private void start() {
        if (running) return;
        running = true;
        view.setMessage("Petik satu tali");
        thread = new Thread(this::listen);
        thread.start();
    }

    private void stop() {
        running = false;
        if (thread == null) return;
        try {
            thread.join(500);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        thread = null;
    }

    private void listen() {
        int min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        AudioRecord recorder = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, SIZE * 4));
        if (recorder.getState() != AudioRecord.STATE_INITIALIZED) {
            recorder.release();
            runOnUiThread(() -> view.setMessage("Mikrofon tak boleh dibuka"));
            return;
        }
        short[] buffer = new short[SIZE];
        short[] chunk = new short[HOP];
        int filled = 0;
        recorder.startRecording();
        while (running) {
            int n = recorder.read(chunk, 0, HOP);
            if (n <= 0) continue;
            System.arraycopy(buffer, n, buffer, 0, SIZE - n);
            System.arraycopy(chunk, 0, buffer, SIZE - n, n);
            filled = Math.min(SIZE, filled + n);
            if (filled < SIZE) continue;
            double hz = Pitch.detect(buffer, RATE);
            if (hz > 0) runOnUiThread(() -> view.setPitch(hz));
        }
        recorder.stop();
        recorder.release();
    }
}
