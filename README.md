# Ultimate Tic-Tac-Toe

## Authors: Grayson, Palacios



Ultimate Tic-Tac-Toe is a Java 17 application for playing nested tic-tac-toe. Win a small board to claim its square on the large board. The cell you play in sends your opponent to the matching small board; if that board is already resolved, they may choose any open board.

## Features

- Swing interface with clickable, coordinate-labeled squares.
- Choose Human, Random Bot, or Minimax AI for each player.
- Choose player colors; Minimax players can choose a search depth.
- Console interface with the same player types.
- Standard and free-choice next-board rules.
- Tests for model behavior and player matchups.

## Requirements

- Java 17 or newer.
- Maven for running the JUnit test suite. Maven is not needed to launch the app if you compile with `javac`.

## Run the Swing application

From the project root, compile with Maven and launch the GUI:

```bash
mvn clean compile
java -cp target/classes uttt.app.SwingGameApp
```

In IntelliJ IDEA, you can also run `uttt.app.SwingGameApp` directly.

At startup, choose a player type and color for X and O. If you select Minimax AI, choose its search depth. Human players click highlighted squares; coordinates run from A1 to I9.

## Run the console application

Compile with Maven, then start the console version:

```bash
mvn clean compile
java -cp target/classes uttt.app.Main
```

You can supply a number to seed the Random Bot, for example:

```bash
java -cp target/classes uttt.app.Main 42
```

For human turns, enter a coordinate from A1 to I9. The console menu asks you to choose Random, AI, or Human for each player.

### Run without Maven

The application has no third-party runtime dependencies, so you can compile its main sources directly:

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out uttt.app.SwingGameApp
```

Use `uttt.app.Main` instead of `uttt.app.SwingGameApp` to launch the console version.

## Run the tests

From the project root:

```bash
mvn test
```

`PlayerMatchupTest` runs 80 games for each matchup: Random Bot vs Random Bot, Random Bot vs Minimax AI, and Minimax depth 3 vs depth 5. The other test classes cover board rules, move validation, winner detection, game events, and seeded random play.

## Architecture

| Package | Main responsibilities |
|---|---|
| `uttt.core` | Players, coordinates, moves, cells, small boards, and the meta-board |
| `uttt.rules` | Win detection and next-board rules |
| `uttt.game` | Game state, legal moves, turn flow, events, and game creation |
| `uttt.player` | Human, random, and minimax move strategies |
| `uttt.app` | Swing and console interfaces, board rendering, and app setup |

## Design patterns

- **Composite:** `Claimable`, `Cell`, `SmallBoard`, and `MetaBoard` model the nested boards through a shared component interface.
- **Strategy:** `WinStrategy`, `NextBoardRule`, and `PlayerStrategy` let the game switch win rules, board-routing rules, and player behavior.
- **Observer:** `GameListener` reports moves and game events to the console and Swing interface.
- **Factory:** `GameFactory` creates the board hierarchy and wires in the selected rules.

Dependencies are passed through constructors. The application entry points assemble the game, strategies, and listeners.

## Test coverage

<img src="Coverage.png" alt="Test coverage report" width="500">

## Minimax result

This was my hard-fought win against the depth 4 Minimax AI.

<img src="WinAgainstDepth4Minimax.png" alt="Minimax win against depth 4" width="500">