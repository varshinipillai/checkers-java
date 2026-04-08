package ui;

import model.Board;
import model.Piece;
import game.Game;
import util.GameState;
import util.SoundPlayer;
import util.TurnTimer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Full Swing GUI for Checkers.
 * Layout: board panel (centre) + side panel (right) with scores, timer,
 *         move history, restart button, and sound toggle.
 */
public class CheckersGUI extends JFrame implements GameView {

    // ── Colours ───────────────────────────────────────────────────────────────
    private static final Color LIGHT_SQ     = new Color(240, 217, 181);
    private static final Color DARK_SQ      = new Color(181, 136,  99);
    private static final Color HL_MOVE      = new Color( 60, 179, 113, 160);
    private static final Color HL_SEL       = new Color(255, 215,   0, 200);
    private static final Color BLACK_PIECE  = new Color( 30,  30,  30);
    private static final Color WHITE_PIECE  = new Color(245, 245, 245);
    private static final Color KING_CROWN   = new Color(218, 165,  32);
    private static final Color PIECE_BORDER = new Color( 80,  80,  80);
    private static final Color PANEL_BG     = new Color( 40,  40,  40);
    private static final Color PANEL_FG     = new Color(220, 220, 220);
    private static final Color ACCENT_BLACK = new Color( 80, 200, 120);
    private static final Color ACCENT_WHITE = new Color(200, 160,  80);

    private static final int CELL    = 80;
    private static final int BOARD_W = CELL * Board.SIZE;

    // ── State ─────────────────────────────────────────────────────────────────
    private Board board;
    private final Game game;
    private final Set<String> highlights = new HashSet<>();
    private int selectedRow = -1;
    private int selectedCol = -1;

    // ── Swing components ──────────────────────────────────────────────────────
    private final BoardPanel  boardPanel;
    private final JLabel      statusLabel;
    private final JLabel      timerLabel;
    private final JLabel      blackScoreLabel;
    private final JLabel      whiteScoreLabel;
    private final JLabel      blackPiecesLabel;
    private final JLabel      whitePiecesLabel;
    private final JTextArea   historyArea;

    public CheckersGUI(Game game) {
        super("Checkers");
        this.game = game;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // ── Status bar (top) ─────────────────────────────────────────────────
        statusLabel = new JLabel("Starting…", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(PANEL_BG);
        statusLabel.setForeground(PANEL_FG);
        statusLabel.setBorder(new EmptyBorder(10, 0, 10, 0));

        // ── Board panel (centre) ─────────────────────────────────────────────
        boardPanel = new BoardPanel();
        boardPanel.setPreferredSize(new Dimension(BOARD_W, BOARD_W));
        boardPanel.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                game.handleClick(e.getY() / CELL, e.getX() / CELL);
            }
        });

        // ── Side panel (right) ───────────────────────────────────────────────
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBackground(PANEL_BG);
        sidePanel.setBorder(new EmptyBorder(14, 14, 14, 14));
        sidePanel.setPreferredSize(new Dimension(220, BOARD_W));

        // Timer
        timerLabel = sideLabel("⏱  00:00", 18, Font.BOLD, PANEL_FG);
        sidePanel.add(timerLabel);
        sidePanel.add(vGap(14));

        // Divider
        sidePanel.add(divider());
        sidePanel.add(vGap(10));

        // Scores heading
        sidePanel.add(sideLabel("CAPTURES", 11, Font.PLAIN, new Color(140,140,140)));
        sidePanel.add(vGap(8));

        // Black score
        JPanel bRow = new JPanel(new BorderLayout());
        bRow.setBackground(PANEL_BG);
        blackScoreLabel = sideLabel("● Player 1 (black)", 13, Font.BOLD, ACCENT_BLACK);
        blackPiecesLabel = sideLabel("0", 22, Font.BOLD, ACCENT_BLACK);
        bRow.add(blackScoreLabel,  BorderLayout.WEST);
        bRow.add(blackPiecesLabel, BorderLayout.EAST);
        sidePanel.add(bRow);
        sidePanel.add(vGap(6));

        // White score
        JPanel wRow = new JPanel(new BorderLayout());
        wRow.setBackground(PANEL_BG);
        whiteScoreLabel = sideLabel("○ Player 2 (white)", 13, Font.BOLD, ACCENT_WHITE);
        whitePiecesLabel = sideLabel("0", 22, Font.BOLD, ACCENT_WHITE);
        wRow.add(whiteScoreLabel,  BorderLayout.WEST);
        wRow.add(whitePiecesLabel, BorderLayout.EAST);
        sidePanel.add(wRow);
        sidePanel.add(vGap(10));
        sidePanel.add(divider());
        sidePanel.add(vGap(10));

        // Move history
        sidePanel.add(sideLabel("MOVE HISTORY", 11, Font.PLAIN, new Color(140,140,140)));
        sidePanel.add(vGap(6));
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        historyArea.setBackground(new Color(28, 28, 28));
        historyArea.setForeground(new Color(180, 180, 180));
        historyArea.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 70)));
        scroll.setMaximumSize(new Dimension(200, 280));
        scroll.setPreferredSize(new Dimension(200, 280));
        sidePanel.add(scroll);
        sidePanel.add(vGap(12));
        sidePanel.add(divider());
        sidePanel.add(vGap(10));

        // Restart button
        JButton restartBtn = new JButton("↺  New Game");
        restartBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        restartBtn.setBackground(new Color(70, 130, 90));
        restartBtn.setForeground(Color.WHITE);
        restartBtn.setFocusPainted(false);
        restartBtn.setBorder(new EmptyBorder(8, 14, 8, 14));
        restartBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        restartBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        restartBtn.addActionListener(e -> game.restart());
        sidePanel.add(restartBtn);
        sidePanel.add(vGap(8));

        // Sound toggle
        JToggleButton soundBtn = new JToggleButton("🔊  Sound: ON", true);
        soundBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        soundBtn.setBackground(new Color(55, 55, 55));
        soundBtn.setForeground(PANEL_FG);
        soundBtn.setFocusPainted(false);
        soundBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        soundBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        soundBtn.addActionListener(e -> {
            boolean on = soundBtn.isSelected();
            SoundPlayer.setEnabled(on);
            soundBtn.setText(on ? "🔊  Sound: ON" : "🔇  Sound: OFF");
        });
        sidePanel.add(soundBtn);

        // ── Root layout ──────────────────────────────────────────────────────
        JPanel root = new JPanel(new BorderLayout());
        root.add(statusLabel, BorderLayout.NORTH);
        root.add(boardPanel,  BorderLayout.CENTER);
        root.add(sidePanel,   BorderLayout.EAST);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── GameView ──────────────────────────────────────────────────────────────

    @Override public void render(Board board) {
        this.board = board;
        boardPanel.repaint();
    }

    @Override public void showMessage(String msg) {
        statusLabel.setText(msg);
    }

    @Override public void highlightSquares(int[][] squares) {
        highlights.clear();
        for (int[] sq : squares) highlights.add(sq[0] + "," + sq[1]);
        boardPanel.repaint();
    }

    @Override public void clearHighlights() {
        highlights.clear();
        selectedRow = -1;
        selectedCol = -1;
        boardPanel.repaint();
    }

    // ── Called by Game ────────────────────────────────────────────────────────

    public void setSelected(int row, int col) {
        selectedRow = row;
        selectedCol = col;
    }

    public void updateTimer(int seconds) {
        timerLabel.setText("⏱  " + TurnTimer.format(seconds));
    }

    public void updateScores(GameState gs) {
        blackPiecesLabel.setText(String.valueOf(gs.getBlackCaptured()));
        whitePiecesLabel.setText(String.valueOf(gs.getWhiteCaptured()));
    }

    public void updateHistory(GameState gs) {
        List<String> lines = gs.getHistoryNewestFirst();
        StringBuilder sb = new StringBuilder();
        for (String line : lines) sb.append(line).append("\n");
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(0);
    }

    // ── Board painting ────────────────────────────────────────────────────────

    private class BoardPanel extends JPanel {

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (board == null) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            for (int r = 0; r < Board.SIZE; r++) {
                for (int c = 0; c < Board.SIZE; c++) {
                    drawSquare(g2, r, c);
                    Piece p = board.getPiece(r, c);
                    if (p != null) drawPiece(g2, r, c, p);
                }
            }
            drawCoordinates(g2);
        }

        private void drawSquare(Graphics2D g2, int r, int c) {
            g2.setColor((r + c) % 2 == 1 ? DARK_SQ : LIGHT_SQ);
            g2.fillRect(c * CELL, r * CELL, CELL, CELL);

            if (r == selectedRow && c == selectedCol) {
                g2.setColor(HL_SEL);
                g2.fillRect(c * CELL, r * CELL, CELL, CELL);
            }
            if (highlights.contains(r + "," + c)) {
                g2.setColor(HL_MOVE);
                g2.fillRect(c * CELL, r * CELL, CELL, CELL);
                g2.setColor(new Color(0, 120, 60, 200));
                int dot = 16;
                g2.fillOval(c * CELL + (CELL - dot) / 2,
                            r * CELL + (CELL - dot) / 2, dot, dot);
            }
        }

        private void drawPiece(Graphics2D g2, int r, int c, Piece p) {
            int margin = 10;
            int x = c * CELL + margin, y = r * CELL + margin;
            int size = CELL - margin * 2;

            g2.setColor(new Color(0, 0, 0, 60));
            g2.fillOval(x + 3, y + 3, size, size);

            g2.setColor(p.getColor().equals("black") ? BLACK_PIECE : WHITE_PIECE);
            g2.fillOval(x, y, size, size);

            // Inner ring for depth
            g2.setColor(p.getColor().equals("black")
                    ? new Color(70, 70, 70) : new Color(200, 200, 200));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(x + 6, y + 6, size - 12, size - 12);

            g2.setColor(PIECE_BORDER);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x, y, size, size);

            if (p.isKing()) {
                g2.setColor(KING_CROWN);
                g2.setFont(new Font("SansSerif", Font.BOLD, 22));
                FontMetrics fm = g2.getFontMetrics();
                String crown = "♛";
                g2.drawString(crown,
                        c * CELL + (CELL - fm.stringWidth(crown)) / 2,
                        r * CELL + (CELL + fm.getAscent() - fm.getDescent()) / 2);
            }
        }

        /** Draw a–h column letters and 1–8 row numbers around the board. */
        private void drawCoordinates(Graphics2D g2) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(new Color(120, 80, 40));
            for (int i = 0; i < Board.SIZE; i++) {
                // Column letters (bottom edge)
                String col = String.valueOf((char)('a' + i));
                g2.drawString(col, i * CELL + CELL / 2 - 3, BOARD_W - 3);
                // Row numbers (left edge)
                String row = String.valueOf(8 - i);
                g2.drawString(row, 3, i * CELL + 13);
            }
        }
    }

    // ── Layout helpers ────────────────────────────────────────────────────────

    private JLabel sideLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private Component vGap(int height) {
        return Box.createRigidArea(new Dimension(0, height));
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(70, 70, 70));
        sep.setMaximumSize(new Dimension(200, 1));
        return sep;
    }
}
