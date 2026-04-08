package util;

import javax.swing.Timer;
import java.util.function.Consumer;

/**
 * A per-turn countdown timer built on Swing's Timer (fires on EDT).
 * Calls onTick every second with the elapsed seconds for the current turn.
 * Stops automatically when reset() is called.
 */
public class TurnTimer {

    private final Timer swingTimer;
    private int elapsedSeconds = 0;

    public TurnTimer(Consumer<Integer> onTick) {
        swingTimer = new Timer(1000, e -> {
            elapsedSeconds++;
            onTick.accept(elapsedSeconds);
        });
    }

    /** Start timing a new turn (resets elapsed counter). */
    public void startNewTurn() {
        swingTimer.stop();
        elapsedSeconds = 0;
        swingTimer.start();
    }

    public void stop() {
        swingTimer.stop();
    }

    public int getElapsed() {
        return elapsedSeconds;
    }

    /** Format as mm:ss string. */
    public static String format(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
