# Morse Code Translator: Application-Flow and Line-by-Line Guide

## 1. What the assignment asks for

The prompt has four main requirements:

1. Build a utility application inside the Morse application directory.
2. Let the user enter ordinary text.
3. Display that text translated to Morse code.
4. Implement the **Flyweight** design pattern.
5. Put compiled files and test output in the repository's `out` folder.

This project maps those requirements as follows:

- Swing UI: `MorseApplication`.
- Program entry point: `Main`.
- Flyweight object: `MorseSymbol`.
- Flyweight factory and cache: `MorseSymbolFactory`.
- Translation logic: `MorseTranslator`.
- Verification: `MorseApplicationTest`.
- Output-directory build process: `build.ps1`.

## 2. Application flow

### Startup

1. Java calls `Main.main`.
2. `Main` delegates to `MorseApplication.main`.
3. `MorseApplication.main` schedules UI creation on Swing's Event Dispatch Thread.
4. A `MorseApplication` object creates one `MorseSymbolFactory` and gives it to one `MorseTranslator`.
5. `show()` constructs the input area, read-only output area, and Translate button.
6. Swing displays the completed window.

### Translation

1. User enters text and clicks **Translate**, or presses Enter because Translate is the default button.
2. Action listener reads input text and passes it to `MorseTranslator.translate(...)`.
3. Translator visits each character.
4. Whitespace ends the current word.
5. For every non-whitespace character, translator asks `MorseSymbolFactory` for a symbol.
6. Factory normalizes letters to uppercase and checks its cache.
7. If symbol already exists, factory returns existing `MorseSymbol`; otherwise it creates and caches one.
8. Translator joins letters with spaces and words with ` / `.
9. UI displays resulting Morse code.
10. Unsupported input produces an error dialog instead of crashing the application.

Example:

```text
Input:  Hello 123
Output: .... . .-.. .-.. --- / .---- ..--- ...--
```

## 3. Flyweight pattern in this project

Flyweight reduces repeated objects by separating shared **intrinsic state** from changing
**extrinsic state**.

- `MorseSymbol` is the flyweight. Its character and Morse code never change.
- `MorseSymbolFactory` owns flyweights and guarantees one cached object per normalized character.
- `MorseTranslator` is the client. It supplies extrinsic state: current input string, character
  position, word boundaries, and output order.
- `DEFINITIONS` is shared reference data used to create flyweights lazily.

For input `AAAAA`, a non-Flyweight design could create five equivalent `A` objects. This design
creates one `MorseSymbol('A', ".-")` and returns the same object five times.

```text
MorseTranslator
    -> asks factory for 'A'
        -> cache miss: create and store MorseSymbol('A', ".-")
    -> asks factory for 'A' again
        -> cache hit: return same object
```

The cache is per `MorseSymbolFactory`. `MorseApplication` creates one factory for its translator,
so every translation performed during that application session shares the same symbol objects.

## 4. Reading conventions

- Line numbers match current source files.
- Blank lines only separate logical sections and have no runtime effect.
- Some Java statements span multiple physical lines; related lines are explained together.
- “Prompt link” states why the code exists relative to the assignment.

---

## 5. `Main.java` — program entry

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Declares `Main` as public and final. | Provides conventional application entry class. |
| 2–3 | Private constructor prevents creating meaningless `Main` objects. | Class contains only static startup behavior. |
| 5 | Declares JVM entry method. | Starts requested utility. |
| 6 | Delegates startup to `MorseApplication.main(args)`. | Connects entry point to Swing UI. |
| 7–8 | Ends method and class. | Structural. |

---

## 6. `MorseSymbol.java` — Flyweight object

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1–4 | Documents class as immutable shared Flyweight state. | Names intended pattern role. |
| 5 | Declares final class so symbol behavior cannot be changed through subclasses. | Keeps Flyweight predictable. |
| 6 | Stores represented character, such as `A`. | Intrinsic shared state. |
| 7 | Stores Morse representation, such as `.-`. | Intrinsic shared state. |
| 9 | Declares package-private constructor. Only classes in same package, principally factory, can create symbols. | Encourages creation through Flyweight factory. |
| 10–11 | Saves character and code once. Both fields are final. | Makes Flyweight immutable and safe to share. |
| 14–16 | Returns represented character. | Exposes intrinsic state without mutation. |
| 18–20 | Returns Morse code. | Translator consumes Flyweight data. |
| 21 | Ends class. | Structural. |

`MorseSymbol` contains no input position or word information. Those values differ for each use and
therefore remain extrinsic state in `MorseTranslator`.

---

## 7. `MorseSymbolFactory.java` — Flyweight creation and reuse

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1–3 | Imports unmodifiable-map support, hash maps, and map interface. | Data structures store Morse definitions and cached Flyweights. |
| 5 | Documents factory's reuse guarantee. | Identifies Flyweight factory role. |
| 6 | Declares final factory class. | Centralizes symbol creation rules. |
| 7 | Creates one static Morse definition table when class loads. | Shared mapping for every factory. |
| 8 | Creates cache from normalized character to `MorseSymbol`. | Core Flyweight object pool. |
| 10 | Begins symbol lookup. | Client access point for Flyweights. |
| 11 | Converts letters to uppercase. `a` and `A` therefore use one cache key. | Maximizes reuse and supports case-insensitive translation. |
| 12 | Looks up Morse text in static definitions. | Validates supported character and finds intrinsic code. |
| 13–15 | Throws clear error when character has no definition. | UI can report unsupported text. |
| 16–17 | `computeIfAbsent` returns cached symbol or creates exactly one on first request. | Actual Flyweight creation/reuse mechanism. |
| 18 | Ends lookup method. | Structural. |
| 20–22 | Returns current number of cached Flyweights. | Lets tests verify reuse. |
| 24–26 | Reports whether a character exists in definitions, using same uppercase normalization. | Provides non-creating capability check. |
| 28–29 | Starts definition-table construction using temporary mutable map. | Initializes supported International Morse alphabet. |
| 30–34 | Adds Morse definitions for `A` through `Z`. Array position matches character position. | Supports alphabetic input. |
| 35–38 | Adds Morse definitions for digits `0` through `9`. | Supports numeric input. |
| 39–56 | Adds standard punctuation definitions individually. | Supports common punctuation. |
| 57 | Wraps definition map as unmodifiable before sharing it. | Prevents accidental mapping changes. |
| 60 | Declares helper for adding parallel character/code sequences. | Avoids repetitive letter and digit insertion code. |
| 61–63 | Iterates through characters and stores matching code at same index. | Builds definition map. |
| 64–65 | Ends helper and class. | Structural. |

Important distinction:

- `DEFINITIONS` maps characters to raw code strings.
- `cache` maps only requested characters to actual `MorseSymbol` Flyweights.

This is lazy creation: symbols are not instantiated until translator first encounters them.

---

## 8. `MorseTranslator.java` — Flyweight client and text conversion

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1–2 | Imports list classes. | Translator collects words and symbols in order. |
| 4 | Documents input text as extrinsic Flyweight state. | Explains pattern separation. |
| 5 | Declares final translator. | Encapsulates conversion algorithm. |
| 6 | Stores factory used for every character lookup. | Connects client to Flyweight pool. |
| 8 | Constructor accepts factory dependency. | Makes sharing explicit and testable. |
| 9–11 | Rejects null factory. | Translator cannot function without Flyweight provider. |
| 12 | Stores valid factory. | Reuses same cache over multiple translations. |
| 15 | Begins text translation. | Implements utility's main behavior. |
| 16–18 | Rejects null text with clear exception. | Input validation. |
| 20 | Creates list of completed Morse words. | Preserves extrinsic word order. |
| 21 | Creates list of Morse codes in current word. | Preserves extrinsic character order. |
| 22–23 | Iterates through input and reads each character. | Converts all user text. |
| 24–25 | Any Java whitespace ends current word. | Handles spaces, tabs, and line breaks. |
| 26–28 | Non-whitespace character goes through factory; returned Flyweight supplies code. | Uses Flyweight instead of constructing symbols directly. |
| 30 | Finishes final word because input may not end in whitespace. | Prevents last word from being lost. |
| 31 | Joins Morse words with ` / `. | Produces readable word separation. |
| 34 | Declares helper receiving current extrinsic collections. | Isolates word-finalization logic. |
| 35 | Ignores empty word. Consecutive whitespace does not create repeated `/`. | Normalizes whitespace cleanly. |
| 36 | Joins symbols with one space and appends completed word. | Produces standard readable character separation. |
| 37 | Clears list so same object can collect next word. | Moves translation to next word. |
| 38–40 | Ends condition, helper, and class. | Structural. |

For `SOS SOS`, factory cache contains only `S` and `O`, even though translator processes six
non-space character occurrences.

---

## 9. `MorseApplication.java` — Swing user interface

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1–14 | Imports Swing controls and AWT layout/style classes. | Builds desktop utility UI. |
| 16 | Declares final application class. | Owns running translator screen. |
| 17 | Creates one factory and injects it into one translator. | Maintains Flyweight cache across button clicks. |
| 19–21 | Schedules application creation on Swing Event Dispatch Thread. | Correct thread for Swing UI work. |
| 23 | Starts private UI-construction method. | Builds and displays screen. |
| 24–25 | Creates window and exits process when it closes. | Desktop application lifecycle. |
| 27–28 | Creates root panel with gaps and padding. | Main UI structure. |
| 30–32 | Creates and styles centered title. | Identifies utility. |
| 34–36 | Creates multiline, word-wrapped input area. | User enters source text. |
| 37–41 | Creates read-only, wrapped, monospaced output area. | Displays Morse result clearly. |
| 43–46 | Stacks labeled input and output sections in center. | Organizes translation workflow. |
| 48 | Creates Translate button. | User triggers conversion. |
| 49 | Registers action listener for clicks. | Connects UI event to translator. |
| 50–52 | Reads input, translates it, displays result, and moves output view to start. | Fulfills main functional requirement. |
| 53–56 | Catches invalid-character errors and displays dialog. | User-friendly failure handling. |
| 58 | Makes Translate window's default button. | Enter key can trigger conversion. |
| 59 | Places button below fields. | Completes main layout. |
| 61–65 | Installs root, sizes window, enforces usable minimum, centers it, and shows it. | Displays finished application. |
| 68 | Declares helper for a labeled text area. | Reuses UI construction. |
| 69–72 | Builds panel with label above scrollable text area and returns it. | Both input and output support scrolling. |
| 73–74 | Ends helper and class. | Structural. |

UI depends on `MorseTranslator`, not on Morse tables or individual `MorseSymbol` construction.
This keeps presentation separate from Flyweight mechanics.

---

## 10. `MorseApplicationTest.java` — executable verification

This is a dependency-free test harness. It throws `AssertionError` on failure and prints success
only when every check passes.

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1–3 | Declares non-instantiable test utility class. | Tests run through static methods. |
| 5–10 | Runs translation, punctuation, Flyweight, and validation tests, then prints success. | Verifies main requirements. |
| 13–20 | Checks `SOS`, mixed letters/digits, and lowercase input. | Verifies basic translation and normalization. |
| 22–27 | Checks newline as word separator, punctuation, and whitespace-only input. | Verifies formatting edge cases. |
| 29–30 | Creates factory used for direct identity tests. | Isolates Flyweight behavior. |
| 31–33 | Requests `A` and `a`, then compares with `==`. | Proves same Flyweight object is reused after normalization. |
| 35–38 | Translates five `A` characters and checks cache size remains one. | Proves repeated input does not create repeated symbol objects. |
| 39–41 | Adds `B` occurrences and checks cache size becomes exactly two. | Proves one cached Flyweight per distinct character. |
| 44–49 | Confirms null factory, null text, and unsupported Hebrew character fail. | Verifies defensive validation. |
| 51–58 | Runs action expected to throw `IllegalArgumentException`; fails if it does not. | Reusable negative-test helper. |
| 60–64 | Throws `AssertionError` when supplied condition is false. | Reusable assertion helper. |
| 65 | Ends test class. | Structural. |

### What tests do not cover

- Swing window rendering is not visually tested.
- Button click and dialog behavior are not automated.
- Every punctuation mapping is not checked individually.
- Cache is designed for application's single UI thread; concurrent factory access is not tested.

These are coverage observations, not evidence that code is wrong.

---

## 11. `build.ps1` — build, tests, and output artifacts

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Makes PowerShell stop on command errors. | Prevents misleading successful build. |
| 3 | Gets source directory from script's own location. | Script works regardless of current directory. |
| 4 | Gets repository directory one level above project. | Locates shared `out` folder. |
| 5 | Selects `out/mors-application` for compiled artifacts. | Direct output-folder requirement. |
| 6 | Selects `test-results.txt` inside same output directory. | Direct test-output requirement. |
| 8 | Creates output directory if missing. | Prepares clean destination path without requiring manual setup. |
| 9 | Collects every Java source path in project directory. | Prepares complete compilation. |
| 11 | Compiles UTF-8 Java sources into output directory. | Keeps `.class` files out of source directory. |
| 12 | Throws explicit error if compiler returns failure status. | Stops failed build. |
| 14 | Runs tests and writes their console output to `test-results.txt`. | Persists requested test output under `out`. |
| 15 | Throws explicit error if tests fail. | Makes build status reliable. |
| 17 | Prints artifact directory for user. | Makes output easy to find. |

After a successful build, directory contains:

```text
out/mors-application/
    Main.class
    MorseApplication.class
    MorseApplicationTest.class
    MorseSymbol.class
    MorseSymbolFactory.class
    MorseTranslator.class
    test-results.txt
```

`.class` files are JVM bytecode generated from `.java` sources. They are build artifacts, not
additional handwritten logic. Source of truth remains Java files in application directory.

---

## 12. `README.md` — usage documentation

| Line(s) | What text does | Prompt link |
|---|---|---|
| 1 | Names utility. | Project identity. |
| 3–4 | Summarizes input/output behavior and word separator. | Functional overview. |
| 6 | Starts Flyweight section. | Pattern requirement. |
| 8 | Names `MorseSymbol` as immutable Flyweight. | Pattern participant. |
| 9 | Explains factory creation and reuse. | Pattern participant. |
| 10 | Explains translator's client role. | Pattern participant. |
| 12–19 | Shows build and run commands. | User operation. |
| 21 | States artifact and result location. | Output-folder requirement. |

## 13. End-to-end example with cache state

Assume application has just started and user enters `ABBA A`:

1. Cache begins empty: `{}`.
2. Translator requests `A`; factory creates `MorseSymbol('A', ".-")`.
3. Cache becomes `{A}`.
4. Translator requests `B`; factory creates `MorseSymbol('B', "-...")`.
5. Cache becomes `{A, B}`.
6. Next `B` returns existing cached object.
7. Next `A` returns existing cached object.
8. Space ends first word.
9. Final `A` again returns existing cached object.
10. Translator displays `.- -... -... .- / .-`.
11. Cache still contains exactly two `MorseSymbol` objects.

If user next translates `CAB`, only `C` is new. Cache grows to `{A, B, C}` and earlier symbols
remain reusable.

## 14. Why this is Flyweight, not only a lookup table

A lookup table alone would map each character directly to a string. This implementation also has:

1. A dedicated shared object type, `MorseSymbol`.
2. A factory controlling object construction.
3. A cache returning identical object instances for identical normalized keys.
4. A client that keeps changing input position and order outside shared objects.
5. Identity-based tests proving object reuse with `==`.

Those parts establish the Flyweight pattern explicitly.

## 15. One-sentence responsibility map

- `Main`: provide conventional JVM entry point.
- `MorseApplication`: construct UI and connect user actions to translation.
- `MorseTranslator`: parse text, preserve order, and format Morse output.
- `MorseSymbolFactory`: validate characters and create/reuse Flyweights.
- `MorseSymbol`: hold immutable intrinsic character/code state.
- `MorseApplicationTest`: verify translation, validation, and object reuse.
- `build.ps1`: compile, run tests, and place all generated output under `out`.
- `README.md`: give short build and run instructions.

## 16. Build and run commands

From repository root:

```powershell
& '.\Mors Application [Flyweight, Composite, Singleton, Observer]\build.ps1'
java -cp .\out\mors-application Main
```

Successful test output:

```text
All Morse application tests passed.
```
