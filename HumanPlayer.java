package player;

/**
 * Represents a human player.
 * Extends Player — moves are driven by mouse clicks in CheckersGUI,
 * so no extra logic is needed here. The class exists to enable future
 * polymorphism (e.g. swapping in AIPlayer without changing Game).
 */
public class HumanPlayer extends Player {

    public HumanPlayer(String name, String color) {
        super(name, color);
    }
}
