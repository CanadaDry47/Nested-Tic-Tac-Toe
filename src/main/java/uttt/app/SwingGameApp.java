package uttt.app;

import uttt.core.BoardStatus;
import uttt.core.Move;
import uttt.core.Player;
import uttt.core.Position;
import uttt.game.Game;
import uttt.game.GameFactory;
import uttt.game.GameListener;
import uttt.player.MinimaxPlayerStrategy;
import uttt.player.PlayerStrategy;
import uttt.player.RandomPlayerStrategy;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class SwingGameApp {
    private static final String HUMAN = "Human";
    private static final String RANDOM = "Random bot";
    private static final String MINIMAX = "Minimax AI";

    private final JFrame frame = new JFrame("Ultimate Tic-Tac-Toe");
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton[][] squares = new JButton[9][9];

    private final Map<Player, PlayerStrategy> strategies;
    private final Map<Player, Color> playerColors;
    private final Set<Player> humanPlayers;
    private final Game game;

    private boolean aiThinking;

    private SwingGameApp(
            Map<Player, PlayerStrategy> strategies,
            Map<Player, Color> playerColors,
            Set<Player> humanPlayers) {
        this.strategies = strategies;
        this.playerColors = playerColors;
        this.humanPlayers = humanPlayers;

        game = GameFactory.standard().newGame(new GameListener() {
            @Override
            public void onMovePlayed(Move move, Player player) {
                SwingUtilities.invokeLater(SwingGameApp.this::refreshBoard);
            }
        });

        buildWindow();
        refreshBoard();
        startAiTurnIfNeeded();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PlayerSetup xSetup = choosePlayer(Player.X);
            if (xSetup == null) return;

            PlayerSetup oSetup = choosePlayer(Player.O);
            if (oSetup == null) return;

            Map<Player, PlayerStrategy> strategies =
                    new EnumMap<>(Player.class);
            Map<Player, Color> colors =
                    new EnumMap<>(Player.class);
            Set<Player> humanPlayers =
                    EnumSet.noneOf(Player.class);

            configurePlayer(
                    Player.X, xSetup, strategies, colors, humanPlayers);
            configurePlayer(
                    Player.O, oSetup, strategies, colors, humanPlayers);

            new SwingGameApp(strategies, colors, humanPlayers);
        });
    }

    private static PlayerSetup choosePlayer(Player player) {
        String[] types = {HUMAN, RANDOM, MINIMAX};
        String[] colorNames = {
                "Blue", "Red", "Pink", "Green", "Purple", "Orange"
        };
        Integer[] depths = {2, 3, 4, 5};

        JComboBox<String> typeDropdown = new JComboBox<>(types);
        JComboBox<String> colorDropdown = new JComboBox<>(colorNames);
        JComboBox<Integer> depthDropdown = new JComboBox<>(depths);

        typeDropdown.setSelectedItem(HUMAN);
        colorDropdown.setSelectedItem(player == Player.X ? "Blue" : "Red");
        depthDropdown.setSelectedItem(4);
        depthDropdown.setEnabled(false);

        typeDropdown.addActionListener(event ->
                depthDropdown.setEnabled(
                        MINIMAX.equals(typeDropdown.getSelectedItem())));

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Player type:"));
        panel.add(typeDropdown);
        panel.add(new JLabel("Player color:"));
        panel.add(colorDropdown);
        panel.add(new JLabel("AI search depth:"));
        panel.add(depthDropdown);

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Choose Player " + player,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return null;

        String type = (String) typeDropdown.getSelectedItem();
        String colorName = (String) colorDropdown.getSelectedItem();
        int depth = (Integer) depthDropdown.getSelectedItem();

        return new PlayerSetup(type, colorFromName(colorName), depth);
    }

    private static Color colorFromName(String name) {
        return switch (name) {
            case "Blue" -> new Color(30, 100, 220);
            case "Red" -> new Color(210, 55, 65);
            case "Pink" -> new Color(230, 70, 150);
            case "Green" -> new Color(20, 140, 80);
            case "Purple" -> new Color(125, 70, 180);
            case "Orange" -> new Color(220, 120, 20);
            default -> Color.BLACK;
        };
    }

    private static void configurePlayer(
            Player player,
            PlayerSetup setup,
            Map<Player, PlayerStrategy> strategies,
            Map<Player, Color> colors,
            Set<Player> humanPlayers) {
        colors.put(player, setup.color());

        switch (setup.type()) {
            case HUMAN -> humanPlayers.add(player);
            case RANDOM -> strategies.put(
                    player,
                    new RandomPlayerStrategy(
                            new Random(42L + player.ordinal())));
            case MINIMAX -> strategies.put(
                    player, new MinimaxPlayerStrategy(setup.depth()));
            default -> throw new IllegalArgumentException(
                    "Unknown player type: " + setup.type());
        }
    }

    private void buildWindow() {
        JPanel metaBoard = new JPanel(new GridLayout(3, 3, 10, 10));
        metaBoard.setBackground(new Color(45, 52, 64));
        metaBoard.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));
        metaBoard.setPreferredSize(new Dimension(850, 760));

        for (int boardRow = 0; boardRow < 3; boardRow++) {
            for (int boardCol = 0; boardCol < 3; boardCol++) {
                JPanel smallBoard = new JPanel(new GridLayout(3, 3, 2, 2));
                smallBoard.setBackground(new Color(45, 52, 64));

                String boardName = ""
                        + (char) ('A' + boardCol * 3)
                        + (boardRow * 3 + 1);

                smallBoard.setBorder(BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(
                                new Color(45, 52, 64), 3),
                        "Board " + boardName,
                        TitledBorder.CENTER,
                        TitledBorder.TOP,
                        new Font(Font.SANS_SERIF, Font.BOLD, 13),
                        new Color(40, 48, 60)));

                for (int cellRow = 0; cellRow < 3; cellRow++) {
                    for (int cellCol = 0; cellCol < 3; cellCol++) {
                        int row = boardRow * 3 + cellRow;
                        int col = boardCol * 3 + cellCol;

                        JButton button = new JButton();
                        button.setFont(
                                new Font(Font.SANS_SERIF, Font.BOLD, 18));
                        button.setFocusPainted(false);
                        button.setOpaque(true);
                        button.setContentAreaFilled(true);
                        button.setBackground(baseSquareColor(row, col));
                        button.addActionListener(
                                event -> playHumanMove(row, col));

                        squares[row][col] = button;
                        smallBoard.add(button);
                    }
                }
                metaBoard.add(smallBoard);
            }
        }

        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        statusLabel.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 4, 12));

        frame.setLayout(new BorderLayout());
        frame.add(statusLabel, BorderLayout.NORTH);
        frame.add(metaBoard, BorderLayout.CENTER);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void refreshBoard() {
        Set<Move> legalMoves = new HashSet<>(game.legalMoves());
        Player current = game.currentPlayer();
        boolean humanTurn = humanPlayers.contains(current);

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                Position boardPosition =
                        new Position(row / 3, col / 3);
                Position cellPosition =
                        new Position(row % 3, col % 3);
                Move move = new Move(boardPosition, cellPosition);

                String coordinate =
                        "" + (char) ('A' + col) + (row + 1);

                String mark = game.getBoard()
                        .get(boardPosition)
                        .get(cellPosition)
                        .getWinner()
                        .map(Enum::name)
                        .orElse(" ");

                String markColor = mark.equals(" ")
                        ? "#777777"
                        : colorHex(playerColors.get(
                        mark.equals("X") ? Player.X : Player.O));

                squares[row][col].setText(
                        "<html><center>"
                                + "<font color='#667085' size='2'>"
                                + coordinate
                                + "</font><br>"
                                + "<font color='" + markColor + "' size='5'>"
                                + "<b>" + mark + "</b>"
                                + "</font></center></html>");

                boolean canPlay = humanTurn
                        && !aiThinking
                        && legalMoves.contains(move);

                Color background = baseSquareColor(row, col);
                Player boardWinner = game.getBoard()
                        .get(boardPosition)
                        .getWinner()
                        .orElse(null);

                if (boardWinner != null) {
                    background = blend(
                            background, playerColors.get(boardWinner), 0.18);
                } else if (canPlay) {
                    background = new Color(210, 245, 218);
                }

                // Leave buttons enabled so Swing preserves the selected mark colors.
                // playHumanMove ignores unavailable squares.
                squares[row][col].setEnabled(true);
                squares[row][col].setBackground(background);
            }
        }

        if (game.status() == BoardStatus.WON) {
            Player winner = game.winner().orElseThrow();
            statusLabel.setText(winner + " wins!");
            statusLabel.setForeground(playerColors.get(winner));
        } else if (game.status() == BoardStatus.DRAW) {
            statusLabel.setText("Game ended in a draw.");
            statusLabel.setForeground(Color.DARK_GRAY);
        } else if (aiThinking) {
            statusLabel.setText(current + " is thinking...");
            statusLabel.setForeground(playerColors.get(current));
        } else if (humanTurn) {
            statusLabel.setText(
                    current + "'s turn — click a highlighted square.");
            statusLabel.setForeground(playerColors.get(current));
        } else {
            statusLabel.setText(current + " (AI)'s turn.");
            statusLabel.setForeground(playerColors.get(current));
        }
    }

    private void playHumanMove(int row, int col) {
        if (game.status() != BoardStatus.IN_PROGRESS
                || !humanPlayers.contains(game.currentPlayer())
                || aiThinking) {
            return;
        }

        Move move = new Move(
                new Position(row / 3, col / 3),
                new Position(row % 3, col % 3));

        if (game.legalMoves().contains(move)) {
            game.play(move);
            refreshBoard();
            startAiTurnIfNeeded();
        }
    }

    private void startAiTurnIfNeeded() {
        if (game.status() != BoardStatus.IN_PROGRESS || aiThinking) return;

        Player current = game.currentPlayer();
        if (humanPlayers.contains(current)) return;

        PlayerStrategy strategy = strategies.get(current);
        aiThinking = true;
        refreshBoard();

        new SwingWorker<Move, Void>() {
            @Override
            protected Move doInBackground() {
                return strategy.chooseMove(game);
            }

            @Override
            protected void done() {
                boolean movePlayed = false;

                try {
                    game.play(get());
                    movePlayed = true;
                } catch (Exception exception) {
                    JOptionPane.showMessageDialog(
                            frame,
                            "The AI could not make a move: "
                                    + exception.getMessage(),
                            "Game error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    aiThinking = false;
                    refreshBoard();
                }

                if (movePlayed) {
                    startAiTurnIfNeeded();
                }
            }
        }.execute();
    }

    private static Color baseSquareColor(int row, int col) {
        return (row % 3 + col % 3) % 2 == 0
                ? Color.WHITE
                : new Color(238, 242, 247);
    }

    private static Color blend(Color base, Color tint, double amount) {
        return new Color(
                (int) (base.getRed() * (1 - amount)
                        + tint.getRed() * amount),
                (int) (base.getGreen() * (1 - amount)
                        + tint.getGreen() * amount),
                (int) (base.getBlue() * (1 - amount)
                        + tint.getBlue() * amount));
    }

    private static String colorHex(Color color) {
        return String.format("#%02X%02X%02X",
                color.getRed(), color.getGreen(), color.getBlue());
    }

    private record PlayerSetup(String type, Color color, int depth) { }
}