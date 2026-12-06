# COMP2042 Software Maintenance Coursework — Snake Game

## GitHub

- **Repository URL:** https://github.com/leechenci123-cmyk/COMP2042-Snake

---

## Compilation Instructions

### Prerequisites
- **Java Development Kit (JDK):** Java 21 or newer (tested with JDK 25 compiling to release target `21`)
- **Build Tool:** Apache Maven Wrapper (`mvnw` / `mvnw.cmd`) is bundled with the project, so no separate Maven installation is required.
- **Dependencies (managed automatically by Maven in `pom.xml`):**
  - JavaFX `25.0.1` (`javafx-controls`, `javafx-fxml`, `javafx-graphics`, `javafx-media`, `javafx-base`)
  - JUnit Jupiter `5.11.4` (`test` scope)
  - Maven Surefire Plugin `3.5.2`, Maven Javadoc Plugin `3.11.2`, JavaFX Maven Plugin `0.0.8`, Maven Shade Plugin `3.6.0`

### Running from Command Line (Windows PowerShell)
```powershell
cd CW2026
# Set JAVA_HOME if not already configured globally, e.g.:
# $env:JAVA_HOME = "C:\Program Files\Java\jdk-25"

# 1. Compile and run the JUnit 5 test suite (55 tests)
.\mvnw.cmd test

# 2. Launch the JavaFX Snake application
.\mvnw.cmd javafx:run

# 3. Generate HTML Javadoc (output in target/reports/apidocs)
.\mvnw.cmd javadoc:javadoc

# 4. Build an executable shaded JAR (target/snake-javafx.jar)
.\mvnw.cmd clean package
```

### Running from Command Line (macOS / Linux)
```bash
cd CW2026
./mvnw test
./mvnw javafx:run
./mvnw javadoc:javadoc
```

### Running in IntelliJ IDEA
1. Open the `CW2026` directory as a Maven project (`pom.xml`).
2. Set Project SDK to **JDK 21+** (`File -> Project Structure -> Project SDK`).
3. Run Maven goal `javafx:run` from the Maven tool window (or run `com.comp2042.Main` via Maven/JavaFX configuration).
4. Run all tests via Maven `test` or right-clicking `src/test/java` -> **Run 'All Tests'**.

> All assets (images, FXML, CSS, fonts, audio) are loaded via relative classpath resources with zero hardcoded local file paths.

---

## Implemented and Working Properly

### 1. Bug Fixes & Maintenance Refactoring
- **Fixed 9+ Legacy Gameplay & State Bugs:**
  - Prevented illegal 180-degree downward reversal when moving upward (`GameController.valKey()` -> refactored into `Direction.isOpposite()` and `PlayerMovementStrategy`).
  - Fixed unreachable `RainbowCoin` spawn condition (`ran == 1` typo -> `CoinFactory`).
  - Fixed `Obstacle.newObstacles()` out-of-bounds (`x + 1`), duplicate coordinate generation, and added a `maxAttempts` termination guard on nearly full boards.
  - Stopped the JavaFX `Timeline` game loop on `ESCAPE` and window close to eliminate background timer leaks.
  - Fixed duplicate `fullScale` multiplication in fullscreen rendering.
  - Removed `static` direction state in `GameController` so starting a new game after `ESCAPE` never inherits the previous game's heading.
  - Fixed newly spawned coins appearing on top of an alive rival snake (`Coin` / `CoinFactory` overloads).
  - Fixed wall/obstacle collision head-on-body overlap and wrap-around border ignoring opposite-side obstacles (`Snake.move()`, `Snake.face()`, `Snake.peekNextHead()`).
  - Fixed the speed-boost and rival-respawn timers continuing to run while the game was paused with `P`. `GameController` now keeps an in-game clock (`gameClockMillis`, advanced by `1000 / rate` ms per tick), which stops when the `Timeline` is paused (`GameController.onTick()`, `now()`).
  - Retired the obsolete legacy `maxScore` / dual-score mechanism once `LevelManager` target-score progression and `SpeedBoost` tail-shrinking superseded board-fill victory, keeping `Game.scorePoints` as the single source of truth.
- **MVC Package Architecture:** Reorganised all source classes into `com.comp2042` (`Main`), `com.comp2042.controller`, `com.comp2042.view` (with `view.game` for drawing and `view.audio` for sound), and domain-cohesive model sub-packages `com.comp2042.model.game`, `com.comp2042.model.snake`, and `com.comp2042.model.coin`, with matching test packages under `src/test/java`.
- **Model Free of JavaFX Graphics:** `Snake`, `EnemySnake`, `Obstacle` and every `Coin` class used to create JavaFX `Image`, `ColorAdjust` or `Color` objects, so the model depended on the GUI toolkit and model tests had to start the JavaFX platform. The model now only reports facts (`CoinType`, `Snake.isRival()`), and the view-side `SpriteRegistry` loads each image once and maps those facts to sprites (including the red rival tint). `Platform.startup(...)` was removed from all six model test classes and every test still passes.
- **Splitting Large Classes (Single Responsibility):**
  - `GameView` (551 -> 253 lines): HUD controls moved to `HudView`; sprite rotation maths moved to `SnakeSegmentGeometry` (pure grid logic, unit-tested).
  - `MainMenuController` (366 -> 167 lines): the settings panel moved to `SettingsController` and its own `SettingsPanel.fxml`, included from `MainMenu.fxml`.
  - `GameController` (565 -> 510 lines): PvP rules (head-on draw, body hits, coin scoring, target score) moved to the model class `PvpMatch`, which is unit-tested without JavaFX.
- **Removed `instanceof` from AI Strategy:** `GreedyCoinStrategy` only knew a snake's heading when it was an `EnemySnake`. `Snake` now tracks its own current direction (updated in `move()`), so the strategy depends only on the `Snake` abstraction (regression test added to `EnemySnakeTest`).
- **Clean Code & Encapsulation:** Extracted magic numbers to named constants, fixed the `initializeMainMenu()` typo, deleted unused font resource `kenvector_future.ttf` and dead getters/fields (`Game.color`, `Snake.headColor`/`bodyColor`, `GameView.getBoostLabel()`, unused `MainMenuController` static getters), encapsulated `GameView` UI fields behind read-only getters, and replaced the stateful `turnArray` rendering pipeline with a unified stateless `GameView.drawSnake(Snake)` supporting wrap-around angles.
- **Design Patterns Applied:**
  - **Factory Pattern + Polymorphism (OCP):** `CoinFactory` encapsulates coin instantiation (with deterministic `roll` overloads for testing); `Coin` subclasses (`GoldCoin`, `BlueCoin`, `RainbowCoin`, `SilverCoin`) polymorphically implement `applyEffect()`, `getSpeedBonus()`, and `getEffectLabel()`.
  - **Strategy Pattern:** `MovementStrategy` decouples movement decisions from `GameController`, enabling `PlayerMovementStrategy` (Player 1 and PvP Player 2) and `GreedyCoinStrategy` (Level 2 rival AI) to be swapped cleanly.
  - **Singleton Pattern:** `SoundManager` provides centralized audio playback and global mute control while reusing the bundled `coinSound.wav` via `SoundEffect` pitch/volume presets.
- **Automated Unit Tests:** 55 meaningful JUnit 5 tests across 13 test classes covering core models, factory/polymorphism, movement strategies, level progression, speed boost boundaries, AI spawning/drops/respawn, PvP match rules, sprite rotation geometry, key bindings, collision edge cases, and audio muting.

### 2. New Gameplay Features & Extensions
- **Two Playable Levels & Menu Selector (`LevelConfig`, `LevelManager`):**
  - *Level 1 (Classic):* Reach **50 points** on the classic board to advance seamlessly with a transition banner.
  - *Level 2 (Rival Arena):* Light-blue arena with 4 symmetric fixed obstacles, `1.1x` speed multiplier, and an active AI rival snake; reach **200 points** to win.
  - Main menu allows starting directly at Level 1, Level 2, or PvP, and end-game overlays provide clickable **Restart** and **Main Menu** buttons plus `SPACE` quick-restart.
- **Active Speed Boost (`SpeedBoost`):** Pressing the boost key (default `SPACE`) doubles movement speed for **3 seconds** at the cost of **1 tail segment**. Disabled when snake length is `<= 2` or while a boost is already active.
- **Level 2 AI Rival Snake (`EnemySnake`, `GreedyCoinStrategy`):** Red-tinted rival snake (reusing the original snake sprites with a `ColorAdjust` tint applied in `SpriteRegistry`) that chases the nearest coin while avoiding walls, obstacles, self-body, and (probabilistically by difficulty) the player. Runs at constant speed even while the player boosts (`enemyStepProgress` accumulator), bursts into collectible coins along its body on defeat, and safely respawns after 5 seconds.
- **Audio Manager & Status Bar (`SoundManager`, `SoundEffect`, `HudView`):** Pitch-shifted sound effects for coin pickup, boost, enemy defeat, level up, victory, and game over; press `M` anytime to toggle mute with a live `MUTED` badge alongside `BOOST!` and persistent power-up effect pills (`RAINBOW SPEED+`, `NO BORDER`) in a centered top `HBox` status bar.
- **Settings Panel (`Difficulty`, `KeyBindings`, `SettingsController`):** Accessible from the main menu (`green_button04.png` button below Start, with `SnakeLogo.png` header). Supports **Easy / Normal / Hard** difficulty tuning (border wrap-around, speed, and AI dodge probability), **Arrows / WASD** presets, custom single-player key rebinding with conflict/reserved-key protection, and sound toggle.
- **Local 2-Player PvP Mode (`PvpMatch`):** Selectable directly beside Level 1/2. Reuses `EnemySnake` (fair 2-segment start) with a second `PlayerMovementStrategy` instance: **P1 (Green)** uses Arrow keys and **P2 (Red)** uses `WASD` (isolated from 1P Settings bindings to prevent key collisions). First player to **200 points** or last snake surviving wins, with head-on draw detection and accurate final-frame rendering.
- **Retro Pixel Font & Card UI Polish:** Explicitly registers bundled `SFPixelate.ttf` and `SFPixelateShaded-Bold.ttf` in `ViewManager` and refines menu/settings layouts with crisp sizing and card containers.

---

## Implemented but Not Working Properly

No known issues remain; all **55/55 JUnit 5 tests pass**. An earlier version had one timing issue: the boost and respawn timers kept running during a pause. It has been fixed (see Bug Fixes above and Unexpected Problem 6).

---

## Features Not Implemented

- **Persistent High-Score Leaderboard (File I/O):** Intentionally omitted so the application requires no external file writes or platform-specific storage directories, keeping packaging portable across machines.
- **Networked Online Multiplayer:** Out of scope for a single-machine desktop JavaFX maintenance project; local 2-player PvP was implemented instead to deliver competitive multiplayer cleanly through the existing `MovementStrategy` architecture.
- **Additional Campaign Levels Beyond Level 2:** Because `LevelManager` and `LevelConfig` are data-driven, extra levels can be added cleanly in future work; effort was prioritized toward deeper gameplay mechanics (rival AI, speed boost, PvP, customizable settings) and comprehensive test coverage.
- **Further Splitting of `GameController` (known design limitation):** PvP rules were extracted into `PvpMatch`, but `GameController` (510 lines) still coordinates both single-player and PvP modes and checks the `pvpMode` flag in 11 places. A future refactor could give each mode its own session class behind a common interface (Strategy pattern), so the controller would no longer branch on the mode. This was not done because the remaining code is covered by manual play-testing only, and a large change close to the deadline risked new bugs.
- **`KeyBindings` Independent of JavaFX (known design limitation):** `KeyBindings` stores JavaFX `KeyCode` values, so it is the one model class that still imports JavaFX (input only, no graphics). It could store its own key enum and let the controller translate `KeyCode`, but `KeyCode` is a plain value type and the class is already fully unit-tested.

---

## New Java Classes

### Main Source Classes (`src/main/java/`)

| Class | Location | Purpose |
|---|---|---|
| `Direction` | `com.comp2042.model.snake.Direction` | Enum encapsulating cardinal grid deltas `(dx, dy)`, sprite rotation angles, and 180-degree opposite checks. |
| `CoinFactory` | `com.comp2042.model.coin.CoinFactory` | Factory class creating standard and power-up `Coin` instances with deterministic `roll` overloads for unit testing. |
| `MovementStrategy` | `com.comp2042.model.snake.MovementStrategy` | Strategy Pattern interface deciding a snake's next `Direction` on each game tick. |
| `PlayerMovementStrategy` | `com.comp2042.model.snake.PlayerMovementStrategy` | Keyboard-driven movement strategy enforcing single-turn-per-tick locking and anti-reversal rules (used for P1 and PvP P2). |
| `GreedyCoinStrategy` | `com.comp2042.model.snake.GreedyCoinStrategy` | AI movement strategy that filters hazards and steers toward the nearest coin using Manhattan distance. |
| `LevelConfig` | `com.comp2042.model.game.LevelConfig` | Immutable level specification holding level number, name, target score, speed multiplier, enemy toggle, board color, and fixed obstacles. |
| `LevelManager` | `com.comp2042.model.game.LevelManager` | State machine managing progression from Level 1 (50 pts) to Level 2 (200 pts), victory checks, and resets. |
| `SpeedBoost` | `com.comp2042.model.game.SpeedBoost` | Manages 2x speed boost activation (tail cost, length >= 3 check), 3-second expiration, and testable timestamp overloads. |
| `EnemySnake` | `com.comp2042.model.snake.EnemySnake` | `Snake` subclass for the Level 2 rival and PvP Player 2, with safe corner spawning, death coin drops, 5-second respawn, and `isRival()` so the view draws it with the red tint. |
| `PvpMatch` | `com.comp2042.model.game.PvpMatch` | Rules of the local 2-player mode: moves both snakes, resolves head-on draws and body hits, awards coin points, keeps Player 2's score, and decides the winner. Uses only model classes, so it is unit-tested. |
| `CoinType` | `com.comp2042.model.coin.CoinType` | Enum each coin reports (`NORMAL`, `GOLD`, `RAINBOW`, `BLUE`, `SILVER`) so the view can pick its sprite without the model holding JavaFX images. |
| `Difficulty` | `com.comp2042.model.game.Difficulty` | Enum replacing `'E'/'N'/'H'` magic chars; configures player speed, border wrap-around, AI speed factor, and AI dodge chance. |
| `KeyBindings` | `com.comp2042.model.game.KeyBindings` | Stores customizable single-player movement/boost keys with Arrows/WASD presets, duplicate rejection, and reserved-key protection. |
| `SoundEffect` | `com.comp2042.view.audio.SoundEffect` | Enum defining pitch (`rate`) and volume presets for 6 gameplay audio cues. |
| `SoundManager` | `com.comp2042.view.audio.SoundManager` | Singleton audio manager playing pitch-shifted `AudioClip` cues from `coinSound.wav` and managing global mute state. |
| `HudView` | `com.comp2042.view.game.HudView` | Heads-up display extracted from `GameView`: score label, status pills (`BOOST!`, coin effect, `MUTED`), level/match banner, and end-game overlay with Restart / Main Menu buttons. |
| `SpriteRegistry` | `com.comp2042.view.game.SpriteRegistry` | Loads every board image once, keeps a normal and a red-tinted snake sprite set, maps each `CoinType` to its image, and supplies the obstacle colour. |
| `SnakeSegmentGeometry` | `com.comp2042.view.game.SnakeSegmentGeometry` | Pure grid maths extracted from `GameView`: direction between segments (with wrap-around), tail rotation, and corner turn codes. No JavaFX, so it is unit-tested. |
| `SettingsController` | `com.comp2042.controller.SettingsController` | FXML controller for `SettingsPanel.fxml`, extracted from `MainMenuController`: difficulty, Arrows/WASD presets, key rebinding, and the sound toggle. |

### JUnit 5 Test Classes (`src/test/java/`)

| Test Class | Location | Focus |
|---|---|---|
| `GameTest` | `com.comp2042.model.game.GameTest` | Score accumulation/reset, difficulty rules, and board cell multiplier (3 tests). |
| `ObstacleTest` | `com.comp2042.model.game.ObstacleTest` | In-bounds unique obstacle generation and safe termination on nearly full boards (2 tests). |
| `DirectionTest` | `com.comp2042.model.snake.DirectionTest` | Opposite-direction detection, null handling, vectors, and rotation angles (3 tests). |
| `CoinFactoryTest` | `com.comp2042.model.coin.CoinFactoryTest` | Factory rolls, power-up polymorphism, multi-coin consumption, enemy avoidance, and HUD effect labels (6 tests). |
| `PlayerMovementStrategyTest` | `com.comp2042.model.snake.PlayerMovementStrategyTest` | Valid turns, anti-reversal, same-tick locking, default reset, and custom P2 initial direction (5 tests). |
| `LevelManagerTest` | `com.comp2042.model.game.LevelManagerTest` | Level 1 advancement, Level 2 win, direct Level 2 start/reset, invalid level validation, and fixed obstacles (5 tests). |
| `SpeedBoostTest` | `com.comp2042.model.game.SpeedBoostTest` | Length boundary (`<= 2` vs `>= 3`), tail cost, double-activation lock, and 3-second expiry/reset (4 tests). |
| `EnemySnakeTest` | `com.comp2042.model.snake.EnemySnakeTest` | Greedy AI targeting/avoidance/no-reversal, death drops & 5s respawn, safe spawn, PvP length-2 spawn, and correct heading for any snake type (7 tests). |
| `KeyBindingsTest` | `com.comp2042.model.game.KeyBindingsTest` | Default bindings, WASD preset, custom rebinding, duplicate/reserved-key rejection, and `Difficulty` config (6 tests). |
| `SnakeMovementTest` | `com.comp2042.model.snake.SnakeMovementTest` | Wall/obstacle non-overlap collisions, impact facing direction, and wrap-around into obstacle (3 tests). |
| `PvpMatchTest` | `com.comp2042.model.game.PvpMatchTest` | Head-on draws, body hits, coin scoring for both players, and reaching the target score (5 tests). |
| `SnakeSegmentGeometryTest` | `com.comp2042.view.game.SnakeSegmentGeometryTest` | Directions between segments, wrap-around across edges, tail angle, and corner turn codes (3 tests). |
| `SoundManagerTest` | `com.comp2042.view.audio.SoundManagerTest` | Singleton identity, mute toggling, and safe playback when muted or given `null` (3 tests). |

---

## Modified Java Classes

| Class | Location | Key Changes & Rationale |
|---|---|---|
| `Main` | `com.comp2042.Main` | Moved out of `resources` into root package `com.comp2042`; updated call to renamed `ViewManager.initializeMainMenu()`. |
| `Game` | `com.comp2042.model.game.Game` | Moved to `model.game`; extracted magic numbers to constants; integrated `Difficulty` enum; removed unused `color` field and obsolete dual `score`/`maxScore` logic so `scorePoints` is the single score state. |
| `Snake` | `com.comp2042.model.snake.Snake` | Moved to `model.snake`; refactored `move(Direction)` using `Direction` deltas and modulo wrap-around before obstacle checks; prevented head-on-body overlap on fatal collision; added `face()`, `peekNextHead()`, `getLength()`, `shrinkTail()`, `occupies()`, `kill()`, `ateCoin(List<Coin>)`, and protected subclass hooks; removed unused color fields; now tracks its own heading (`getCurrentDirection()`) and reports `isRival()`; no longer loads JavaFX sprites (moved to `SpriteRegistry`). |
| `Obstacle` | `com.comp2042.model.game.Obstacle` | Moved to `model.game`; fixed out-of-bounds/duplicate obstacle generation; added `maxAttempts` guard and `addFixedObstacles(List<Point>)` for level layouts; obstacle colour moved to `SpriteRegistry`. |
| `Coin` | `com.comp2042.model.coin.Coin` | Moved to `model.coin`; added polymorphic `applyEffect()`, `getSpeedBonus()`, `getEffectLabel()`, `getType()` (replacing the JavaFX `Image` field), fixed-position `Coin(Point)` constructor, `extraSnake` avoidance overload, and `maxAttempts` guard. |
| `GoldCoin` | `com.comp2042.model.coin.GoldCoin` | Moved to `model.coin`; added `extraSnake` constructor overload and inherits polymorphic scoring (`getPoints() == 15`). |
| `BlueCoin` | `com.comp2042.model.coin.BlueCoin` | Moved to `model.coin`; overrides `applyEffect()` (temporary wrap-around) and `getEffectLabel()` (`"NO BORDER"`), plus `extraSnake` overload. |
| `RainbowCoin` | `com.comp2042.model.coin.RainbowCoin` | Moved to `model.coin`; overrides `getSpeedBonus()` (`+5`) and `getEffectLabel()` (`"RAINBOW SPEED+"`), plus `extraSnake` overload. |
| `SilverCoin` | `com.comp2042.model.coin.SilverCoin` | Moved to `model.coin`; overrides `applyEffect()` to spawn bounded extra obstacles cleanly without `GameController` type checks, plus `extraSnake` overload. |
| `ViewManager` | `com.comp2042.view.ViewManager` | Moved to `view`; fixed `initializeMainMenu()` spelling; generalized `root` to `Parent`; added explicit `Font.loadFont()` registration for bundled `SFPixelate` pixel fonts. |
| `GameView` | `com.comp2042.view.game.GameView` | Moved to `view.game`; merged duplicate `drawGrid` methods; fixed fullscreen double-scaling bug; removed stateful `turnArray` in favor of stateless `drawSnake(Snake)` with wrap-around normalization; now only draws the board (551 -> 253 lines): HUD controls moved to `HudView`, rotation maths to `SnakeSegmentGeometry`, and images to `SpriteRegistry`. |
| `MainMenuController` | `com.comp2042.controller.MainMenuController` | Moved to `controller`; added Level 1 / Level 2 / PvP selector and removed unused static getters; now only handles mode selection and launching the game (366 -> 167 lines), while the settings panel lives in `SettingsController`. |
| `GameController` | `com.comp2042.controller.GameController` | Moved to `controller`; removed `static` direction fields and dead code; delegated movement to `MovementStrategy`; replaced `getClass()` chain with polymorphic `Coin.applyEffect()`; integrated `LevelManager`, `SpeedBoost`, `EnemySnake` with constant-speed accumulator, `SoundManager` cues + `M` mute toggle, `SPACE` quick-restart, and local 2P PvP loop (`onPvpTick()`, whose rules are delegated to `PvpMatch`); talks to the HUD through `HudView`; added an in-game clock (`gameClockMillis`, `now()`) so the boost and respawn timers stop while the game is paused. |

*(Supporting resource updates: updated `pom.xml` with JUnit 5, Surefire, and Javadoc plugins; updated `MainMenu.fxml` to `javafx/25` with card-based PvP controls; added `SettingsPanel.fxml` (included from `MainMenu.fxml`) for the Settings card; refined `styling.css` with valid pixel font weight rules; deleted unused resource `kenvector_future.ttf`.)*

---

## Unexpected Problems

1. **JavaFX Runtime Exception in Headless Unit Tests:** Running `ObstacleTest` initially threw `RuntimeException: Internal graphics not initialized yet` because `Snake` instantiates JavaFX `Image` sprites inside its constructor. This was first worked around with a `@BeforeAll` `Platform.startup(...)` initializer in six test classes. It was later fixed at the root: sprites moved out of the model into the view-side `SpriteRegistry`, so model classes no longer create JavaFX images, and the `Platform.startup(...)` workaround was removed from every test class.
2. **Retro Pixel Font Fallback on Windows / JavaFX 25:** The starter stylesheet declared `-fx-font-family: "SF Pixelate Shaded", bold;` (invalid CSS weight syntax) and relied solely on `@font-face`, causing titles to fall back to a system sans-serif font. Resolved by loading both `.ttf` files explicitly via `Font.loadFont()` in `ViewManager` before FXML parsing and separating `-fx-font-weight: bold;` in `styling.css`.
3. **Enemy AI Accelerating During Player Speed Boost:** Because `GameController` accelerates the JavaFX `Timeline` rate during `SpeedBoost`, updating the rival snake once per tick unintentionally doubled the AI's speed as well. Resolved by introducing a fractional `enemyStepProgress` accumulator (`enemyRate / effectiveRate`) so the rival always moves at its configured base speed.
4. **Stateful `turnArray` Artifacts After Tail Shrinking and Border Wrapping:** Shrinking the tail during `SpeedBoost` and wrapping across board edges caused stale corner rotations in `GameView`'s legacy `turnArray`. Resolved by deleting `turnArray` entirely and computing tail/turn angles statelessly from adjacent segments with wrap-delta normalization in `directionBetween()` (now in `SnakeSegmentGeometry`, covered by `SnakeSegmentGeometryTest`).
5. **Stale Compiled Classes After MVC Package Move:** Reorganising classes into `model`, `view`, and `controller` left stale `.class` files in `target/` that caused duplicate test discovery. Resolved by cleaning old compiled artifacts and ensuring `MainMenu.fxml` aligned to `com.comp2042.controller.MainMenuController` and `xmlns="http://javafx.com/javafx/25"`.
6. **Timers Running During Pause:** `SpeedBoost` (3 seconds) and the rival's respawn delay (5 seconds) originally read real time with `System.currentTimeMillis()`. Pressing `P` stopped the game loop, but real time kept passing, so a boost could finish, or the rival could reappear, while the game was paused. Resolved by giving `GameController` an in-game clock that advances `1000 / rate` ms on each tick. Pausing stops the `Timeline`, so the clock stops too. Both classes already had methods that take a timestamp (used by the unit tests), so the controller now passes this clock to them and no model or test code had to change.
