package model;

/**
 * A king checker piece - extends Checker.
 * Kings can move both up and down the board regardless of color.
 * Created via promotion when a piece reaches the opposite end.
 */
public class KingChecker extends Checker {

    public KingChecker(String color) {
        super(color);
        promote(); // kings are always promoted
    }

    @Override
    public boolean canMoveUp() {
        return true;
    }

    @Override
    public boolean canMoveDown() {
        return true;
    }

    @Override
    public String toString() {
        return "K(" + getColor().charAt(0) + ")";
    }
}
