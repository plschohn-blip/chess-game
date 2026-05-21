# Chess (AI - Generated ReadME)

Source repository: [github.com/plschohn-blip/chess-game](https://github.com/plschohn-blip/chess-game).

Swing chess UI on top of a shared board/move engine. The Gradle application entry point is `org.self.chess.Game`, which forwards to the UI so you have one place to configure `main` for `run` and the fat JAR.

## Requirements

- **JDK** 17 or newer (Gradle 8 runs on modern Java; use your IDE or `java -version` to confirm).
- Network the first time you build so Gradle can resolve dependencies.

## Run the game (GUI)

From the project root:

```bash
./gradlew run
```

This starts `Game.main` → `ChessUI` on the AWT event thread. Play by clicking a square to select a piece, then a destination square.

Override the main class if needed:

```bash
./gradlew run -PmainClass=org.self.chess.jframe.ChessUI
```

## Run tests (CLI)

```bash
./gradlew test
```

Tests live under `src/test/java/org/self/chess/`. They exercise the board (moves, check, mate helpers, castling-related state, parser fixtures, pieces, positions, and `Game` / `GameResult` helpers). The terminal is only used here for automated checks, not for playing a full game.

## Build a runnable “fat” JAR

```bash
./gradlew fatJar
```

Then:

```bash
java -jar build/libs/Chess-all.jar
```

(`Main-Class` defaults to `org.self.chess.Game`, same as `application.mainClass`.)

## How the code is organized

| Piece | Role |
|--------|------|
| `Board` / `StandardSizeBoard` | Grid, legal moves, check / checkmate / stalemate helpers, castling and en passant state, `movePiece`, copying for “would this leave my king in check?” |
| `Piece`, `PieceType`, `Color` | Piece model; `Color.Low` / `Color.High` are the two sides (the UI labels Low as “White” first). |
| `Position` | Square coordinates (`fromBoardCoordinate`, zero-based indices). |
| `BoardParser` | Builds a `StandardSizeBoard` from multiline ASCII (`parseString` / `Reader`). |
| `Game` | Holds turn and `GameResult` types for end-of-game messaging; `main` launches the Swing app. |
| `jframe.ChessUI` | Swing board, click-to-move, status line, new game / exit. |
| `PieceFormatter` / `TerminalPieceFormatter` / `IPieceFormatter` | Unicode vs terminal text rendering for `Board.toString(...)`. |
| `ChessPiece` | Small Unicode map used by older UI ideas; kept for the formatter-style path. |
| `ChessBoard` | Deprecated placeholder; use `Board` / `StandardSizeBoard` instead. |

Logging uses Log4j2 (`log4j2.properties` under `src/main/resources` when present).

## Troubleshooting

- **Headless / CI:** Swing needs a display; tests do not start the UI except where they only construct logic types.
- **Wrong Java:** If `run` fails to compile, point `JAVA_HOME` at JDK 17+ and retry.
