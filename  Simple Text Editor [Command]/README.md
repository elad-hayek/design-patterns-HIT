# Simple Text Editor (Command Pattern)

Swing application demonstrating Command pattern. Every letter and formatting action is an
undoable command managed by `CommandManager`.

## Build and test

From repository root:

```powershell
& '.\ Simple Text Editor [Command]\build.ps1'
```

Compiled classes and test output are written to `out/simple-text-editor`.

## Run

```powershell
java -cp out/simple-text-editor Main
```
