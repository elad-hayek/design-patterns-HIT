import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public final class CommandManager {
    private final Deque<EditorCommand> undoStack = new ArrayDeque<>();
    private final Deque<EditorCommand> redoStack = new ArrayDeque<>();
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

    public void execute(EditorCommand command) {
        Objects.requireNonNull(command, "command");
        if (command.execute()) {
            undoStack.push(command);
            redoStack.clear();
            notifyHistoryChanged();
        }
    }

    public void undo() {
        if (!canUndo()) {
            return;
        }
        EditorCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        notifyHistoryChanged();
    }

    public void redo() {
        if (!canRedo()) {
            return;
        }
        EditorCommand command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        notifyHistoryChanged();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    private void notifyHistoryChanged() {
        changes.firePropertyChange("history", null, null);
    }
}
