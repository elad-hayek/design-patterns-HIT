import javax.swing.JComponent;
import javax.swing.JLabel;
import java.util.List;
import java.util.Random;

public final class CommunityState implements LottoState {
    @Override
    public String getName() {
        return "Community";
    }

    @Override
    public String getDescription() {
        return "Generates 6 unique numbers from 1 through 42.";
    }

    @Override
    public JComponent createOptionsComponent() {
        UIComposite options = UIComposite.row(8);
        options.add(new UILeaf(new JLabel("Range: 1 - 42")));
        options.add(new UILeaf(new JLabel("Numbers: 6")));
        return options.build();
    }

    @Override
    public List<Integer> generateNumbers() {
        return LottoNumberGenerator.generate(1, 42, 6, new Random());
    }
}
