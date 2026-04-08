package game;

import logic.MoveLogic;
import logic.MoveLogic.MoveResult;
import logic.MoveGenerator;
import model.Board;
import model.Piece;
import player.Player;
import ui.CheckersGUI;
import ui.GameView;
import util.GameState;
import util.SoundPlayer;
import util.TurnTimer;

import java.util.List;

/**
 * Central game controller.
 * Owns the Board, two Players, MoveLogic, GameState, TurnTimer, and SoundPlayer.
 * Receives click events from the GUI and drives the turn cycle.
 */
public class Game {

    private Board board;
    private final Player player1;   // black
    private final Player player2;   // white
    private Player currentPlayer;

    private final MoveLogic     moveLogic;
    private final MoveGenerator generator;
    private final GameState     gameState;
    private final TurnTimer     turnTimer;

    private GameView view;

    // Selection state
    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean midJump = false;

    public Game(Player p1, Player p2) {
        this.player1       = p1;
        this.player2       = p2;
        this.board         = new Board();
        this.moveLogic     = new MoveLogic();
        this.generator     = moveLogic.getGenerator();
        this.gameState     = new GameState();
        this.currentPlayer = p1;

        // Timer ticks every second → push updated label to GUI
        this.turnTimer = new TurnTimer(secs -> {
            if (view != null) {
                ((CheckersGUI) view).updateTimer(secs);
            }
        });
    }

    public void setView(GameView view) {
        this.view = view;
        refreshView();
        turnTimer.startNewTurn();
    }

    // ── Click handling ────────────────────────────────────────────────────────

    public void handleClick(int row, int col) {
        if (isGameOver()) return;

        Piece clicked = board.getPiece(row, col);

        // No piece selected yet
        if (selectedRow == -1) {
            if (clicked == null || !clicked.getColor().equals(currentPlayer.getColor())) {
                view.showMessage(currentPlayer.getName() + "'s turn  (" + currentPlayer.getColor() + ")");
                return;
            }
            selectPiece(row, col);
            return;
        }

        // Clicked same piece — deselect
        if (row == selectedRow && col == selectedCol) {
            if (!midJump) deselect();
            return;
        }

        // Clicked another friendly piece — switch selection
        if (!midJump && clicked != null
                && clicked.getColor().equals(currentPlayer.getColor())) {
            selectPiece(row, col);
            return;
        }

        // Snapshot king status before move (to detect fresh promotion)
        boolean wasKingBefore = false;
        Piece mover = board.getPiece(selectedRow, selectedCol);
        if (mover != null) wasKingBefore = mover.isKing();

        boolean isJumpAttempt = Math.abs(row - selectedRow) == 2;

        MoveResult result = moveLogic.applyMove(
                board, selectedRow, selectedCol, row, col, currentPlayer.getColor());

        switch (result) {
            case INVALID -> {
                SoundPlayer.play(SoundPlayer.SoundType.INVALID);
                view.showMessage("Invalid move — try again.");
            }

            case JUMP_AGAIN -> {
                gameState.recordMove(currentPlayer.getName(), currentPlayer.getColor(),
                        selectedRow, selectedCol, row, col, true);
                gameState.addCapture(currentPlayer.getColor());
                SoundPlayer.play(SoundPlayer.SoundType.CAPTURE);

                midJump = true;
                selectedRow = row;
                selectedCol = col;
                showHighlights(row, col, true);
                ((CheckersGUI) view).setSelected(row, col);
                view.render(board);
                ((CheckersGUI) view).updateScores(gameState);
                view.showMessage(currentPlayer.getName() + " — jump again!");
            }

            case SUCCESS -> {
                boolean captured = isJumpAttempt;
                gameState.recordMove(currentPlayer.getName(), currentPlayer.getColor(),
                        selectedRow, selectedCol, row, col, captured);

                // Check for fresh king promotion
                Piece landed = board.getPiece(row, col);
                boolean justPromoted = (landed != null && landed.isKing() && !wasKingBefore);

                if (captured) {
                    gameState.addCapture(currentPlayer.getColor());
                    SoundPlayer.play(justPromoted
                            ? SoundPlayer.SoundType.KING
                            : SoundPlayer.SoundType.CAPTURE);
                } else {
                    SoundPlayer.play(justPromoted
                            ? SoundPlayer.SoundType.KING
                            : SoundPlayer.SoundType.MOVE);
                }

                midJump = false;
                deselect();
                view.render(board);
                ((CheckersGUI) view).updateScores(gameState);
                ((CheckersGUI) view).updateHistory(gameState);

                if (isGameOver()) {
                    announceWinner();
                } else {
                    switchTurn();
                }
            }
        }
    }

    // ── Restart ───────────────────────────────────────────────────────────────

    public void restart() {
        board          = new Board();
        currentPlayer  = player1;
        selectedRow    = -1;
        selectedCol    = -1;
        midJump        = false;
        gameState.reset();
        turnTimer.startNewTurn();
        view.clearHighlights();
        view.render(board);
        ((CheckersGUI) view).updateScores(gameState);
        ((CheckersGUI) view).updateHistory(gameState);
        refreshView();
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private void selectPiece(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        ((CheckersGUI) view).setSelected(row, col);
        boolean mustJump = generator.anyJumpAvailable(board, currentPlayer.getColor());
        showHighlights(row, col, mustJump);
        view.render(board);
        view.showMessage(currentPlayer.getName() + "'s turn — piece selected.");
    }

    private void showHighlights(int row, int col, boolean jumpsOnly) {
        List<int[]> targets = jumpsOnly
                ? generator.getJumps(board, row, col)
                : generator.getSimpleMoves(board, row, col);
        view.highlightSquares(targets.toArray(new int[0][]));
    }

    private void deselect() {
        selectedRow = -1;
        selectedCol = -1;
        view.clearHighlights();
    }

    private void switchTurn() {
        gameState.incrementTurn();
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        turnTimer.startNewTurn();
        refreshView();
    }

    private void refreshView() {
        view.render(board);
        view.showMessage(currentPlayer.getName() + "'s turn  (" + currentPlayer.getColor() + ")");
    }

    private boolean isGameOver() {
        return board.countPieces("black") == 0
                || board.countPieces("white") == 0
                || !hasAnyMove(currentPlayer.getColor());
    }

    private boolean hasAnyMove(String color) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Piece p = board.getPiece(r, c);
                if (p != null && p.getColor().equals(color)) {
                    if (!generator.getSimpleMoves(board, r, c).isEmpty()
                            || !generator.getJumps(board, r, c).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void announceWinner() {
        turnTimer.stop();
        Player winner;
        if (board.countPieces("black") == 0) {
            winner = player2;  // all black pieces gone → white wins
        } else if (board.countPieces("white") == 0) {
            winner = player1;  // all white pieces gone → black wins
        } else {
            // Current player has no moves → they lose; the other player wins
            winner = (currentPlayer == player1) ? player2 : player1;
        }
        SoundPlayer.play(SoundPlayer.SoundType.WIN);
        view.showMessage("🏆  " + winner.getName() + " wins!  Game over.");
    }

    public GameState getGameState() { return gameState; }
}
