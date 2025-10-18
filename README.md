# Scrabble (Java/JavaFX) — Architecture & Design Guide

---
## Grader Note:

#### Use the following commands to execute the `Scrabble GUI` on your machine's Operating System:

---


#### MacOS:
```bash
  java --module-path dist/lib/mac --add-modules javafx.controls,javafx.graphics,javafx.base \
     -jar scrabbleGui.jar dictionaries_and_examples/sowpods.txt

```

#### Linux:
```bash
  java --module-path dist/lib/linux --add-modules javafx.controls,javafx.graphics,javafx.base \
     -jar scrabbleGui.jar dictionaries_and_examples/enable.txt
```

#### Windows:
```bash
  java --module-path dist\lib\win --add-modules javafx.controls,javafx.graphics,javafx.base ^
     -jar scrabbleGui.jar dictionaries_and_examples\twl06.txt

```

---

#### Use the following command to execute `CLI solver.jar` on your machine (OS agnostic):
```bash
  java -jar solver.jar sowpods.txt
```

---

#### Use the following command to execute `CLI scorechecker.jar` on your machine (OS agnostic):
```bash
  java -jar scorechecker.jar sowpods.txt
```
---
## Scrabble Solver – Algorithm and Data Structure Design

The solver finds the highest-scoring legal move given the current board, rack, and dictionary.

**Data Structures**
- **Trie:** fast prefix lookup for dictionary words and cross-checks.
- **Board:** 15×15 grid with tiles and premium squares.
- **Rack:** multiset of letters (array of counts + blanks).
- **Anchors:** potential start/extend positions for new words.

**Algorithm Overview**
1. Compute anchors and cross-check sets for all open squares.
2. For each row and column, build partial word patterns around anchors.
3. Use a depth-first search through the Trie:
    - Extend left/right (or up/down) from each anchor.
    - Track used rack letters and enforce cross-checks.
    - Evaluate words and all perpendicular words as they form.
4. Score moves using letter/word premiums and bingo bonuses.
5. Keep the best (or top N) legal plays.

**Performance**
Trie lookups are O(L) per word; pruning via anchors and cross-checks keeps runtime practical even though search is exponential in rack size.

**Main Classes**
`Board`, `Square`, `Rack`, `Trie`, `ComputerMoveSearch`, `Move`, `ScoreBreakdown`.

**Notes**
Dictionary loads once at startup (e.g., SOWPODS).  
The solver is deterministic for a given board and rack.


---

## Goals

- **MVVM** with strict separation of concerns
- **Testable core** (no JavaFX in domain)
- **Deterministic ViewModels** (only `Properties`/`Bindings`)
- **Dumb View** (bindings only; no rules)

---

## Layers (MVVM)

### Model (Domain)
- Pure Java. **No `javafx.*`.**
- Entities, rules, validators, services.
- Stable data contracts (**DTOs/records**) between Model ↔ ViewModel.

### ViewModel (Presentation Model)
- JavaFX **`Property` / `ObservableList`** for state.
- **Commands** (actions) exposed as methods or a small `Command` wrapper.
- Calls Model services; **translates results into bindable properties**.
- **No UI nodes, no dialogs, no `Stage`/`Scene`/`Alert`.**

### View (JavaFX)
- JavaFX nodes only (code or FXML). Styling optional.
- **Binds** to ViewModel properties; **forwards** events to commands.
- **Owns dialogs/modals** (opened in response to VM intent).

---

## Package Layout

```text
scrabble/
  App.java                            # JavaFX launcher (Scene + root view)

  model/
    dto/
      Tile.java                       # record(char letter, int points, boolean blank)
      Coord.java                      # record(int row, int col)
      PlacedTile.java                 # record(Coord coord, Tile tile)
      Orientation.java                # enum { HORIZONTAL, VERTICAL }
      Placement.java                  # record(List<PlacedTile> tiles, Orientation)
      Bonus.java                      # enum { NONE, DL, TL, DW, TW }
      ValidationResult.java           # record(boolean ok, String reason, int pendingScore)
      GameState.java                  # record(turn, scores, bagCount, racks…)
    Board.java
    TileBag.java
    Rules.java                        # strategy
    SimpleRules.java                  # example implementation
    Scorer.java                       # strategy
    Dictionary.java                   # strategy
    MoveValidator.java                # strategy
    ComputerMoveSearch.java           # optional AI/search strategy
    GameService.java                  # façade/service API to domain
    GameServiceImpl.java              # implementation (can be stubbed first)

  viewmodel/
    common/
      BaseViewModel.java              # status/error/busy properties
      Command.java                    # Runnable + enabled binding (not “threads” by itself)
      ReadOnlyCommand.java            # optional
    root/
      GameViewModel.java              # orchestrates turn flow; owns child VMs
    board/
      BoardViewModel.java             # 225 CellVMs, placement state, pendingScore
      CellViewModel.java              # letter/multipliers/occupied/newThisTurn
    rack/
      RackViewModel.java              # rack tiles + selection logic
      TileViewModel.java              # letter/points/blank/selected
    panels/
      ScorePanelViewModel.java
      StatusBarViewModel.java
    dialogs/                          # modal flows (no JavaFX nodes here)
      SetBlankLetterViewModel.java
      NewGameDialogViewModel.java
      ConfirmPassViewModel.java
    util/
      VmFactory.java                  # composition root that assembles VMs + injects services

  view/                                # pure JavaFX nodes (no rules)
    GameView.java
    board/BoardView.java
    rack/RackView.java
    panels/{ScorePanelView,StatusBarView}.java
    dialogs/{SetBlankLetterDialog,NewGameDialog,ConfirmPassDialog}.java

```

## Design Patterns (and where)

- **MVVM (architecture)** — `viewmodel/*` + `view/*` + `model/*`  
- **Observer (built-in)** — JavaFX `Property`/`Binding`/`ObservableList` in VMs; Views bind to these  
- **Command** — `viewmodel/common/Command` (wraps a `Runnable` + enabled `BooleanBinding`)  
- **Strategy** — `Rules`, `Scorer`, `MoveValidator`, `Dictionary`, `ComputerMoveSearch`  
- **Service Layer / Facade** — `GameService` hides domain complexity from VMs  
- **DTO / Value Objects** — `model/dto/*` immutable records between Model ↔ VM  
- **Factory (Composition Root)** — `viewmodel/util/VmFactory` assembles VMs with injected services  
- **Dependency Injection / IoC** — VMs receive interfaces (`GameService`, `Rules`, …) via constructors  
- **CQRS-lite (beneficial split)** — `GameService` commands (`commitMove`, `pass`, `exchange`) vs queries (`getState`, `previewPlacement`)  

---

## Execution Workflow (User → Model → UI)

**1) User event in View** (e.g., button click)  
→ calls **VM command**: `vm.commitMove().execute()` or `vm.commitMove()`.

---

### ViewModel
- Reads input properties (rack selection, pending placement).
- Calls Model via **`GameService`** (`previewPlacement`, `commitMove`, etc.).
- Updates bindable state: `pendingScore`, `placementValid`, `scoreP0/scoreP1`, `status`, etc.

---

### View
- Is **bound** to VM properties; automatically reflects changes:

```java
scoreLabel.textProperty().bind(vm.scoreP0Property().asString());
commitBtn.disableProperty().bind(vm.canCommitProperty().not());
```

---

## Dialogs (modals)

- VM exposes intent (e.g., `needBlank: BooleanProperty` or a handler property).
- **View** opens a JavaFX `Dialog` bound to a **DialogViewModel**; on OK/Cancel, View returns the result to the VM (method call).
- **No dialogs** are created in the VM.

---

## Threading

- **Commands** are simple `Runnable`s (**not** threads).
- Heavy work (AI/search) → JavaFX **`Task`/`Service`** in the VM → update VM properties on the FX thread (`setOnSucceeded`, `Platform.runLater`).

---

## Minimal Interfaces
```java
// scrabble.service.GameService
GameState startNewGame(long seed);
GameState getState();

// Build current pending placement:
ValidationResult tryPlace(PlacedTile pt);
void unplace(Coord at);
void clearPending();

// Queries:
ValidationResult previewPlacement();
int bagCount();

// Turn actions:
GameState commitMove();
GameState pass();
GameState exchange(java.util.List<Tile> tiles);
```

## DTOs (records)
```java
// scrabble.model.dto
Tile(char letter, int points, boolean blank);
Coord(int row, int col);
PlacedTile(Coord coord, Tile tile);
Placement(java.util.List<PlacedTile> tiles, Orientation);
ValidationResult(boolean ok, String reason, int pendingScore);
GameState(int turn, int scoreP0, int scoreP1, int bagCount, boolean gameOver,
java.util.List<Tile> rackP0, java.util.List<Tile> rackP1);

```

## Extra Notes
- Using `Runnable` inside `Command` is just an action wrapper, not concurrency. For this project, no concurrency 
is allowed and has not been discussed yet.