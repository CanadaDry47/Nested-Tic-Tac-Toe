package uttt.player;

import uttt.core.Move;
import uttt.core.Player;
import uttt.core.Position;
import uttt.game.GameState;

import java.util.ArrayList;
import java.util.List;

public class MinimaxPlayerStrategy implements PlayerStrategy {
    private static final char EMPTY = '.';
    private static final char DRAW = '#';
    private static final int WIN_SCORE = 100_000;

    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private final int depth;

    public MinimaxPlayerStrategy() {
        this(4);
    }

    public MinimaxPlayerStrategy(int depth) {
        if (depth < 1) {
            throw new IllegalArgumentException("Depth must be at least 1");
        }
        this.depth = depth;
    }

    @Override
    public Move chooseMove(GameState game) {
        SearchState state = SearchState.from(game);
        char ai = symbol(game.currentPlayer());
        List<Move> moves = state.legalMoves();

        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal moves available");
        }

        Move bestMove = moves.get(0);
        int bestScore = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;

        for (Move move : moves) {
            int score = search(state.play(move), depth - 1, alpha,
                    Integer.MAX_VALUE, ai);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
            alpha = Math.max(alpha, bestScore);
        }
        return bestMove;
    }

    private int search(SearchState state, int remainingDepth,
                       int alpha, int beta, char ai) {
        if (state.metaWinner != EMPTY) {
            return state.metaWinner == ai
                    ? WIN_SCORE + remainingDepth
                    : -WIN_SCORE - remainingDepth;
        }
        if (state.isDraw()) return 0;
        if (remainingDepth == 0) return evaluate(state, ai);

        List<Move> moves = state.legalMoves();
        if (state.currentPlayer == ai) {
            int best = Integer.MIN_VALUE;
            for (Move move : moves) {
                best = Math.max(best, search(state.play(move),
                        remainingDepth - 1, alpha, beta, ai));
                alpha = Math.max(alpha, best);
                if (alpha >= beta) break;
            }
            return best;
        }

        int best = Integer.MAX_VALUE;
        for (Move move : moves) {
            best = Math.min(best, search(state.play(move),
                    remainingDepth - 1, alpha, beta, ai));
            beta = Math.min(beta, best);
            if (alpha >= beta) break;
        }
        return best;
    }

    private int evaluate(SearchState state, char ai) {
        char opponent = other(ai);
        int score = potential(state.boards, ai, 100)
                - potential(state.boards, opponent, 100);

        for (int board = 0; board < 9; board++) {
            if (state.boards[board] != EMPTY) continue;

            char[] cells = new char[9];
            System.arraycopy(state.cells, board * 9, cells, 0, 9);
            score += potential(cells, ai, 6) - potential(cells, opponent, 6);
        }
        return score;
    }

    private static int potential(char[] positions, char player, int twoMarkValue) {
        char opponent = other(player);
        int score = 0;

        for (int[] line : LINES) {
            int own = 0;
            boolean blocked = false;

            for (int index : line) {
                if (positions[index] == player) own++;
                if (positions[index] == opponent || positions[index] == DRAW) {
                    blocked = true;
                }
            }

            if (!blocked) {
                if (own == 2) score += twoMarkValue;
                else if (own == 1) score += 1;
            }
        }
        return score;
    }

    private static char winner(char[] positions) {
        for (int[] line : LINES) {
            char mark = positions[line[0]];
            if (mark != EMPTY && mark != DRAW
                    && mark == positions[line[1]]
                    && mark == positions[line[2]]) {
                return mark;
            }
        }
        return EMPTY;
    }

    private static boolean isFull(char[] positions) {
        for (char value : positions) {
            if (value == EMPTY) return false;
        }
        return true;
    }

    private static char symbol(Player player) {
        return player == Player.X ? 'X' : 'O';
    }

    private static char other(char player) {
        return player == 'X' ? 'O' : 'X';
    }

    private static final class SearchState {
        private final char[] cells;  // 81 cell marks, grouped by small board
        private final char[] boards; // X, O, ., or drawn
        private final char currentPlayer;
        private final int nextBoard;
        private final char metaWinner;

        private SearchState(char[] cells, char[] boards, char currentPlayer,
                            int nextBoard, char metaWinner) {
            this.cells = cells;
            this.boards = boards;
            this.currentPlayer = currentPlayer;
            this.nextBoard = nextBoard;
            this.metaWinner = metaWinner;
        }

        static SearchState from(GameState game) {
            char[] cells = new char[81];
            char[] boards = new char[9];

            for (int board = 0; board < 9; board++) {
                char[] smallCells = new char[9];
                Position boardPosition = Position.fromIndex(board);

                for (int cell = 0; cell < 9; cell++) {
                    char mark = game.cellOwner(boardPosition, Position.fromIndex(cell))
                            .map(MinimaxPlayerStrategy::symbol)
                            .orElse(EMPTY);
                    cells[board * 9 + cell] = mark;
                    smallCells[cell] = mark;
                }

                char boardWinner = winner(smallCells);
                boards[board] = boardWinner != EMPTY
                        ? boardWinner
                        : isFull(smallCells) ? DRAW : EMPTY;
            }

            int nextBoard = game.lastMove()
                    .map(move -> move.cell().index())
                    .orElse(-1);

            return new SearchState(cells, boards,
                    symbol(game.currentPlayer()), nextBoard, winner(boards));
        }

        List<Move> legalMoves() {
            List<Move> moves = new ArrayList<>();
            if (metaWinner != EMPTY || isDraw()) return moves;

            if (nextBoard >= 0 && boards[nextBoard] == EMPTY) {
                addMoves(moves, nextBoard);
            } else {
                for (int board = 0; board < 9; board++) {
                    if (boards[board] == EMPTY) addMoves(moves, board);
                }
            }
            return moves;
        }

        private void addMoves(List<Move> moves, int board) {
            for (int cell = 0; cell < 9; cell++) {
                if (cells[board * 9 + cell] == EMPTY) {
                    moves.add(new Move(Position.fromIndex(board),
                            Position.fromIndex(cell)));
                }
            }
        }

        SearchState play(Move move) {
            char[] nextCells = cells.clone();
            char[] nextBoards = boards.clone();
            int board = move.board().index();
            int cell = move.cell().index();

            nextCells[board * 9 + cell] = currentPlayer;

            char[] smallCells = new char[9];
            System.arraycopy(nextCells, board * 9, smallCells, 0, 9);
            char boardWinner = winner(smallCells);
            nextBoards[board] = boardWinner != EMPTY
                    ? boardWinner
                    : isFull(smallCells) ? DRAW : EMPTY;

            return new SearchState(nextCells, nextBoards, other(currentPlayer),
                    cell, winner(nextBoards));
        }

        boolean isDraw() {
            if (metaWinner != EMPTY) return false;
            for (char board : boards) {
                if (board == EMPTY) return false;
            }
            return true;
        }
    }
}