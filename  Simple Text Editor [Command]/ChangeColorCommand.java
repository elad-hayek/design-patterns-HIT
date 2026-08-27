import java.awt.Color;
import java.util.Objects;

public final class ChangeColorCommand extends AbstractEditorCommand {
    private final Color color;

    public ChangeColorCommand(TextEditorModel editor, Color color) {
        super(editor);
        this.color = Objects.requireNonNull(color, "color");
    }

    @Override
    protected void apply() {
        editor.changeColor(color);
    }
}
