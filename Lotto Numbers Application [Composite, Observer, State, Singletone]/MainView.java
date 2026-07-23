import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.stream.Collectors;

public final class MainView {
    private final UIEventPublisher events = new UIEventPublisher();
    private final JPanel root = new JPanel(new BorderLayout(10, 10));
    private final JPanel stateOptions = new JPanel(new BorderLayout());
    private final JLabel editionLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel descriptionLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel resultLabel = new JLabel("Press Generate", SwingConstants.CENTER);
    private final JButton generateButton = new JButton("Generate");
    private final JButton switchButton = new JButton();
    private UIEvent switchEvent = UIEvent.UPGRADE;

    public MainView() {
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setPreferredSize(new Dimension(680, 300));

        JLabel title = new JLabel("Lotto Numbers", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        editionLabel.setFont(editionLabel.getFont().deriveFont(Font.BOLD, 16f));
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 28f));

        UIComposite header = UIComposite.column(4)
                .add(new UILeaf(title))
                .add(new UILeaf(editionLabel))
                .add(new UILeaf(descriptionLabel));

        UIComposite center = UIComposite.column(8)
                .add(new UILeaf(stateOptions))
                .add(new UILeaf(resultLabel));

        UIComposite actions = UIComposite.row(10)
                .add(new UILeaf(generateButton))
                .add(new UILeaf(switchButton));

        root.add(header.build(), BorderLayout.NORTH);
        root.add(center.build(), BorderLayout.CENTER);
        root.add(actions.build(), BorderLayout.SOUTH);

        generateButton.addActionListener(ignored -> events.notifyObservers(UIEvent.GENERATE));
        switchButton.addActionListener(ignored -> events.notifyObservers(switchEvent));
    }

    public JComponent getRoot() {
        return root;
    }

    public void addObserver(UIEventObserver observer) {
        events.addObserver(observer);
    }

    public void showState(LottoState state) {
        editionLabel.setText(state.getName() + " edition");
        descriptionLabel.setText(state.getDescription());
        stateOptions.removeAll();
        stateOptions.add(state.createOptionsComponent(), BorderLayout.CENTER);
        boolean community = state instanceof CommunityState;
        switchEvent = community ? UIEvent.UPGRADE : UIEvent.USE_COMMUNITY;
        switchButton.setText(community ? "Upgrade to Professional" : "Use Community");
        resultLabel.setText("Press Generate");
        root.revalidate();
        root.repaint();
    }

    public void showNumbers(List<Integer> numbers) {
        resultLabel.setText(numbers.stream()
                .map(String::valueOf)
                .collect(Collectors.joining("   ")));
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(root, message, "Cannot generate numbers",
                JOptionPane.ERROR_MESSAGE);
    }
}
