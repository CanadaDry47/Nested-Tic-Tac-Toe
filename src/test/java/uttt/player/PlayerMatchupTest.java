package uttt.player;

import org.junit.jupiter.api.Test;
import uttt.core.BoardStatus;
import uttt.core.Move;
import uttt.core.Player;
import uttt.game.Game;
import uttt.game.GameFactory;

import java.util.Optional;
import java.util.Random;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.*;

class PlayerMatchupTest {
    private static final int GAMES_PER_MATCHUP = 80;

    @Test
    void randomBotVsRandomBot() {
        runSeries(
                "Random bot vs Random bot",
                "Random bot 1",
                "Random bot 2",
                seed -> new RandomPlayerStrategy(new Random(seed)),
                seed -> new RandomPlayerStrategy(new Random(seed + 1_000)));
    }

    @Test
    void randomBotVsMinimaxAi() {
        runSeries(
                "Random bot vs Minimax AI",
                "Random bot",
                "Minimax AI",
                seed -> new RandomPlayerStrategy(new Random(seed)),
                seed -> new MinimaxPlayerStrategy());
    }

    @Test
    void minimaxDepth3VsMinimaxDepth5() {
        runSeries(
                "Minimax depth 3 vs depth 5",
                "Minimax depth 3",
                "Minimax depth 5",
                seed -> new MinimaxPlayerStrategy(3),
                seed -> new MinimaxPlayerStrategy(5));
    }

    private void runSeries(
            String matchup,
            String firstPlayerName,
            String secondPlayerName,
            IntFunction<PlayerStrategy> firstStrategy,
            IntFunction<PlayerStrategy> secondStrategy) {

        int firstWins = 0;
        int secondWins = 0;
        int draws = 0;

        for (int seed = 0; seed < GAMES_PER_MATCHUP; seed++) {
            Optional<Player> winner = playFullGame(
                    firstStrategy.apply(seed),
                    secondStrategy.apply(seed));

            if (winner.isEmpty()) {
                draws++;
            } else if (winner.get() == Player.X) {
                firstWins++;
            } else {
                secondWins++;
            }
        }

        System.out.printf(
                "%s — %d games: %s wins %d (%.0f%%), "
                        + "%s wins %d (%.0f%%), draws %d (%.0f%%)%n",
                matchup,
                GAMES_PER_MATCHUP,
                firstPlayerName, firstWins, percentage(firstWins),
                secondPlayerName, secondWins, percentage(secondWins),
                draws, percentage(draws));
    }

    private Optional<Player> playFullGame(
            PlayerStrategy first, PlayerStrategy second) {
        Game game = GameFactory.standard().newGame();
        int movesPlayed = 0;

        while (game.status() == BoardStatus.IN_PROGRESS) {
            PlayerStrategy current =
                    game.currentPlayer() == Player.X ? first : second;
            Move move = current.chooseMove(game);

            assertTrue(game.legalMoves().contains(move),
                    () -> "Illegal move: " + move);

            game.play(move);
            assertTrue(++movesPlayed <= 81, "Game exceeded 81 moves");
        }

        assertTrue(movesPlayed > 0);
        return game.winner();
    }

    private double percentage(int count) {
        return count * 100.0 / GAMES_PER_MATCHUP;
    }
}