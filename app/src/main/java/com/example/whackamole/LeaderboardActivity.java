package com.example.whackamole;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

public class LeaderboardActivity extends Activity {
    private static final int[] ROWS = {
            R.id.row_1, R.id.row_2, R.id.row_3, R.id.row_4, R.id.row_5
    };
    private static final int[] AVATARS = {
            R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2, R.id.iv_leaderboard_avatar3,
            R.id.iv_leaderboard_avatar4, R.id.iv_leaderboard_avatar5
    };
    private static final int[] NAMES = {
            R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2, R.id.tv_leaderboard_name3,
            R.id.tv_leaderboard_name4, R.id.tv_leaderboard_name5
    };
    private static final int[] SCORES = {
            R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2, R.id.tv_leaderboard_score3,
            R.id.tv_leaderboard_score4, R.id.tv_leaderboard_score5
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        Leaderboard board = Leaderboard.getInstance();
        board.load(this);
        ArrayList<Player> players = board.getLeaderboard();
        findViewById(R.id.tv_empty).setVisibility(players.isEmpty() ? View.VISIBLE : View.GONE);
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            findViewById(ROWS[i]).setVisibility(View.VISIBLE);
            ImageView avatar = findViewById(AVATARS[i]);
            TextView name = findViewById(NAMES[i]);
            TextView score = findViewById(SCORES[i]);
            avatar.setImageDrawable(player.getPlayerAvatar());
            name.setText(getString(R.string.player_scored, player.getPlayerName()));
            score.setText(String.valueOf(player.getPlayerScore()));
        }
    }
}
