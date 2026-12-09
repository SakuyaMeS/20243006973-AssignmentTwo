package com.example.whackamole;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

public final class GameLogic {
    private static final long MOLE_DISPLAY_TIME = 1_000L;
    private static final long GAME_DURATION = 30_000L;

    private final Context context;
    private final ArrayList<Mole> moles = new ArrayList<>();
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private final Random random = new Random();
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private final Runnable moleRunnable = this::advanceMole;

    private CountDownTimer gameTimer;
    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex = -1;
    private boolean isGameRunning;
    private long endsAt;
    private long nextMoleAt;

    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;
        for (int i = 0; i < moleViews.size(); i++) {
            Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);
            mole.getImageView().setOnClickListener(view -> hit(mole));
        }
    }

    public void startGame() {
        if (isGameRunning) {
            return;
        }
        isGameRunning = true;
        long now = SystemClock.elapsedRealtime();
        if (endsAt == 0) {
            endsAt = now + GAME_DURATION;
        }
        updateScoreText();
        if (now >= endsAt) {
            finishGame();
            return;
        }
        startMoleLoop();
        startTimer();
    }

    public void startTimer() {
        long remaining = Math.max(0, endsAt - SystemClock.elapsedRealtime());
        displayTime(remaining);
        gameTimer = new CountDownTimer(remaining, 1_000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                displayTime(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                finishGame();
            }
        };
        gameTimer.start();
    }

    private void displayTime(long milliseconds) {
        timeRemaining = (int) ((milliseconds + 999L) / 1_000L);
        timerTextView.setText(context.getString(R.string.time_remaining, timeRemaining));
    }

    private void startMoleLoop() {
        long delay = nextMoleAt - SystemClock.elapsedRealtime();
        if (delay <= 0) {
            moleRunnable.run();
        } else {
            if (currentMoleIndex >= 0) {
                showMole(currentMoleIndex);
            }
            moleHandler.postDelayed(moleRunnable, delay);
        }
    }

    private void advanceMole() {
        long now = SystemClock.elapsedRealtime();
        if (!isGameRunning || now >= endsAt) {
            return;
        }

        // A mole that was still visible must visibly move to another hole.
        int next;
        do {
            next = random.nextInt(moles.size());
        } while (next == currentMoleIndex);
        hideMole();
        showMole(next);
        nextMoleAt = now + MOLE_DISPLAY_TIME;
        moleHandler.postDelayed(moleRunnable, MOLE_DISPLAY_TIME);
    }

    private void hit(Mole mole) {
        if (isGameRunning && mole.isVisible() && SystemClock.elapsedRealtime() < endsAt) {
            currentScore++;
            hideMole();
            updateScoreText();
        }
    }

    private void showMole(int index) {
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex >= 0) {
            moles.get(currentMoleIndex).setVisible(false);
            currentMoleIndex = -1;
        }
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score, currentScore));
    }

    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    void stopGame() {
        isGameRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    private void finishGame() {
        if (!isGameRunning) {
            return;
        }
        stopGame();
        hideMole();
        displayTime(0);
        Activity activity = context instanceof Activity ? (Activity) context : null;
        if (activity != null && activity.isFinishing()) {
            return;
        }
        Intent result = new Intent(context, PlayerActivity.class);
        result.putExtra(PlayerActivity.EXTRA_SCORE, currentScore);
        if (activity == null) {
            result.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(result);
        if (activity != null) {
            activity.finish();
        }
    }

    // Absolute elapsed times preserve the same round across rotation or backgrounding.
    void saveState(Bundle state) {
        state.putLong("endsAt", endsAt);
        state.putLong("nextMoleAt", nextMoleAt);
        state.putInt("moleIndex", currentMoleIndex);
        state.putInt("score", currentScore);
    }

    void restoreState(Bundle state) {
        endsAt = state.getLong("endsAt");
        nextMoleAt = state.getLong("nextMoleAt");
        currentMoleIndex = state.getInt("moleIndex", -1);
        currentScore = state.getInt("score");
    }
}
