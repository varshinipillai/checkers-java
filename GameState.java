package util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tracks live game statistics: scores, move history, and turn count.
 * Kept separate from Game so the GUI can read it independently.
 */
public class GameState {

    private int blackCaptured = 0;   // pieces black has captured
    private int whiteCaptured = 0;   // pieces white has captured
    private int turnNumber   = 1;

    private final List<String> moveHistory = new ArrayList<>();

    // ── Captures ──────────────────────────────────────────────────────────────

    public void addCapture(String capturingColor) {
        if (capturingColor.equals("black")) blackCaptured++;
        else whiteCaptured++;
    }

    public int getBlackCaptured() { return blackCaptured; }
    public int getWhiteCaptured() { return whiteCaptured; }

    // ── Move history ──────────────────────────────────────────────────────────

    /**
     * Records a move in algebraic-style notation.
     * e.g. "T1  Player1 (black)   e3 → f4"
     */
    public void recordMove(String playerName, String color,
                           int fromRow, int fromCol,
                           int toRow,   int toCol,
                           boolean wasJump) {
        String from = toAlgebraic(fromRow, fromCol);
        String to   = toAlgebraic(toRow,   toCol);
        String arrow = wasJump ? " ✕ " : " → ";
        String entry = String.format("%-3d  %-10s (%s)   %s%s%s",
                turnNumber, playerName, color, from, arrow, to);
        moveHistory.add(entry);
    }

    public void incrementTurn() { turnNumber++; }
    public int  getTurnNumber()  { return turnNumber; }

    /** Returns move history newest-first for display. */
    public List<String> getHistoryNewestFirst() {
        List<String> copy = new ArrayList<>(moveHistory);
        Collections.reverse(copy);
        return copy;
    }

    public void reset() {
        blackCaptured = 0;
        whiteCaptured = 0;
        turnNumber    = 1;
        moveHistory.clear();
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    /** Converts (row, col) to chess-style label: col letter + row number. */
    private String toAlgebraic(int row, int col) {
        return String.valueOf((char)('a' + col)) + (8 - row);
    }
}
