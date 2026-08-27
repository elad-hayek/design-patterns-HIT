public interface EditorCommand {
    boolean execute();

    void undo();
}
