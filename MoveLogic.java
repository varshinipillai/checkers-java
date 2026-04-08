package logic;

import model.Board;
import model.Piece;

import java.util.List;

/**
 * Handles the execution of a validated move on the Board.
 * Uses MoveGenerator to validate; then actually mutates board state.
 */
public class MoveLogic {

    private final MoveGenerator generator;

    public MoveLogic() {
        this.generator = new MoveGenerator();
    }

    /**
     * Attempts to apply the move from (fromRow,fromCol) → (toRow,toCol).
     *
     * @return true if the move was applied successfully AND the piece can
     *         chain-jump again (multi-jump turn continues).
     *         Returns false if the move was invalid.
     *         After a normal move or a final jump, the turn ends (handled by Game).
     */
    public MoveResult applyMove(Board board, int fromRow, int fromCol,
                                int toRow, int toCol, String activeColor) {

        if (!generator.isValidMove(board, fromRow, fromCol, toRow, toCol, activeColor)) {
            return MoveResult.INVALID;
        }

        int dRow = Math.abs(toRow - fromRow);
        board.movePiece(fromRow, fromCol, toRow, toCol);

        // If it was a jump, remove the captured piece
        boolean wasJump = (dRow == 2);
        if (wasJump) {
            int midRow = (fromRow + toRow) / 2;
            int midCol = (fromCol + toCol) / 2;
            board.removePiece(midRow, midCol);
        }

        // Promote to king if applicable
        board.checkAndPromote(toRow, toCol);

        // Check if a chain jump is still available from the new position
        if (wasJump) {
            Piece landed = board.getPiece(toRow, toCol);
            // No chain jump if the piece was just promoted (rule: turn ends on promotion)
            boolean justPromoted = landed.isKing() && (toRow == 0 || toRow == Board.SIZE - 1);
            if (!justPromoted) {
                List<int[]> furtherJumps = generator.getJumps(board, toRow, toCol);
                if (!furtherJumps.isEmpty()) {
                    return MoveResult.JUMP_AGAIN;   // same player jumps again
                }
            }
        }

        return MoveResult.SUCCESS;
    }

    public MoveGenerator getGenerator() {
        return generator;
    }

    /** Outcome of attempting a move. */
    public enum MoveResult {
        INVALID,        // move was not legal
        SUCCESS,        // move applied, turn ends
        JUMP_AGAIN      // jump applied, same player must jump again
    }
}
