import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public final class MorseApplication {
    private final MorseTranslator translator = new MorseTranslator(new MorseSymbolFactory());

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MorseApplication().show());
    }

    private void show() {
        JFrame frame = new JFrame("Morse Code Translator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Text to Morse Code", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        root.add(title, BorderLayout.NORTH);

        JTextArea input = new JTextArea(6, 48);
        input.setLineWrap(true);
        input.setWrapStyleWord(true);
        JTextArea output = new JTextArea(6, 48);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));

        JPanel fields = new JPanel(new GridLayout(2, 1, 0, 10));
        fields.add(labeledArea("Enter text", input));
        fields.add(labeledArea("Morse code", output));
        root.add(fields, BorderLayout.CENTER);

        JButton translate = new JButton("Translate");
        translate.addActionListener(ignored -> {
            try {
                output.setText(translator.translate(input.getText()));
                output.setCaretPosition(0);
            } catch (IllegalArgumentException error) {
                JOptionPane.showMessageDialog(frame, error.getMessage(),
                        "Cannot translate", JOptionPane.ERROR_MESSAGE);
            }
        });
        frame.getRootPane().setDefaultButton(translate);
        root.add(translate, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.pack();
        frame.setMinimumSize(new Dimension(640, 430));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JPanel labeledArea(String label, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }
}
