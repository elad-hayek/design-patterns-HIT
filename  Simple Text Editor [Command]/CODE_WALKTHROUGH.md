# Simple Text Editor: Application-Flow and Line-by-Line Guide

## 1. What the assignment asks for

The prompt has five main requirements:

1. Build a very simple text editor application.
2. Show one button for every letter.
3. Append a button's letter to the existing text when clicked.
4. Provide controls for increasing/decreasing font size and changing all text color.
5. Support undo and redo using the **Command** design pattern.

This project maps those requirements as follows:

- Swing UI: `TextEditorFrame`.
- Editor receiver/model: `TextEditorModel`.
- Command contract: `EditorCommand`.
- Shared reversible-command logic: `AbstractEditorCommand`.
- Concrete commands: `AddLetterCommand`, `ChangeFontSizeCommand`, and `ChangeColorCommand`.
- Command invoker and history: `CommandManager`.
- Immutable state snapshots: `EditorState`.
- Program entry point: `Main`.
- Verification: `SimpleTextEditorTest`.
- Build automation: `build.ps1`.

## 2. Command-pattern participant map

| Command role | Project class | Responsibility |
|---|---|---|
| Command | `EditorCommand` | Defines `execute()` and `undo()` operations. |
| Abstract command | `AbstractEditorCommand` | Saves before/after snapshots and implements common undo/redo behavior. |
| Concrete command | `AddLetterCommand` | Adds one selected letter. |
| Concrete command | `ChangeFontSizeCommand` | Increases or decreases font size. |
| Concrete command | `ChangeColorCommand` | Changes color of all editor text. |
| Receiver | `TextEditorModel` | Performs actual text and formatting changes. |
| Invoker | `CommandManager` | Executes commands and owns undo/redo stacks. |
| Client | `TextEditorFrame` | Creates concrete commands when users click buttons. |
| Memento-like value | `EditorState` | Stores one immutable editor snapshot used by reversible commands. |

Command pattern separates a user request from object performing it. Swing button does not edit
text directly. It creates a command, then gives command to `CommandManager`. Manager executes it,
stores it, and can later ask it to undo or execute again.

## 3. Application flow

### Startup

1. JVM calls `Main.main`.
2. `SwingUtilities.invokeLater` schedules UI creation on Swing Event Dispatch Thread.
3. `TextEditorFrame` creates one `TextEditorModel` receiver and one `CommandManager` invoker.
4. Frame builds history, text, letter, font-size, and color controls.
5. Model and manager listeners keep display and undo/redo buttons synchronized.
6. Window becomes visible.

### Letter button

1. User clicks, for example, **H**.
2. Button listener creates `new AddLetterCommand(editor, 'H')`.
3. Listener passes command to `CommandManager.execute(...)`.
4. Manager tells command to execute.
5. Abstract command saves editor's before-state.
6. Concrete command tells model to append `H`.
7. Abstract command saves editor's after-state.
8. Manager pushes command onto undo stack and clears redo stack.
9. Model event refreshes text area; history event refreshes Undo/Redo buttons.

### Font-size or color button

Flow is same as letter flow. Only concrete command changes:

- **A-** creates `ChangeFontSizeCommand(editor, -2)`.
- **A+** creates `ChangeFontSizeCommand(editor, 2)`.
- Color button creates `ChangeColorCommand(editor, selectedColor)`.

Because model stores one color and one font size for whole editor, formatting always applies to all
displayed text, including letters already added.

### Undo

1. User clicks **Undo**.
2. Manager pops most recent command from undo stack.
3. Manager calls command's `undo()`.
4. Abstract command restores saved before-state.
5. Manager pushes command onto redo stack.
6. UI refreshes from restored model state.

### Redo

1. User clicks **Redo**.
2. Manager pops most recent command from redo stack.
3. Manager calls command's `execute()` again.
4. Abstract command recognizes previously saved after-state and restores it.
5. Manager pushes command back onto undo stack.
6. UI refreshes from restored model state.

## 4. Reading conventions

- Line numbers match current source files.
- Blank lines separate logical sections and have no runtime effect.
- Some statements span multiple physical lines; related lines are explained together.
- “Requirement link” shows how code relates to assignment.

---

## 5. `Main.java` — program entry

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1 | Imports `SwingUtilities`, helper for safe Swing-thread startup. | Application has Swing UI. |
| 3 | Declares final `Main` utility class. | Starts application. |
| 4–5 | Private constructor prevents meaningless `Main` instances. | Entry point uses static method only. |
| 7 | Declares JVM entry method. | Program startup. |
| 8 | Schedules frame creation on Swing Event Dispatch Thread and makes it visible. | Correct Swing lifecycle. |
| 9–10 | End method and class scopes. | Structural. |

Swing components should be created and changed on Event Dispatch Thread. `invokeLater` ensures
startup follows that rule.

---

## 6. `EditorCommand.java` — Command contract

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1 | Declares Command-pattern interface. | Core required design pattern. |
| 2 | Requires execution method. Boolean tells invoker whether command changed state. | Executes letter/formatting action. |
| 4 | Requires reversal method. | Enables undo. |
| 5 | Ends interface. | Structural. |

`CommandManager` depends only on this interface. It does not need `if` statements for letters,
colors, or font sizes.

---

## 7. `EditorState.java` — immutable editor snapshot

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1 | Imports `Color`. | Snapshot includes text color. |
| 2 | Imports null-check helper. | Keeps state valid. |
| 4 | Declares record containing text, font size, and color. Record automatically supplies constructor, accessors, `equals`, `hashCode`, and `toString`. | One value represents complete editor state for undo/redo. |
| 5–8 | Compact constructor rejects null text or color. | Commands must never restore invalid state. |
| 9 | Ends record. | Structural. |

Snapshots behave like a small Memento inside Command implementation. They are immutable, so saved
history cannot accidentally change after command execution.

---

## 8. `TextEditorModel.java` — Command receiver

`TextEditorModel` is receiver because concrete commands tell it to perform actual operations.

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1–4 | Import color, property-change support, and null validation. | Formatting and automatic UI refresh. |
| 6 | Declares final model class. | Stores editable application state. |
| 7–8 | Define allowed font-size range: 10 through 48 points. | Safe increase/decrease behavior. |
| 10 | Creates property-change helper. | Notifies frame after state changes. |
| 11–13 | Initialize empty text, 20-point font, and black color. | Initial editor appearance. |
| 15–25 | Return current text, size, and color. | View reads model without changing it. |
| 27–30 | Validate appended value, concatenate it after existing text, then restore resulting state. | Letter click preserves existing text and adds new letter. |
| 32–35 | Add requested amount, clamp result to `10..48`, then restore new state. | Font size buttons cannot make unusable size. |
| 37–39 | Validate and store new color while preserving text and size. | Changes all text color. |
| 41–43 | Create immutable snapshot of complete current state. | Commands save undo/redo data. |
| 45–46 | Begin restore operation and reject null snapshot. | Safe history restoration. |
| 47 | Save old state before replacement. | Property-change event includes before value. |
| 48–50 | Copy snapshot text, size, and color into model. | Undo/redo restores whole editor consistently. |
| 51 | Fire `state` event. | Frame refreshes visible text and formatting. |
| 54–56 | Allow frame to subscribe for changes. | Keeps view synchronized with receiver. |
| 57 | Ends class. | Structural. |

Using one restore path means normal commands, undo, and redo all produce same notification behavior.

---

## 9. `AbstractEditorCommand.java` — shared reversible-command logic

This class prevents each concrete command from duplicating snapshot and undo logic.

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1 | Imports null-check helper. | Validates receiver. |
| 3 | Declares abstract class implementing command interface. | Shared base for all concrete commands. |
| 4 | Stores protected model receiver, accessible to subclasses. | Concrete commands need receiver. |
| 5–6 | Store before and after snapshots. Initially both are null. | Makes command reversible and redoable. |
| 8–10 | Constructor requires non-null receiver. | Every command needs valid target. |
| 12–13 | Implement `execute()` as final so subclasses cannot break history rules. | Consistent Command behavior. |
| 14–17 | If command already ran, restore saved after-state and return success. | Redo does not recalculate action. |
| 19 | Capture receiver state before first execution. | Undo target. |
| 20 | Call concrete command's specific operation. | Polymorphic Command step. |
| 21 | Capture state after operation. | Redo target. |
| 22 | Return false when operation changed nothing. | Prevents no-op history entries at font limits or same color. |
| 25–30 | Implement undo by restoring saved before-state when available. | Undo requirement. |
| 32 | Require subclass to implement only action-specific `apply()`. | Concrete command extension point. |
| 33 | Ends class. | Structural. |

Why redo restores `after` instead of calling `apply()` again: redo must reproduce exact original
result. Snapshot restoration remains correct even if surrounding editor state or command logic later
becomes more complex.

---

## 10. `AddLetterCommand.java` — concrete letter command

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1 | Declares final concrete command extending shared command base. | Command object represents letter-button request. |
| 2 | Stores selected letter. | Command encapsulates request data. |
| 4–5 | Constructor accepts receiver and delegates receiver validation to parent. | Wires command to editor. |
| 6–8 | Rejects characters Java does not classify as letters. | Keeps command purpose precise. |
| 9 | Saves selected letter. | Deferred execution data. |
| 12–15 | Implements action by converting character to string and asking receiver to append it. | Adds pressed button's letter to existing text. |
| 16 | Ends class. | Structural. |

UI creates 26 instances over time as buttons are clicked; each instance remembers its own letter and
its own before/after snapshots.

---

## 11. `ChangeFontSizeCommand.java` — concrete size command

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1 | Declares final concrete formatting command. | Command pattern for size controls. |
| 2 | Stores signed change amount. | Positive increases; negative decreases. |
| 4–5 | Constructor accepts receiver and amount. | Encapsulates font request. |
| 6–8 | Rejects zero because it can never change editor. | Avoids meaningless command. |
| 9 | Stores amount. | Data needed during execution. |
| 12–15 | Tells receiver to change size by amount. | Implements increase/decrease buttons. |
| 16 | Ends class. | Structural. |

Current UI uses `+2` and `-2`, but command supports any nonzero amount.

---

## 12. `ChangeColorCommand.java` — concrete color command

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1–2 | Import `Color` and null-check helper. | Color request data and validation. |
| 4 | Declares final concrete formatting command. | Command pattern for color controls. |
| 5 | Stores target color. | Command encapsulates requested color. |
| 7–10 | Constructor validates receiver through parent and rejects null color. | Keeps command valid. |
| 12–15 | Tells receiver to change its global text color. | Changes color of all text. |
| 16 | Ends class. | Structural. |

Undo needs no special color logic here. Parent command restores snapshot containing previous color.

---

## 13. `CommandManager.java` — invoker and history owner

`CommandManager` is Command-pattern invoker. UI sends commands to it rather than calling commands
directly.

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1–5 | Import listener support, double-ended queues, and null validation. | History stacks and UI notification. |
| 7 | Declares final manager. | Central command invoker. |
| 8 | Creates LIFO undo stack. | Most recent command undone first. |
| 9 | Creates LIFO redo stack. | Most recently undone command redone first. |
| 10 | Creates history-event helper. | Undo/Redo buttons track stack state. |
| 12–13 | Begin execution and reject null command. | Safe invoker API. |
| 14 | Execute command and continue only if state changed. | No-op commands do not pollute history. |
| 15 | Push successful command onto undo stack. | Makes action undoable. |
| 16 | Clear redo stack after new action. | New history branch invalidates old future. |
| 17 | Notify UI that available history changed. | Refreshes button enabled states. |
| 21–24 | Undo returns harmlessly when no command exists. | Disabled/empty undo is safe. |
| 25 | Pop newest command from undo stack. | LIFO history. |
| 26 | Ask command to restore its before-state. | Performs undo. |
| 27 | Push undone command onto redo stack. | Makes redo available. |
| 28 | Notify UI. | Updates buttons. |
| 31–34 | Redo returns harmlessly when no command exists. | Empty redo is safe. |
| 35 | Pop newest command from redo stack. | Chooses next redo action. |
| 36 | Execute command again; abstract base restores after-state. | Performs redo. |
| 37 | Return command to undo stack. | Redone action can be undone again. |
| 38 | Notify UI. | Updates buttons. |
| 41–47 | Report whether each stack contains a command. | Drives Undo/Redo enabled state. |
| 49–51 | Register history listener. | Frame observes invoker state. |
| 53–55 | Fire named history event. | Decouples manager from Swing buttons. |
| 56 | Ends class. | Structural. |

### Why two stacks work

After commands `A`, `B`, `C`:

```text
undo stack top -> C, B, A
redo stack     -> empty
```

After one undo:

```text
undo stack top -> B, A
redo stack top -> C
```

After redo, `C` returns to undo stack. After undo followed by new `D`, redo stack is cleared because
old `C` belongs to abandoned history branch.

---

## 14. `TextEditorFrame.java` — Swing UI and Command client

Frame is Command-pattern client: it decides which concrete command to create for each user action.

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1–14 | Import Swing controls and AWT layout/style classes. | Desktop UI implementation. |
| 16 | Declares final top-level frame. | Main application window. |
| 17 | Creates model receiver. | Target changed by commands. |
| 18 | Creates command invoker/history. | Executes and tracks commands. |
| 19–22 | Create text display, status label, Undo button, and Redo button. | Editor display and history controls. |
| 24–28 | Constructor sets title, close behavior, minimum size, and platform-managed location. | Usable application window. |
| 30 | Configure text area. | Editor presentation. |
| 31 | Put history controls at top. | Undo/redo requirement. |
| 32 | Put scrollable text display in center. | Displays growing text. |
| 33 | Put letter and formatting controls at bottom. | Required action buttons. |
| 35 | Listen to model changes and refresh text/formatting. | Commands become visible immediately. |
| 36 | Listen to history changes and refresh button states. | Undo/Redo availability remains accurate. |
| 37–39 | Perform initial refresh and size frame to contents. | Correct initial UI. |
| 42–48 | Make text area read-only, line-wrapped, padded, and lightly colored. | Input must come from letter buttons; long text remains readable. |
| 50–58 | Build history panel, connect Undo/Redo buttons to manager, add status label, return panel. | History commands routed through invoker. |
| 61–63 | Create controls container with spacing and outer padding. | UI organization. |
| 65 | Create 2-by-13 grid: exactly 26 slots. | One button for each English letter. |
| 66 | Loop from uppercase `A` through `Z`. | Generates complete alphabet. |
| 67 | Copy loop value for lambda capture. | Each listener remembers correct letter. |
| 68 | Create button labeled with current letter. | Visible letter controls. |
| 69–70 | Listener constructs `AddLetterCommand` and passes it to manager. | Command pattern; button never edits text directly. |
| 71–72 | Add button and finish loop. | Completes alphabet grid. |
| 74 | Create formatting row. | Groups size/color controls. |
| 75–76 | Add decrease and increase buttons using changes of two points. | Font-size requirement. |
| 77–80 | Add black, red, blue, and green buttons. | Text-color requirement. |
| 82–84 | Combine alphabet and formatting panels, then return controls. | Completes lower UI. |
| 87–92 | Helper creates size button whose listener submits `ChangeFontSizeCommand`. | Reuses Command wiring for A-/A+. |
| 94–100 | Helper creates colored button whose listener submits `ChangeColorCommand`. | Reuses Command wiring for every color. |
| 102–108 | Copy model text, font size, and color to text area; update status with size and character count. | Shows entire receiver state. |
| 110–113 | Enable buttons only when manager reports corresponding history available. | Clear undo/redo feedback. |
| 114 | Ends class. | Structural. |

### Important separation

This code does **not** do this inside a letter listener:

```java
textArea.append("A");
```

Instead it creates a command. That indirection is what makes every operation consistently undoable
and redoable.

---

## 15. `SimpleTextEditorTest.java` — executable verification

Tests use a small standalone harness, not JUnit. Any failed condition throws `AssertionError`; success
message prints only after every test passes.

| Line(s) | What code does | Requirement link |
|---|---|---|
| 1 | Imports `Color` for formatting tests. | Color-command verification. |
| 3–5 | Declare test utility and prevent instances. | Static test harness. |
| 7–13 | Run five test groups and print success. | Covers core requirements. |
| 16–21 | Execute H and I commands, then confirm text is `HI`. | Letter append and invoker execution. |
| 23–29 | Undo twice, redo twice, and verify each resulting text. | Full letter history behavior. |
| 32–40 | Execute size and blue-color commands, then verify changed formatting. | Formatting commands. |
| 42–49 | Undo and redo both formatting changes. | Formatting history. |
| 52–60 | Undo A, execute B, verify old redo is cleared and result is B. | Correct branching history. |
| 63–70 | Reach maximum size, issue no-op increase, undo, and confirm no-op was not stored. | Font bound and clean history. |
| 73–77 | Verify invalid letter, zero size change, and null color are rejected. | Defensive construction. |
| 79–86 | Helper passes only when supplied invalid action throws expected exception. | Validation test mechanism. |
| 88–92 | Generic assertion helper throws useful message on failure. | Test reporting. |
| 93 | Ends class. | Structural. |

### What tests do not cover

- They do not open or visually inspect Swing window.
- They do not click all 26 actual Swing buttons.
- They do not test every color constant from UI.
- They verify command/model behavior headlessly, which keeps automated builds reliable.

---

## 16. `build.ps1` — build and test automation

| Line(s) | What script does | Requirement link |
|---|---|---|
| 1 | Makes PowerShell stop on errors. | Reliable build failure. |
| 3–4 | Find project and repository directories. | Location-independent script. |
| 5 | Select `out/simple-text-editor` as build directory. | All build artifacts go under requested `out` folder. |
| 6 | Select test-result file inside output directory. | Test output also goes under `out`. |
| 8 | Create output directory when missing. | First build works. |
| 9 | Collect all Java source paths from editor directory. | Complete compilation. |
| 11–12 | Compile UTF-8 sources into output directory; fail on compiler error. | Produces `.class` artifacts only in `out`. |
| 14–16 | Run tests in headless mode, copy console output to `test-results.txt`, fail if tests fail. | Automated verification and saved results. |
| 18 | Print artifact location. | Clear build handoff. |

Run from repository root:

```powershell
& '.\ Simple Text Editor [Command]\build.ps1'
```

Then launch compiled application:

```powershell
java -cp out/simple-text-editor Main
```

---

## 17. Full end-to-end example

Assume editor starts empty at 20-point black text.

1. User clicks **H**.
2. Frame creates `AddLetterCommand('H')`.
3. Manager executes it and stores it on undo stack.
4. Command captures `("", 20, BLACK)` before-state.
5. Model appends H.
6. Command captures `("H", 20, BLACK)` after-state.
7. User clicks **Red**.
8. Frame creates `ChangeColorCommand(RED)`.
9. Manager executes and stores it.
10. Model becomes `("H", 20, RED)`.
11. User clicks **A+**.
12. Frame creates `ChangeFontSizeCommand(+2)`.
13. Model becomes `("H", 22, RED)`.

Undo sequence:

1. First Undo restores `("H", 20, RED)`.
2. Second Undo restores `("H", 20, BLACK)`.
3. Third Undo restores `("", 20, BLACK)`.

Redo sequence restores H, red color, then 22-point size in same order.

## 18. Why formatting applies to all text

Model does not store formatting separately for each character. It stores:

```text
one text string + one font size + one color
```

`refreshEditor()` applies model font and foreground color to whole `JTextArea`. Therefore changing
color or size affects every existing letter and every future letter until formatting changes again.

## 19. Small but important Java ideas used

- `interface`: defines operations all commands provide.
- `abstract class`: provides shared implementation while leaving `apply()` to subclasses.
- `extends`: concrete commands reuse abstract command history logic.
- `implements`: abstract command fulfills `EditorCommand` contract.
- `final class`: prevents unintended subclassing.
- `record`: compact immutable data carrier with value-based equality.
- `Deque`: supports efficient stack operations through `push` and `pop`.
- Lambda: concise Swing action or property-change listener.
- `PropertyChangeSupport`: notification mechanism keeping model/manager independent from frame widgets.
- `Objects.requireNonNull`: immediate validation with clear cause.
- Swing Event Dispatch Thread: dedicated thread for Swing construction and updates.

## 20. One-sentence responsibility map

- `Main`: start UI safely on Swing thread.
- `TextEditorFrame`: display UI and create commands from button clicks.
- `TextEditorModel`: hold and modify editor text, size, and color.
- `EditorState`: represent one immutable complete state.
- `EditorCommand`: define executable and undoable request.
- `AbstractEditorCommand`: capture snapshots and implement undo/redo mechanics.
- `AddLetterCommand`: append one letter.
- `ChangeFontSizeCommand`: adjust global font size.
- `ChangeColorCommand`: adjust global text color.
- `CommandManager`: execute commands and manage undo/redo stacks.
- `SimpleTextEditorTest`: verify command, history, formatting, limits, and validation behavior.
- `build.ps1`: compile and test into `out/simple-text-editor`.

## 21. Core design-pattern lesson

Without Command pattern, every Swing listener would directly modify UI and require custom undo code.
With Command pattern, each action is an object containing everything needed to execute and reverse
request. `CommandManager` treats all actions uniformly, so letter, size, and color operations share
one undo/redo system.
