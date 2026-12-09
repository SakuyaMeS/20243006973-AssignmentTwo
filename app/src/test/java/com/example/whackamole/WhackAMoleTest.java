package com.example.whackamole;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.CountDownTimer;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.LooperMode;

import java.time.Duration;
import java.util.ArrayList;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS-w411dp-h891dp-port", shadows = WhackAMoleTest.PlatformTimer.class)
@LooperMode(LooperMode.Mode.PAUSED)
public class WhackAMoleTest {
    // Use Android's timer with the test looper. The default shadow does not schedule ticks.
    @Implements(CountDownTimer.class)
    public static class PlatformTimer {
    }

    private static final int[] HOLES = {
            R.id.iv_without_mole_01, R.id.iv_without_mole_02, R.id.iv_without_mole_03,
            R.id.iv_without_mole_04, R.id.iv_without_mole_05, R.id.iv_without_mole_06,
            R.id.iv_without_mole_07, R.id.iv_without_mole_08, R.id.iv_without_mole_09
    };

    private Context app;

    @Before
    public void clearHighScores() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences("high_scores", Context.MODE_PRIVATE).edit().clear().commit();
        Leaderboard.getInstance().load(app);
    }

    @Test
    public void menuOpensBothScreensAndAnEmptyBoardHasNoRows() {
        MainActivity home = Robolectric.buildActivity(MainActivity.class).setup().get();
        home.findViewById(R.id.btn_play).performClick();
        assertDestination(shadowOf(home).getNextStartedActivity(), GameActivity.class);
        home.findViewById(R.id.btn_leaderboard).performClick();
        Intent scores = shadowOf(home).getNextStartedActivity();
        assertDestination(scores, LeaderboardActivity.class);
        LeaderboardActivity board = Robolectric.buildActivity(LeaderboardActivity.class, scores)
                .setup().get();
        assertEquals(View.VISIBLE, board.findViewById(R.id.tv_empty).getVisibility());
        assertEquals(View.GONE, board.findViewById(R.id.row_1).getVisibility());
        board.onBackPressed();
        assertTrue(board.isFinishing());
    }

    @Test
    public void oneMolePerIntervalAndOnePointPerHitUntilTheDeadline() {
        GameActivity game = Robolectric.buildActivity(GameActivity.class).setup().get();
        assertEquals("Time: 30", text(game, R.id.tv_timer_text));
        assertEquals("Score: 0", text(game, R.id.tv_score_text));
        int first = visibleHole(game);
        assertTrue(first >= 0);
        game.findViewById(HOLES[(first + 1) % 9]).performClick();
        assertEquals("Score: 0", text(game, R.id.tv_score_text));

        tick(1);
        int next = visibleHole(game);
        assertTrue(next >= 0);
        assertNotEquals(first, next);
        assertEquals("Time: 29", text(game, R.id.tv_timer_text));
        View mole = game.findViewById(HOLES[next]);
        mole.performClick();
        mole.performClick();
        assertEquals("Score: 1", text(game, R.id.tv_score_text));
        assertEquals(-1, visibleHole(game));

        tick(28);
        // Sample inside the final second, after the main thread has delivered its tick.
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100));
        assertEquals("Time: 1", text(game, R.id.tv_timer_text));
        assertNull(shadowOf(game).getNextStartedActivity());
        tick(1);
        Intent result = shadowOf(game).getNextStartedActivity();
        assertDestination(result, PlayerActivity.class);
        assertEquals(1, result.getIntExtra(PlayerActivity.EXTRA_SCORE, -1));
        assertTrue(game.isFinishing());
        tick(2);
        assertNull(shadowOf(game).getNextStartedActivity());
    }

    @Test
    public void validNameAndColourSaveOneScoreAndOpenTheBoard() {
        Intent score = new Intent(app, PlayerActivity.class).putExtra(PlayerActivity.EXTRA_SCORE, 12);
        PlayerActivity form = Robolectric.buildActivity(PlayerActivity.class, score).setup().get();
        assertEquals("Score: 12", text(form, R.id.tv_playerscore));
        EditText name = form.findViewById(R.id.et_playername);
        View submit = form.findViewById(R.id.btn_submit);
        submit.performClick();
        assertNotNull(name.getError());
        name.setText("  Kai  ");
        submit.performClick();
        assertNull(shadowOf(form).getNextStartedActivity());
        RadioGroup colours = form.findViewById(R.id.rg_avatar);
        assertEquals(6, colours.getChildCount());
        colours.check(R.id.rb_pink);
        submit.performClick();
        assertFalse(submit.isEnabled());
        Intent destination = shadowOf(form).getNextStartedActivity();
        assertDestination(destination, LeaderboardActivity.class);
        assertTrue(form.isFinishing());

        LeaderboardActivity board = Robolectric.buildActivity(LeaderboardActivity.class, destination)
                .setup().get();
        assertEquals("Kai scored:", text(board, R.id.tv_leaderboard_name1));
        assertEquals("12", text(board, R.id.tv_leaderboard_score1));
        assertEquals(View.VISIBLE, board.findViewById(R.id.row_1).getVisibility());
        assertEquals(View.GONE, board.findViewById(R.id.row_2).getVisibility());
        ImageView portrait = board.findViewById(R.id.iv_leaderboard_avatar1);
        assertEquals(5, portrait.getDrawable().getLevel());
    }

    @Test
    public void fiveHighestRecordsSurviveReloadIncludingTiesAndRepeatNames() {
        Leaderboard board = Leaderboard.getInstance();
        int[] input = {3, 8, 7, 11, 4, 7, 1};
        for (int i = 0; i < input.length; i++) {
            String name = i == 2 || i == 5 ? "Sam" : "Player " + i;
            Drawable avatar = app.getDrawable(R.drawable.player_avatar);
            avatar.setLevel(i % 6);
            board.updateLeaderboard(new Player(name, avatar, input[i]));
        }
        Player beforeReload = board.getLeaderboard().get(0);
        board.load(app);
        ArrayList<Player> scores = board.getLeaderboard();
        assertNotSame(beforeReload, scores.get(0));
        int[] expected = {11, 8, 7, 7, 4};
        assertEquals(expected.length, scores.size());
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], scores.get(i).getPlayerScore());
        }
        assertEquals("Sam", scores.get(2).getPlayerName());
        assertEquals("Sam", scores.get(3).getPlayerName());
        assertEquals(2, scores.get(2).getPlayerAvatar().getLevel());
        assertEquals(5, scores.get(3).getPlayerAvatar().getLevel());
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void savedColoursAndIndividualAvatarDrawablesUseTheSameSixImages() {
        int[] artwork = {
                R.drawable.img_grey_mole, R.drawable.img_blue_mole, R.drawable.img_orange_mole,
                R.drawable.img_green_mole, R.drawable.img_purple_mole, R.drawable.img_pink_mole
        };
        Leaderboard board = Leaderboard.getInstance();
        for (int colour = 0; colour < artwork.length; colour++) {
            app.getSharedPreferences("high_scores", Context.MODE_PRIVATE).edit()
                    .putInt("count", 1).putString("name0", "Old score")
                    .putInt("avatar0", colour).putInt("score0", 8).commit();
            board.load(app);
            Player old = board.getLeaderboard().get(0);
            BitmapDrawable original = (BitmapDrawable) app.getDrawable(artwork[colour]);
            BitmapDrawable restored = (BitmapDrawable) old.getPlayerAvatar().getCurrent();
            assertTrue(original.getBitmap().sameAs(restored.getBitmap()));
            Player next = new Player("New score", original, 9);
            assertSame(original, next.getPlayerAvatar());
            board.updateLeaderboard(next);
            assertSame(next, board.getLeaderboard().get(0));
            board.load(app);
            Player first = board.getLeaderboard().get(0);
            assertEquals("New score", first.getPlayerName());
            assertEquals(9, first.getPlayerScore());
            assertEquals(colour, first.getPlayerAvatar().getLevel());
        }
    }

    @Test
    public void gameLogicCanFinishWithAnApplicationContext() {
        ArrayList<ImageView> holes = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            holes.add(new ImageView(app));
        }
        GameLogic game = new GameLogic(app, holes, new TextView(app), new TextView(app));
        game.startGame();
        tick(30);
        Intent result = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertDestination(result, PlayerActivity.class);
        assertEquals(0, result.getIntExtra(PlayerActivity.EXTRA_SCORE, -1));
        assertTrue((result.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }

    @Test
    public void allSixColoursFitInsideTheDiagramLayoutOnPixel6() {
        PlayerActivity form = Robolectric.buildActivity(PlayerActivity.class).setup().get();
        ViewGroup content = form.findViewById(android.R.id.content);
        LinearLayout root = (LinearLayout) content.getChildAt(0);
        RadioGroup colours = form.findViewById(R.id.rg_avatar);
        ViewGroup section = (ViewGroup) colours.getParent();
        assertSame(root, section.getParent());
        View pink = form.findViewById(R.id.rb_pink);
        assertTrue(pink.getHeight() > 0);
        assertTrue(colours.getTop() + pink.getBottom() <= section.getHeight());
    }

    @Test
    @Config(qualifiers = "en-rUS-w891dp-h411dp-land")
    public void theEntireFormCanScrollOnAShortScreen() {
        PlayerActivity form = Robolectric.buildActivity(PlayerActivity.class).setup().get();
        ViewGroup content = form.findViewById(android.R.id.content);
        ScrollView scroll = (ScrollView) content.getChildAt(0);
        scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
        assertTrue(scroll.getScrollY() > 0);
        View submit = form.findViewById(R.id.btn_submit);
        Rect visible = new Rect();
        assertTrue(submit.getGlobalVisibleRect(visible));
        assertEquals(submit.getHeight(), visible.height());
    }

    @Test
    public void recreatingTheScreenKeepsTheScoreAndOriginalDeadline() {
        ActivityController<GameActivity> controller = Robolectric.buildActivity(GameActivity.class).setup();
        GameActivity first = controller.get();
        first.findViewById(HOLES[visibleHole(first)]).performClick();
        tick(12);
        controller.recreate();
        GameActivity restored = controller.get();
        assertEquals("Score: 1", text(restored, R.id.tv_score_text));
        assertEquals("Time: 18", text(restored, R.id.tv_timer_text));
        tick(18);
        Intent result = shadowOf(restored).getNextStartedActivity();
        assertDestination(result, PlayerActivity.class);
        assertEquals(1, result.getIntExtra(PlayerActivity.EXTRA_SCORE, -1));
    }

    @Test
    public void leavingGameEarlyDoesNotOpenTheScoreFormLater() {
        ActivityController<GameActivity> controller = Robolectric.buildActivity(GameActivity.class).setup();
        GameActivity game = controller.get();
        game.onBackPressed();
        controller.pause().stop().destroy();
        tick(31);
        assertNull(shadowOf(game).getNextStartedActivity());
    }

    @Test
    public void backingOutOfTheScoreFormDiscardsTheRound() {
        Intent intent = new Intent(app, PlayerActivity.class).putExtra(PlayerActivity.EXTRA_SCORE, 5);
        PlayerActivity form = Robolectric.buildActivity(PlayerActivity.class, intent).setup().get();
        form.onBackPressed();
        assertTrue(form.isFinishing());
        assertTrue(Leaderboard.getInstance().getLeaderboard().isEmpty());
        assertNull(shadowOf(form).getNextStartedActivity());
    }

    @Test
    public void returningAfterTheDeadlineOpensOneScoreForm() {
        ActivityController<GameActivity> controller = Robolectric.buildActivity(GameActivity.class).setup();
        GameActivity game = controller.get();
        controller.pause().stop();
        tick(31);
        assertNull(shadowOf(game).getNextStartedActivity());
        controller.restart().start().resume();
        assertDestination(shadowOf(game).getNextStartedActivity(), PlayerActivity.class);
        assertNull(shadowOf(game).getNextStartedActivity());
    }

    private static int visibleHole(GameActivity game) {
        int found = -1;
        for (int i = 0; i < HOLES.length; i++) {
            if (game.findViewById(HOLES[i]).getContentDescription().toString().startsWith("Mole in")) {
                assertEquals("Only one mole may be on the board", -1, found);
                found = i;
            }
        }
        return found;
    }

    private static void tick(int seconds) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(seconds));
    }

    private static String text(Activity activity, int id) {
        return ((TextView) activity.findViewById(id)).getText().toString();
    }

    private static void assertDestination(Intent intent, Class<? extends Activity> activity) {
        assertNotNull(intent);
        assertEquals(activity.getName(), intent.getComponent().getClassName());
    }
}
