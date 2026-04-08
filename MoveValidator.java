package logic;

import model.Board;
import java.util.List;

/**
 * Interface that defines the contract for move validation.
 * Any class that validates checkers moves must implement this.
 */
public interface MoveValidator {

    /**
     * Returns all valid simple move destinations (distance 1 diagonal)
     * for the piece at (row, col).
     */
    List<int[]> getSimpleMoves(Board board, int row, int col);

    /**
     * Returns all valid jump destinations (distance 2 diagonal, capturing)
     * for the piece at (row, col).
     */
    List<int[]> getJumps(Board board, int row, int col);

    /**
     * Returns true if the given move from (fromRow, fromCol) to
     * (toRow, toCol) is legal on the current board for the active color.
     */
    boolean isValidMove(Board board, int fromRow, int fromCol,
                        int toRow, int toCol, String activeColor);
}
