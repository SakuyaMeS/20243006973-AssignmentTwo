package com.example.whackamole;

import android.app.Activity;
import android.os.Bundle;

public class GameActivity extends Activity {
    private static final int[] HOLES = {
            R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
            R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
            R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
    }
}
