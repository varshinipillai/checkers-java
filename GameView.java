package ui;

import model.Board;

/**
 * Interface for any view of the checkers game.
 * Decouples game logic from how the board is displayed.
 * A Swing GUI and a console view both implement this contract.
 */
public interface GameView {

    /** Fully redraws the board from the given state. */
    void render(Board board);

    /** Displays a status message (e.g. "Black's turn", "White wins!"). */
    void showMessage(String message);

    /** Highlights valid destination squares for the selected piece. */
    void highlightSquares(int[][] squares);

    /** Clears all highlights from the board. */
    void clearHighlights();
}
