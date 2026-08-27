public final class AddLetterCommand extends AbstractEditorCommand {
    private final char letter;

    public AddLetterCommand(TextEditorModel editor, char letter) {
        super(editor);
        if (!Character.isLetter(letter)) {
            throw new IllegalArgumentException("A letter is required.");
        }
        this.letter = letter;
    }

    @Override
    protected void apply() {
        editor.append(String.valueOf(letter));
    }
}
