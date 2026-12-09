package com.example.whackamole;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LevelListDrawable;

import java.util.ArrayList;

public final class Leaderboard {
    private static final int MAX_LEADERBOARD_SIZE = 5;
    private static final Leaderboard leaderboardInstance = new Leaderboard();

    private ArrayList<Player> leaderboard = new ArrayList<>();
    private SharedPreferences preferences;
    private Drawable.ConstantState avatarPalette;

    private Leaderboard() {
    }

    public static Leaderboard getInstance() {
        return leaderboardInstance;
    }

    void load(Context context) {
        Context app = context.getApplicationContext();
        preferences = app.getSharedPreferences("high_scores", Context.MODE_PRIVATE);
        avatarPalette = app.getDrawable(R.drawable.player_avatar).getConstantState();
        leaderboard.clear();
        int count = preferences.getInt("count", 0);
        for (int i = 0; i < count; i++) {
            String name = preferences.getString("name" + i, "");
            Drawable avatar = avatarPalette.newDrawable();
            avatar.setLevel(preferences.getInt("avatar" + i, 0));
            int score = preferences.getInt("score" + i, 0);
            leaderboard.add(new Player(name, avatar, score));
        }
    }

    public void updateLeaderboard(Player newPlayer) {
        ArrayList<Player> ranked = new ArrayList<>(leaderboard);
        ranked.add(newPlayer);
        ranked.sort((first, second) ->
                Integer.compare(second.getPlayerScore(), first.getPlayerScore()));
        if (ranked.size() > MAX_LEADERBOARD_SIZE) {
            ranked.remove(MAX_LEADERBOARD_SIZE);
        }
        if (preferences != null) {
            save(ranked);
        }
        leaderboard = ranked;
    }

    private void save(ArrayList<Player> ranked) {
        SharedPreferences.Editor editor = preferences.edit().putInt("count", ranked.size());
        for (int i = 0; i < ranked.size(); i++) {
            Player player = ranked.get(i);
            editor.putString("name" + i, player.getPlayerName());
            editor.putInt("avatar" + i, avatarIndex(player.getPlayerAvatar()));
            editor.putInt("score" + i, player.getPlayerScore());
        }
        editor.apply();
    }

    private int avatarIndex(Drawable image) {
        if (image instanceof LevelListDrawable) {
            return image.getLevel();
        }
        // A caller can also pass one of the six PNGs directly to the Player constructor.
        if (image instanceof BitmapDrawable) {
            Bitmap selected = ((BitmapDrawable) image).getBitmap();
            Drawable choices = avatarPalette.newDrawable();
            for (int colour = 0; colour < 6; colour++) {
                choices.setLevel(colour);
                Bitmap candidate = ((BitmapDrawable) choices.getCurrent()).getBitmap();
                if (candidate == selected || candidate.sameAs(selected)) {
                    return colour;
                }
            }
        }
        throw new IllegalArgumentException("Select one of the six mole avatars.");
    }

    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }
}
