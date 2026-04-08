package model;

/**
 * Interface representing a game piece on the checkers board.
 * Any piece type must implement these core behaviours.
 */
public interface Piece {

    String getColor();      // "black" or "white"
    boolean isKing();
    void promote();         // turn into a king
    boolean canMoveUp();    // white moves up the board
    boolean canMoveDown();  // black moves down the board
}
