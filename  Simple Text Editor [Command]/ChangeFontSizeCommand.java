public final class ChangeFontSizeCommand extends AbstractEditorCommand {
    private final int amount;

    public ChangeFontSizeCommand(TextEditorModel editor, int amount) {
        super(editor);
        if (amount == 0) {
            throw new IllegalArgumentException("Font size change cannot be zero.");
        }
        this.amount = amount;
    }

    @Override
    protected void apply() {
        editor.changeFontSize(amount);
    }
}
