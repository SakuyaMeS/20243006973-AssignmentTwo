package com.example.whackamole;

import android.content.Context;
import android.graphics.drawable.Drawable;

public final class Player {
    // The order matches the six buttons in the player screen.
    private static final int[] AVATARS = {
            R.drawable.img_grey_mole, R.drawable.img_blue_mole, R.drawable.img_orange_mole,
            R.drawable.img_green_mole, R.drawable.img_purple_mole, R.drawable.img_pink_mole
    };

    private final String playerName;
    private final Drawable playerAvatar;
    private final int playerScore;
    private final int avatarIndex;

    public Player(Context context, String name, int avatarIndex, int score) {
        this.playerName = name;
        this.avatarIndex = avatarIndex;
        this.playerAvatar = context.getDrawable(AVATARS[avatarIndex]);
        this.playerScore = score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    public int getPlayerScore() {
        return playerScore;
    }

    int getAvatarIndex() {
        return avatarIndex;
    }
}
