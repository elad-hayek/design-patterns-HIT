# Morse Code Translator

Desktop Java/Swing utility. Enter text, press **Translate**, and see International
Morse code. Spaces or line breaks between words appear as `/`.

## Flyweight pattern

- `MorseSymbol` is immutable flyweight holding intrinsic character/code data.
- `MorseSymbolFactory` creates each requested symbol once and reuses it.
- `MorseTranslator` supplies extrinsic input text and composes output from shared symbols.

## Build, test, run

From this directory:

```powershell
.\build.ps1
java -cp ..\out\mors-application Main
```

Compiled classes and `test-results.txt` go to `../out/mors-application`.
