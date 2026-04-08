package logic;

import model.Board;
import model.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements MoveValidator.
 * Generates all legal simple moves and jumps for a given piece.
 */
public class MoveGenerator implements MoveValidator {

    /**
     * Returns all simple (non-capturing) diagonal moves for the piece at
     * (row, col). Filters out squares that are occupied or out of bounds.
     */
    @Override
    public List<int[]> getSimpleMoves(Board board, int row, int col) {
        List<int[]> moves = new ArrayList<>();
        Piece piece = board.getPiece(row, col);
        if (piece == null) return moves;

        int[][] directions = getDirections(piece);
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (board.isInBounds(newRow, newCol)
                    && board.getPiece(newRow, newCol) == null) {
                moves.add(new int[]{newRow, newCol});
            }
        }
        return moves;
    }

    /**
     * Returns all jump (capturing) destinations for the piece at (row, col).
     * A jump is valid when an enemy sits diagonally adjacent and the square
     * beyond it is empty.
     */
    @Override
    public List<int[]> getJumps(Board board, int row, int col) {
        List<int[]> jumps = new ArrayList<>();
        Piece piece = board.getPiece(row, col);
        if (piece == null) return jumps;

        int[][] directions = getDirections(piece);
        for (int[] dir : directions) {
            int midRow = row + dir[0];
            int midCol = col + dir[1];
            int landRow = row + dir[0] * 2;
            int landCol = col + dir[1] * 2;

            if (!board.isInBounds(landRow, landCol)) continue;

            Piece mid = board.getPiece(midRow, midCol);
            Piece land = board.getPiece(landRow, landCol);

            // Middle must be an enemy, landing square must be empty
            if (mid != null && !mid.getColor().equals(piece.getColor())
                    && land == null) {
                jumps.add(new int[]{landRow, landCol});
            }
        }
        return jumps;
    }

    /**
     * Validates that a move from (fromRow,fromCol) → (toRow,toCol) is legal.
     * Enforces the mandatory-jump rule: if any piece of activeColor can jump,
     * simple moves are not allowed.
     */
    @Override
    public boolean isValidMove(Board board, int fromRow, int fromCol,
                               int toRow, int toCol, String activeColor) {
        Piece piece = board.getPiece(fromRow, fromCol);
        if (piece == null || !piece.getColor().equals(activeColor)) return false;

        int dRow = toRow - fromRow;
        int dCol = toCol - fromCol;
        int absDRow = Math.abs(dRow);
        int absDCol = Math.abs(dCol);

        // Must be a diagonal move of distance 1 or 2
        if (absDRow != absDCol || (absDRow != 1 && absDRow != 2)) return false;

        if (absDRow == 2) {
            // It's a jump — check it exists in legal jumps list
            List<int[]> jumps = getJumps(board, fromRow, fromCol);
            return jumps.stream().anyMatch(j -> j[0] == toRow && j[1] == toCol);
        } else {
            // It's a simple move — only allowed if no jumps exist for any piece
            if (anyJumpAvailable(board, activeColor)) return false;
            List<int[]> moves = getSimpleMoves(board, fromRow, fromCol);
            return moves.stream().anyMatch(m -> m[0] == toRow && m[1] == toCol);
        }
    }

    /**
     * Returns true if any piece of the given color has at least one jump available.
     * Used to enforce the mandatory-jump rule.
     */
    public boolean anyJumpAvailable(Board board, String color) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Piece p = board.getPiece(r, c);
                if (p != null && p.getColor().equals(color)) {
                    if (!getJumps(board, r, c).isEmpty()) return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns valid movement directions based on the piece type.
     * Kings move in all 4 diagonals; regular pieces move in 2.
     */
    private int[][] getDirections(Piece piece) {
        List<int[]> dirs = new ArrayList<>();
        if (piece.canMoveUp())   { dirs.add(new int[]{-1, -1}); dirs.add(new int[]{-1, 1}); }
        if (piece.canMoveDown()) { dirs.add(new int[]{1, -1});  dirs.add(new int[]{1, 1});  }
        return dirs.toArray(new int[0][]);
    }
}
