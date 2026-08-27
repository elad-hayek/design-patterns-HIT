import java.util.Objects;

public abstract class AbstractEditorCommand implements EditorCommand {
    protected final TextEditorModel editor;
    private EditorState before;
    private EditorState after;

    protected AbstractEditorCommand(TextEditorModel editor) {
        this.editor = Objects.requireNonNull(editor, "editor");
    }

    @Override
    public final boolean execute() {
        if (after != null) {
            editor.restore(after);
            return true;
        }

        before = editor.snapshot();
        apply();
        after = editor.snapshot();
        return !before.equals(after);
    }

    @Override
    public final void undo() {
        if (before != null) {
            editor.restore(before);
        }
    }

    protected abstract void apply();
}
