package com.matahari.gameaku;

import android.app.Activity;
import android.os.Bundle;

public class MainActivity extends Activity {
    private SnakeView game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        game = new SnakeView(this);
        setContentView(game);
    }

    @Override
    protected void onResume() {
        super.onResume();
        game.resume();
    }

    @Override
    protected void onPause() {
        game.pause();
        super.onPause();
    }
}
