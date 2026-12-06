# COMP2042 Software Maintenance Coursework — Snake Game

## GitHub

- **Repository URL:** https://github.com/leechenci123-cmyk/COMP2042-Snake

---

## Compilation Instructions

### Prerequisites
- **JDK:** Java 21 or newer (this project is compiled with JDK 25, targeting release `21`).
- **Build Tool:** the Maven Wrapper (`mvnw` / `mvnw.cmd`) is bundled, so no separate Maven installation is required.
- **Core Dependencies (managed automatically by `pom.xml`):**
  - JavaFX `25.0.1` (`controls` / `fxml` / `graphics` / `media` / `base`)
  - JUnit Jupiter `5.11.4` (`test` scope only)
  - Maven plugins: Surefire `3.5.2`, Javadoc `3.11.2`, JavaFX `0.0.8`, Shade `3.6.0`

### Running from Command Line (Windows PowerShell)
```powershell
cd CW2026
# If JAVA_HOME is not configured globally, set it first, e.g.:
# $env:JAVA_HOME = "C:\Program Files\Java\jdk-25"

.\mvnw.cmd test             # 1. Compile and run all 55 JUnit 5 unit tests
.\mvnw.cmd javafx:run       # 2. Launch the Snake game
.\mvnw.cmd javadoc:javadoc  # 3. Generate HTML Javadoc (output in target/reports/apidocs)
.\mvnw.cmd clean package    # 4. Build an executable JAR (target/snake-javafx.jar)
```

### Running from Command Line (macOS / Linux)
```bash
cd CW2026
./mvnw test
./mvnw javafx:run
./mvnw javadoc:javadoc
```

### Running in IntelliJ IDEA
1. Open the `CW2026` directory as a Maven project (select `pom.xml`).
2. Choose **JDK 21+** in `File -> Project Structure -> Project SDK`.
3. Run `javafx:run` from the Maven tool window on the right (or run `com.comp2042.Main`).
4. Run the tests with the Maven `test` goal, or right-click `src/test/java` -> **Run 'All Tests'**.

> All images, FXML, CSS, fonts and sound files are loaded through relative classpath resources, with no hard-coded local file paths.

---

## Implemented and Working Properly

### 1. Bug Fixes (10 in total)
1. **No 180° reversal:** fixed the snake being able to turn straight back down with `DOWN` while moving up (later refactored into `Direction.isOpposite()` and `PlayerMovementStrategy`).
2. **Rainbow coin never spawned:** fixed the duplicated `ran == 1` check that made `RainbowCoin` unreachable (later moved into `CoinFactory`).
3. **Obstacles out of bounds, duplicated, or looping forever:** fixed the `x + 1` out-of-bounds x-coordinate and duplicate coordinates in `Obstacle.newObstacles()`, and added a `maxAttempts` guard so generation cannot hang when the board is nearly full.
4. **Timer leak when returning to the menu:** the JavaFX `Timeline` loop is now stopped on `ESCAPE` or when the game window closes, so it no longer keeps running in the background.
5. **Double scaling in fullscreen:** fixed `fullScale` being multiplied twice in fullscreen rendering, which misplaced the sprites.
6. **New game inheriting the old direction:** removed the `static` direction fields from `GameController`, so a new game started after returning to the main menu no longer keeps the previous game's heading.
7. **Coins spawning on the rival snake:** added `extraSnake` overloads to `Coin` and `CoinFactory`, so new coins avoid the living rival snake.
8. **Head overlapping on collision, and missed obstacles when wrapping:** rewrote `Snake.move()` to compute the next cell and apply the wrap-around modulo before checking collisions. On a fatal collision the snake now stays in place and calls `face()` to turn towards what it hit, instead of pushing its head into the body or obstacle.
9. **Countdowns not freezing while paused:** added an in-game clock `gameClockMillis` to `GameController` (advanced by `1000 / rate` ms per tick). When `P` pauses the `Timeline`, the 3-second boost and the 5-second rival respawn countdowns freeze with it.
10. **Removed the obsolete dual scoring:** once level target scores and the tail-shrinking boost were added, the original "fill the board to win" `score` / `maxScore` logic was obsolete, so it was removed and `Game.scorePoints` is now the single source of the score.

### 2. Architecture and Maintainability Refactoring
- **Clear layered package structure (MVC + domain sub-packages):**
  - `com.comp2042`: `Main`
  - `com.comp2042.controller`: `MainMenuController`, `SettingsController`, `GameController`
  - `com.comp2042.view`: `ViewManager`; sub-packages `view.game` (board rendering, HUD, sprites, geometry) and `view.audio` (sound)
  - `com.comp2042.model`: split by domain into `model.game`, `model.snake` and `model.coin`; `src/test/java` mirrors the same package structure
- **Model fully decoupled from JavaFX graphics:**
  - Previously `Snake`, `EnemySnake`, `Obstacle` and the `Coin` subclasses loaded JavaFX `Image` / `ColorAdjust` / `Color` objects directly in the model layer, so the model tests had to start the JavaFX graphics thread.
  - Now the model only expresses domain facts (`CoinType`, `Snake.isRival()`), and `view.game.SpriteRegistry` caches all images, the red rival tint and the obstacle colour in one place. `Platform.startup(...)` was removed from all 6 model test classes and they all still pass.
- **Splitting large classes (Single Responsibility Principle):**
  - `GameView` (551 -> 253 lines): HUD controls moved to `HudView`, the pure maths for segment angles and corners moved to `SnakeSegmentGeometry` (no JavaFX, so it is unit-tested directly), and image caching moved to `SpriteRegistry`.
  - `MainMenuController` (366 -> 167 lines): the settings panel moved to `SettingsPanel.fxml` (embedded with `fx:include`) and `SettingsController`.
  - `GameController` (565 -> 510 lines): the 2-player PvP rules (collisions, draws, scoring, winning at 200 points) moved to `model.game.PvpMatch`, which can be tested with plain unit tests.
- **Removed `instanceof` from the AI strategy:** `currentDirection` is now tracked in the parent class `Snake`, so `GreedyCoinStrategy` no longer needs `instanceof EnemySnake` and depends only on the `Snake` abstraction (with a regression test added to `EnemySnakeTest`).
- **Clean code and design patterns:**
  - Extracted magic numbers into constants, fixed the `initializeMainMenu()` spelling, deleted the unused font `kenvector_future.ttf` and dead code, and replaced the old `turnArray` with a stateless `drawSnake()`.
  - **Factory Pattern + Polymorphism (OCP):** `CoinFactory` creates all coins (with a controllable `roll` overload); the `Coin` subclasses implement `applyEffect()`, `getSpeedBonus()` and `getEffectLabel()` polymorphically.
  - **Strategy Pattern:** `MovementStrategy` decouples movement decisions, so `PlayerMovementStrategy` (Player 1 / PvP Player 2) and `GreedyCoinStrategy` (AI rival) are interchangeable.
  - **Singleton Pattern:** `SoundManager` manages sound playback and muting in one place, reusing the bundled `coinSound.wav` through `SoundEffect` pitch/volume presets.
- **Automated test coverage:** **13 test classes with 55 JUnit 5 unit tests**, all passing.

### 3. New Gameplay Features and Extensions
- **Two levels with progression, selectable from the main menu (`LevelConfig`, `LevelManager`):**
  - **Level 1 (Classic):** the classic board; reaching **50 points** shows a transition banner and advances to Level 2.
  - **Level 2 (Rival Arena):** a light-blue board with 4 symmetric fixed obstacles, 1.1x speed and an AI rival snake; reaching **200 points** wins the game.
  - The main menu can start Level 1 / Level 2 / PvP directly; the end-game overlay has **Restart** / **Main Menu** buttons, and `SPACE` restarts instantly.
- **Active speed boost (`SpeedBoost`):** pressing the boost key (default `SPACE`) costs **1 tail segment** and gives **2x speed for 3 seconds** (not available at length `<= 2` or while already boosting).
- **Level 2 AI rival snake (`EnemySnake`, `GreedyCoinStrategy`):** uses the original snake sprites tinted red, chases the nearest coin and avoids obstacles; the `enemyStepProgress` accumulator keeps its speed constant while the player boosts; on death it bursts into a line of coins and respawns safely after 5 seconds.
- **Sound effects and top status bar (`SoundManager`, `SoundEffect`, `HudView`):** 6 events use different pitches; `M` toggles mute, and the centred top status bar shows `BOOST!`, the power-up effect (`RAINBOW SPEED+` / `NO BORDER`) and `MUTED` as they apply.
- **Settings panel (`Difficulty`, `KeyBindings`, `SettingsController`):** supports **Easy / Normal / Hard** difficulty (controlling wrap-around, speed and AI dodge chance), **Arrows / WASD** presets, custom single-player key rebinding (with conflict and reserved-key protection), and a sound toggle.
- **Local 2-player PvP (`PvpMatch`):** reuses `EnemySnake` (both players start fairly at 2 segments) with a second `PlayerMovementStrategy`: **P1 (green) uses the arrow keys** and **P2 (red) uses WASD** (kept separate from the single-player rebinding to avoid conflicts). The first to **200 points**, or the last snake alive, wins; head-on collisions are detected as a draw.
- **Retro pixel font and card UI:** `ViewManager` explicitly registers the bundled `SFPixelate.ttf` and `SFPixelateShaded-Bold.ttf`, and the menus use a clean card layout.

---

## Implemented but Not Working Properly

All core features work, and **all 55/55 JUnit 5 tests pass** (the earlier "timers keep running while paused" issue has been fully fixed with `gameClockMillis`). One known **visual trade-off on the final frame** remains:

- **Small gap at the neck when turning into an obstacle, wall or snake (visual trade-off):**
  - When the snake is moving vertically, turns 90° and immediately hits an obstacle, wall or the rival beside it, the head is not allowed to enter the blocked cell (so the head never overlaps the obstacle or a body). That leaves two options:
    1. **The head keeps its old direction and dies facing straight ahead** -> the player cannot see that the turn caused the crash;
    2. **The head turns to face what it hit (current choice, `face()`)** -> the cause of death is obvious at a glance, but the segment right behind the head keeps its straight sprite instead of a corner sprite, so there is a small visible gap at the neck on the frozen final frame.
  - After weighing both, option 2 was kept, so the cause of death is clear and the head never overlaps anything.

---

## Features Not Implemented

- **No background music (BGM):** the project reuses only the original bundled `coinSound.wav` for 6 pitched sound effects and global mute, and adds no external music files, keeping the resources small and free of copyright risk.
- **`KeyBindings` not fully separated from JavaFX `KeyCode` (known design limitation):** `KeyBindings` stores JavaFX `KeyCode` values directly, so it is the only model class that still imports `javafx` (keyboard input value types only, no rendering). It could wrap its own key enum, but that would add extra mapping code, and the class already has full unit tests, so it was kept simple on purpose.

---

## New Java Classes

### Main Source Classes (`src/main/java/`, 19 classes)

| Class | Package | Responsibility |
|---|---|---|
| `Direction` | `com.comp2042.model.snake` | Direction enum: holds the `(dx, dy)` offsets, sprite rotation angles and the 180° opposite check. |
| `MovementStrategy` | `com.comp2042.model.snake` | Strategy Pattern interface: decides the snake's next direction on each tick. |
| `PlayerMovementStrategy` | `com.comp2042.model.snake` | Human movement strategy: no reversal plus one turn per tick (shared by P1 and PvP P2). |
| `GreedyCoinStrategy` | `com.comp2042.model.snake` | AI movement strategy: filters out dangerous cells and chases the nearest coin by Manhattan distance. |
| `EnemySnake` | `com.comp2042.model.snake` | `Snake` subclass used for the Level 2 rival and PvP P2: safe spawning, coin burst on death, 5-second respawn and `isRival()`. |
| `CoinFactory` | `com.comp2042.model.coin` | Factory class: creates normal and power-up coins by rule (with a controllable `roll` overload for testing). |
| `CoinType` | `com.comp2042.model.coin` | Coin type enum (`NORMAL` / `GOLD` / `RAINBOW` / `BLUE` / `SILVER`) that frees the model from JavaFX images. |
| `LevelConfig` | `com.comp2042.model.game` | Immutable level settings (number, name, target score, speed multiplier, rival on/off, background colour, fixed obstacles). |
| `LevelManager` | `com.comp2042.model.game` | Level state machine: manages Level 1 (50) -> Level 2 (200) progression, winning and reset. |
| `SpeedBoost` | `com.comp2042.model.game` | Speed boost model: handles 2x speed, the 3-second timer, the length `>= 3` check and the tail cost. |
| `PvpMatch` | `com.comp2042.model.game` | Local 2-player PvP rules model: moves both snakes, head-on draws, body collisions, scoring and winning at 200 points. |
| `Difficulty` | `com.comp2042.model.game` | Difficulty enum (replacing `'E'/'N'/'H'`): configures speed, wrap-around, AI speed factor and dodge chance. |
| `KeyBindings` | `com.comp2042.model.game` | Single-player key settings: Arrows/WASD presets, custom rebinding, conflict and reserved-key checks. |
| `HudView` | `com.comp2042.view.game` | HUD view: score bar, top status pills, transition banner, end-game overlay and fullscreen font scaling. |
| `SpriteRegistry` | `com.comp2042.view.game` | Sprite registry: caches the board images, the red-tinted rival sprites and the obstacle colour in one place. |
| `SnakeSegmentGeometry` | `com.comp2042.view.game` | Pure grid geometry helper: direction between neighbouring cells (with wrap-around), tail angle and corner codes. |
| `SoundEffect` | `com.comp2042.view.audio` | Sound preset enum: defines the pitch (`rate`) and volume for 6 events. |
| `SoundManager` | `com.comp2042.view.audio` | Singleton sound manager: plays `AudioClip`s from `coinSound.wav` and manages global mute. |
| `SettingsController` | `com.comp2042.controller` | Controller for `SettingsPanel.fxml`: difficulty choice, key presets/rebinding and the sound toggle. |

### JUnit 5 Test Classes (`src/test/java/`, 13 classes / 55 tests)

| Test Class | Package | Focus (number of tests) |
|---|---|---|
| `GameTest` | `com.comp2042.model.game` | Score accumulation/reset, difficulty rules, board cell scaling (3). |
| `ObstacleTest` | `com.comp2042.model.game` | Obstacles stay in bounds without duplicates, safe exit on a full board (2). |
| `LevelManagerTest` | `com.comp2042.model.game` | Level progression, winning, starting directly at Level 2, invalid level exception, fixed obstacles (5). |
| `SpeedBoostTest` | `com.comp2042.model.game` | Length boundary (`<= 2` vs `>= 3`), tail cost, no double activation, 3-second expiry/reset (4). |
| `KeyBindingsTest` | `com.comp2042.model.game` | Default keys, WASD preset, rebinding, conflict/reserved-key protection, `Difficulty` settings (6). |
| `PvpMatchTest` | `com.comp2042.model.game` | Head-on draw, losing by hitting a body, coin scoring, winning at 200 points (5). |
| `DirectionTest` | `com.comp2042.model.snake` | Opposite check, `null` safety, coordinate vectors and rotation angles (3). |
| `PlayerMovementStrategyTest` | `com.comp2042.model.snake` | Valid turns, no reversal, one turn per tick, default reset, custom P2 starting direction (5). |
| `EnemySnakeTest` | `com.comp2042.model.snake` | Greedy AI chasing/avoiding/no reversal, coin burst and 5-second respawn, safe spawning, correct heading for a plain snake (7). |
| `SnakeMovementTest` | `com.comp2042.model.snake` | No overlap when hitting a wall/obstacle, facing on impact, wrapping into an obstacle (3). |
| `CoinFactoryTest` | `com.comp2042.model.coin` | Factory branches, power-up polymorphism, eating several coins, avoiding the rival, HUD status text (6). |
| `SnakeSegmentGeometryTest` | `com.comp2042.view.game` | Neighbour directions, wrap-around normalisation across edges, tail rotation and corner codes (3). |
| `SoundManagerTest` | `com.comp2042.view.audio` | Singleton uniqueness, mute toggling, safe playback when muted or given `null` (3). |

---

## Modified Java Classes

Of the original classes, these 13 were modified:

| Class | Final Location | Key Changes and Reasons |
|---|---|---|
| `Main` | `com.comp2042.Main` | Moved to the root package `com.comp2042`; calls the renamed `ViewManager.initializeMainMenu()`. |
| `Game` | `com.comp2042.model.game.Game` | Extracted magic-number constants, integrated the `Difficulty` enum, removed the unused `color` and the obsolete `score`/`maxScore`. |
| `Snake` | `com.comp2042.model.snake.Snake` | Rewrote `move()` with `Direction` (wrap first, then check obstacles; no overlap on death); added `face()` / `peekNextHead()` / `shrinkTail()` / `getCurrentDirection()` / `isRival()` and more; removed the JavaFX image dependency. |
| `Obstacle` | `com.comp2042.model.game.Obstacle` | Fixed out-of-bounds/duplicates, added `maxAttempts` and `addFixedObstacles()`; colour moved to `SpriteRegistry`. |
| `Coin` | `com.comp2042.model.coin.Coin` | Added polymorphic `applyEffect()` / `getSpeedBonus()` / `getEffectLabel()`, `getType()`, `Coin(Point)` and the `extraSnake` avoidance overloads; removed the JavaFX `Image`. |
| `GoldCoin` | `com.comp2042.model.coin.GoldCoin` | Added the `extraSnake` overload and `CoinType.GOLD`; returns 15 points polymorphically. |
| `BlueCoin` | `com.comp2042.model.coin.BlueCoin` | Implements temporary wrap-around and the `"NO BORDER"` status text polymorphically; added the `extraSnake` overload and `CoinType.BLUE`. |
| `RainbowCoin` | `com.comp2042.model.coin.RainbowCoin` | Provides the `+5` speed bonus and the `"RAINBOW SPEED+"` text polymorphically; added the `extraSnake` overload and `CoinType.RAINBOW`. |
| `SilverCoin` | `com.comp2042.model.coin.SilverCoin` | Spawns random obstacles polymorphically (the controller no longer checks the type); added the `extraSnake` overload and `CoinType.SILVER`. |
| `ViewManager` | `com.comp2042.view.ViewManager` | Fixed the `initializeMainMenu()` spelling, generalised `root` to `Parent`, and registers the pixel fonts explicitly with `Font.loadFont()`. |
| `GameView` | `com.comp2042.view.game.GameView` | Merged the duplicate `drawGrid()`, fixed fullscreen double scaling, stateless `drawSnake()`; split out `HudView` / `SnakeSegmentGeometry` / `SpriteRegistry` so it focuses on drawing the board (551 -> 253 lines). |
| `MainMenuController` | `com.comp2042.controller.MainMenuController` | Added the Level 1 / Level 2 / PvP selector and removed dead getters; the settings panel moved to `SettingsController` (366 -> 167 lines). |
| `GameController` | `com.comp2042.controller.GameController` | Removed the `static` direction and dead code; integrated the Strategy pattern, polymorphic coins, levels, speed boost, constant-speed rival, sound, `HudView`, `PvpMatch` and the pause-aware in-game clock `gameClockMillis`. |

*(Resource changes: `pom.xml` configures the JUnit 5 / Surefire / Javadoc plugins; `MainMenu.fxml` was upgraded to `javafx/25` and includes the new `SettingsPanel.fxml` with `fx:include`; fixed the pixel-font syntax in `styling.css`; deleted the unused font `kenvector_future.ttf`.)*

---

## Unexpected Problems

1. **The greedy AI rival almost always dodged the player and was very hard to kill:** at first `GreedyCoinStrategy` avoided the player's body 100% of the time on every step, so in real play it was very hard to trap the rival and make it burst into coins. Solution: the `Difficulty` enum now sets the rival's `enemyDodgeChance` (Easy 35% / Normal 75% / Hard 100%) and `enemySpeedFactor` (speed multiplier) per difficulty, so the rival's "mistake rate" and pressure feel right at each level.
2. **The rival also doubled its speed when the player boosted:** `SpeedBoost` raises the `Timeline` playback rate, so the rival, which was updated once per tick, sped up too. Solution: `GameController` uses a fractional accumulator `enemyStepProgress` (adding `enemyRate / effectiveRate` each tick), so the rival always moves at its own base speed.
3. **Countdowns kept running while paused:** `SpeedBoost` (3 seconds) and the rival respawn (5 seconds) originally relied on `System.currentTimeMillis()`, so real time kept passing while the game was paused with `P`. Solution: `GameController` keeps an in-game clock `gameClockMillis` (adding `1000 / rate` ms per tick). When the `Timeline` stops, the clock stops with it, and it reuses the timestamp overloads the model classes already had, so no model or test code had to change.
