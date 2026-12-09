package com.example.whackamole;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;

public final class Leaderboard {
    private static final int MAX_LEADERBOARD_SIZE = 5;
    private static final Leaderboard leaderboardInstance = new Leaderboard();

    private final ArrayList<Player> leaderboard = new ArrayList<>();
    private SharedPreferences preferences;

    private Leaderboard() {
    }

    public static Leaderboard getInstance() {
        return leaderboardInstance;
    }

    void load(Context context) {
        Context app = context.getApplicationContext();
        preferences = app.getSharedPreferences("high_scores", Context.MODE_PRIVATE);
        leaderboard.clear();
        int count = preferences.getInt("count", 0);
        for (int i = 0; i < count; i++) {
            String name = preferences.getString("name" + i, "");
            int avatar = preferences.getInt("avatar" + i, 0);
            int score = preferences.getInt("score" + i, 0);
            leaderboard.add(new Player(app, name, avatar, score));
        }
    }

    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);
        leaderboard.sort((first, second) ->
                Integer.compare(second.getPlayerScore(), first.getPlayerScore()));
        if (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(MAX_LEADERBOARD_SIZE);
        }

        if (preferences == null) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit().putInt("count", leaderboard.size());
        for (int i = 0; i < leaderboard.size(); i++) {
            Player player = leaderboard.get(i);
            editor.putString("name" + i, player.getPlayerName());
            editor.putInt("avatar" + i, player.getAvatarIndex());
            editor.putInt("score" + i, player.getPlayerScore());
        }
        editor.apply();
    }

    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }
}
