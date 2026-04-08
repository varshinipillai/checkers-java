package model;

/**
 * A standard (non-king) checker piece.
 * Implements the Piece interface with colour-based movement direction.
 */
public class Checker implements Piece {

    private final String color;  // "black" or "white"
    private boolean king;

    public Checker(String color) {
        this.color = color;
        this.king = false;
    }

    @Override
    public String getColor() {
        return color;
    }

    @Override
    public boolean isKing() {
        return king;
    }

    @Override
    public void promote() {
        this.king = true;
    }

    // White pieces start at the top, move downward (increasing row index)
    @Override
    public boolean canMoveDown() {
        return king || color.equals("white");
    }

    // Black pieces start at the bottom, move upward (decreasing row index)
    @Override
    public boolean canMoveUp() {
        return king || color.equals("black");
    }

    @Override
    public String toString() {
        return (king ? "K" : "C") + "(" + color.charAt(0) + ")";
    }
}
