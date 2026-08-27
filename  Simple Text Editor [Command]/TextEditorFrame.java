import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public final class TextEditorFrame extends JFrame {
    private final TextEditorModel editor = new TextEditorModel();
    private final CommandManager commandManager = new CommandManager();
    private final JTextArea textArea = new JTextArea();
    private final JLabel status = new JLabel();
    private final JButton undoButton = new JButton("Undo");
    private final JButton redoButton = new JButton("Redo");

    public TextEditorFrame() {
        super("Simple Text Editor - Command Pattern");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720, 500));
        setLocationByPlatform(true);

        configureTextArea();
        add(createHistoryPanel(), BorderLayout.NORTH);
        add(new JScrollPane(textArea), BorderLayout.CENTER);
        add(createControls(), BorderLayout.SOUTH);

        editor.addPropertyChangeListener(event -> refreshEditor());
        commandManager.addPropertyChangeListener(event -> refreshHistoryButtons());
        refreshEditor();
        refreshHistoryButtons();
        pack();
    }

    private void configureTextArea() {
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMargin(new java.awt.Insets(16, 16, 16, 16));
        textArea.setBackground(new Color(250, 250, 250));
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        undoButton.addActionListener(event -> commandManager.undo());
        redoButton.addActionListener(event -> commandManager.redo());
        panel.add(undoButton);
        panel.add(redoButton);
        status.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(status);
        return panel;
    }

    private JPanel createControls() {
        JPanel controls = new JPanel(new BorderLayout(8, 8));
        controls.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel letters = new JPanel(new GridLayout(2, 13, 4, 4));
        for (char letter = 'A'; letter <= 'Z'; letter++) {
            char selectedLetter = letter;
            JButton button = new JButton(String.valueOf(letter));
            button.addActionListener(event ->
                    commandManager.execute(new AddLetterCommand(editor, selectedLetter)));
            letters.add(button);
        }

        JPanel formatting = new JPanel(new FlowLayout(FlowLayout.CENTER));
        formatting.add(fontButton("A-", -2));
        formatting.add(fontButton("A+", 2));
        formatting.add(colorButton("Black", Color.BLACK));
        formatting.add(colorButton("Red", new Color(190, 32, 38)));
        formatting.add(colorButton("Blue", new Color(30, 90, 180)));
        formatting.add(colorButton("Green", new Color(25, 130, 70)));

        controls.add(letters, BorderLayout.CENTER);
        controls.add(formatting, BorderLayout.SOUTH);
        return controls;
    }

    private JButton fontButton(String label, int amount) {
        JButton button = new JButton(label);
        button.addActionListener(event ->
                commandManager.execute(new ChangeFontSizeCommand(editor, amount)));
        return button;
    }

    private JButton colorButton(String label, Color color) {
        JButton button = new JButton(label);
        button.setForeground(color);
        button.addActionListener(event ->
                commandManager.execute(new ChangeColorCommand(editor, color)));
        return button;
    }

    private void refreshEditor() {
        textArea.setText(editor.getText());
        textArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, editor.getFontSize()));
        textArea.setForeground(editor.getColor());
        status.setText("Font: " + editor.getFontSize() + " pt  |  Characters: "
                + editor.getText().length());
    }

    private void refreshHistoryButtons() {
        undoButton.setEnabled(commandManager.canUndo());
        redoButton.setEnabled(commandManager.canRedo());
    }
}
