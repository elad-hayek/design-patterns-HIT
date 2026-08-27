import java.awt.Color;

public final class SimpleTextEditorTest {
    private SimpleTextEditorTest() {
    }

    public static void main(String[] args) {
        testLetterCommandsAndHistory();
        testFormattingCommandsAndHistory();
        testRedoClearedByNewCommand();
        testFontSizeLimitsDoNotPolluteHistory();
        testValidation();
        System.out.println("All Simple Text Editor tests passed.");
    }

    private static void testLetterCommandsAndHistory() {
        TextEditorModel editor = new TextEditorModel();
        CommandManager manager = new CommandManager();
        manager.execute(new AddLetterCommand(editor, 'H'));
        manager.execute(new AddLetterCommand(editor, 'I'));
        check("HI".equals(editor.getText()), "Letter commands must append text.");

        manager.undo();
        check("H".equals(editor.getText()), "Undo must remove latest letter.");
        manager.undo();
        check("".equals(editor.getText()), "Second undo must remove first letter.");
        manager.redo();
        manager.redo();
        check("HI".equals(editor.getText()), "Redo must reapply letters in order.");
    }

    private static void testFormattingCommandsAndHistory() {
        TextEditorModel editor = new TextEditorModel();
        CommandManager manager = new CommandManager();
        int initialSize = editor.getFontSize();

        manager.execute(new ChangeFontSizeCommand(editor, 2));
        manager.execute(new ChangeColorCommand(editor, Color.BLUE));
        check(editor.getFontSize() == initialSize + 2, "Font size command failed.");
        check(Color.BLUE.equals(editor.getColor()), "Color command failed.");

        manager.undo();
        check(Color.BLACK.equals(editor.getColor()), "Color undo failed.");
        manager.undo();
        check(editor.getFontSize() == initialSize, "Font size undo failed.");
        manager.redo();
        manager.redo();
        check(editor.getFontSize() == initialSize + 2, "Font size redo failed.");
        check(Color.BLUE.equals(editor.getColor()), "Color redo failed.");
    }

    private static void testRedoClearedByNewCommand() {
        TextEditorModel editor = new TextEditorModel();
        CommandManager manager = new CommandManager();
        manager.execute(new AddLetterCommand(editor, 'A'));
        manager.undo();
        check(manager.canRedo(), "Undo must make redo available.");
        manager.execute(new AddLetterCommand(editor, 'B'));
        check(!manager.canRedo(), "New command must clear redo history.");
        check("B".equals(editor.getText()), "New history branch has wrong text.");
    }

    private static void testFontSizeLimitsDoNotPolluteHistory() {
        TextEditorModel editor = new TextEditorModel();
        CommandManager manager = new CommandManager();
        manager.execute(new ChangeFontSizeCommand(editor, 100));
        check(editor.getFontSize() == TextEditorModel.MAX_FONT_SIZE, "Maximum font size failed.");
        manager.execute(new ChangeFontSizeCommand(editor, 2));
        manager.undo();
        check(editor.getFontSize() == 20, "No-op command must not enter undo history.");
    }

    private static void testValidation() {
        expectFailure(() -> new AddLetterCommand(new TextEditorModel(), '1'));
        expectFailure(() -> new ChangeFontSizeCommand(new TextEditorModel(), 0));
        expectFailure(() -> new ChangeColorCommand(new TextEditorModel(), null));
    }

    private static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected failure.");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // Expected.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
