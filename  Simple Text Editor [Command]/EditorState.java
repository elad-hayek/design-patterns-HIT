import java.awt.Color;
import java.util.Objects;

public record EditorState(String text, int fontSize, Color color) {
    public EditorState {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(color, "color");
    }
}
