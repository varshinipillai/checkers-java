package player;

/**
 * Abstract base class for all player types.
 * Holds the player's color and name.
 * Subclasses define how they interact with the game (human input, AI, etc.)
 */
public abstract class Player {

    private final String color;   // "black" or "white"
    private final String name;

    public Player(String name, String color) {
        this.name = name;
        this.color = color;
    }

    public String getColor() { return color; }
    public String getName()  { return name;  }

    @Override
    public String toString() {
        return name + " (" + color + ")";
    }
}
