package uttt.player;

import uttt.core.Move;
import uttt.core.Position;
import uttt.game.GameState;

import java.util.Scanner;

public class HumanPlayerStrategy implements PlayerStrategy {
    private final Scanner scanner;

    public HumanPlayerStrategy(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public Move chooseMove(GameState state) {
        while (true) {
            System.out.print("Choose a square on the board (A1-I9): ");
            Move move = parseMove(scanner.nextLine());

            if (move != null && state.legalMoves().contains(move)) {
                return move;
            }

            System.out.println("That square isn't available. Choose an empty square in the allowed area.");
        }
    }

    private Move parseMove(String input) {
        String value = input.trim().toUpperCase();

        if (!value.matches("[A-I][1-9]")) {
            return null;
        }

        int col = value.charAt(0) - 'A';
        int row = value.charAt(1) - '1';

        Position board = new Position(row / 3, col / 3);
        Position cell = new Position(row % 3, col % 3);
        return new Move(board, cell);
    }
}