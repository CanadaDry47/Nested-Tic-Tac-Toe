package uttt.app;

import uttt.core.BoardStatus;
import uttt.core.Player;
import uttt.game.Game;
import uttt.game.GameFactory;
import uttt.player.HumanPlayerStrategy;
import uttt.player.MinimaxPlayerStrategy;
import uttt.player.PlayerStrategy;
import uttt.player.RandomPlayerStrategy;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42L;
        Scanner scanner = new Scanner(System.in);

        Map<Player, PlayerStrategy> players = new EnumMap<>(Player.class);
        players.put(Player.X, choosePlayer(scanner, Player.X, seed));
        players.put(Player.O, choosePlayer(scanner, Player.O, seed + 1));

        Game game = GameFactory.standard().newGame(new ConsoleGameListener());
        BoardRenderer renderer = new BoardRenderer();

        while (game.status() == BoardStatus.IN_PROGRESS) {
            System.out.println(renderer.render(game.getBoard()));
            game.play(players.get(game.currentPlayer()).chooseMove(game));
        }
        System.out.println(renderer.render(game.getBoard()));
    }

    private static PlayerStrategy choosePlayer(
            Scanner scanner, Player player, long seed) {
        while (true) {
            System.out.printf(
                    "Choose player %s: 1) Random  2) AI  3) Human%n> ",
                    player);

            switch (scanner.nextLine().trim()) {
                case "1":
                    return new RandomPlayerStrategy(new Random(seed));
                case "2":
                    return new MinimaxPlayerStrategy();
                case "3":
                    return new HumanPlayerStrategy(scanner);
                default:
                    System.out.println("Enter 1, 2, or 3.");
            }
        }
    }
}