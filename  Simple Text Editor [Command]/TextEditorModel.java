import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

public final class TextEditorModel {
    public static final int MIN_FONT_SIZE = 10;
    public static final int MAX_FONT_SIZE = 48;

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private String text = "";
    private int fontSize = 20;
    private Color color = Color.BLACK;

    public String getText() {
        return text;
    }

    public int getFontSize() {
        return fontSize;
    }

    public Color getColor() {
        return color;
    }

    public void append(String value) {
        Objects.requireNonNull(value, "value");
        restore(new EditorState(text + value, fontSize, color));
    }

    public void changeFontSize(int amount) {
        int newSize = Math.max(MIN_FONT_SIZE, Math.min(MAX_FONT_SIZE, fontSize + amount));
        restore(new EditorState(text, newSize, color));
    }

    public void changeColor(Color newColor) {
        restore(new EditorState(text, fontSize, Objects.requireNonNull(newColor, "newColor")));
    }

    public EditorState snapshot() {
        return new EditorState(text, fontSize, color);
    }

    public void restore(EditorState state) {
        Objects.requireNonNull(state, "state");
        EditorState oldState = snapshot();
        text = state.text();
        fontSize = state.fontSize();
        color = state.color();
        changes.firePropertyChange("state", oldState, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }
}
