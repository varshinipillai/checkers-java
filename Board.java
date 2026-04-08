package model;

/**
 * Represents the 8x8 checkers board.
 * Grid is stored as a 2D array of Piece objects (null = empty).
 * Row 0 is the top of the board (white side).
 */
public class Board {

    public static final int SIZE = 8;
    private Piece[][] grid;

    public Board() {
        grid = new Piece[SIZE][SIZE];
        setupPieces();
    }

    // Deep-copy constructor used by game logic to simulate moves
    public Board(Board other) {
        grid = new Piece[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = other.grid[r][c];
                if (p != null) {
                    grid[r][c] = p.isKing()
                            ? new KingChecker(p.getColor())
                            : new Checker(p.getColor());
                }
            }
        }
    }

    /** Places the 12 white and 12 black pieces in their starting positions. */
    private void setupPieces() {
        // White pieces occupy rows 0-2, black pieces occupy rows 5-7
        // Checkers only go on dark squares: (row + col) % 2 == 1
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < SIZE; c++) {
                if ((r + c) % 2 == 1) {
                    grid[r][c] = new Checker("white");
                }
            }
        }
        for (int r = 5; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if ((r + c) % 2 == 1) {
                    grid[r][c] = new Checker("black");
                }
            }
        }
    }

    /** Returns the piece at (row, col), or null if empty or out of bounds. */
    public Piece getPiece(int row, int col) {
        if (!isInBounds(row, col)) return null;
        return grid[row][col];
    }

    /** Places a piece at (row, col). Pass null to clear the square. */
    public void setPiece(int row, int col, Piece piece) {
        if (isInBounds(row, col)) {
            grid[row][col] = piece;
        }
    }

    /** Moves a piece from (fromRow, fromCol) to (toRow, toCol) and clears origin. */
    public void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        Piece p = grid[fromRow][fromCol];
        grid[toRow][toCol] = p;
        grid[fromRow][fromCol] = null;
    }

    /** Removes (captures) the piece at (row, col). */
    public void removePiece(int row, int col) {
        grid[row][col] = null;
    }

    /**
     * Promotes a piece to king if it has reached the opposite end of the board.
     * White promotes at row 7, black promotes at row 0.
     */
    public void checkAndPromote(int row, int col) {
        Piece p = grid[row][col];
        if (p == null || p.isKing()) return;
        if ((p.getColor().equals("white") && row == SIZE - 1)
                || (p.getColor().equals("black") && row == 0)) {
            grid[row][col] = new KingChecker(p.getColor());
        }
    }

    public boolean isInBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    /** Counts remaining pieces of the given color. */
    public int countPieces(String color) {
        int count = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] != null && grid[r][c].getColor().equals(color)) {
                    count++;
                }
            }
        }
        return count;
    }
}
