package game;

import player.HumanPlayer;
import player.Player;
import ui.CheckersGUI;

import javax.swing.SwingUtilities;

/**
 * Entry point for the Checkers application.
 * Creates players, the Game, and the GUI — then wires them together.
 */
public class Main {

    public static void main(String[] args) {
        // Player 1 = black (moves first), Player 2 = white
        Player p1 = new HumanPlayer("Player 1", "black");
        Player p2 = new HumanPlayer("Player 2", "white");

        Game game = new Game(p1, p2);

        // Build the GUI on the Swing event-dispatch thread (best practice)
        SwingUtilities.invokeLater(() -> {
            CheckersGUI gui = new CheckersGUI(game);
            game.setView(gui);
        });
    }
}
