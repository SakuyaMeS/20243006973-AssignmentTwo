package com.example.whackamole;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

public class PlayerActivity extends Activity {
    static final String EXTRA_SCORE = "com.example.whackamole.FINAL_SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_SCORE, 0);
        tv_playerscore.setText(getString(R.string.score, finalScore));
        leaderboardInstance = Leaderboard.getInstance();
        leaderboardInstance.load(this);
    }

    public void onclickSubmit(View view) {
        String name = et_playername.getText().toString().trim();
        if (name.isEmpty()) {
            et_playername.setError(getString(R.string.enter_name));
            et_playername.requestFocus();
            return;
        }
        int checked = rg_avatar.getCheckedRadioButtonId();
        if (checked == View.NO_ID) {
            Toast.makeText(this, R.string.choose_avatar, Toast.LENGTH_SHORT).show();
            return;
        }

        view.setEnabled(false);
        int avatarIndex = rg_avatar.indexOfChild(findViewById(checked));
        Drawable avatar = getDrawable(R.drawable.player_avatar);
        avatar.setLevel(avatarIndex);
        Player player = new Player(name, avatar, finalScore);
        leaderboardInstance.updateLeaderboard(player);
        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }
}
