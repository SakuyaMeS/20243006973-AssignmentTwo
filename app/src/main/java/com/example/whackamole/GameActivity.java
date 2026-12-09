package com.example.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import java.util.ArrayList;

public class GameActivity extends Activity {
    private static final int[] HOLES = {
            R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
            R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
            R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
    };
    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        ArrayList<ImageView> holeViews = new ArrayList<>(HOLES.length);
        for (int id : HOLES) {
            holeViews.add(findViewById(id));
        }
        gameLogic = new GameLogic(this, holeViews, findViewById(R.id.tv_score_text),
                findViewById(R.id.tv_timer_text));
        if (savedInstanceState != null) {
            gameLogic.restoreState(savedInstanceState);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        gameLogic.startGame();
    }

    @Override
    protected void onPause() {
        gameLogic.stopGame();
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        gameLogic.saveState(outState);
    }

    void showResult(int score) {
        if (isFinishing()) {
            return;
        }
        Intent result = new Intent(this, PlayerActivity.class);
        result.putExtra(PlayerActivity.EXTRA_SCORE, score);
        startActivity(result);
        finish();
    }
}
