import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Random;

public final class ProfessionalState implements LottoState {
    private final JSpinner minimumInput = new JSpinner(new SpinnerNumberModel(1, 1, 999_999, 1));
    private final JSpinner maximumInput = new JSpinner(new SpinnerNumberModel(42, 1, 1_000_000, 1));
    private final JSpinner dateInput = new JSpinner(new SpinnerDateModel());

    public ProfessionalState() {
        dateInput.setEditor(new JSpinner.DateEditor(dateInput, "dd/MM/yyyy"));
    }

    @Override
    public String getName() {
        return "Professional";
    }

    @Override
    public String getDescription() {
        return "Choose a range and draw date. Same date and range reproduce the same draw.";
    }

    @Override
    public JComponent createOptionsComponent() {
        UIComposite options = UIComposite.row(8);
        options.add(new UILeaf(new JLabel("Minimum:")));
        options.add(new UILeaf(minimumInput));
        options.add(new UILeaf(new JLabel("Maximum:")));
        options.add(new UILeaf(maximumInput));
        options.add(new UILeaf(new JLabel("Draw date:")));
        options.add(new UILeaf(dateInput));
        return options.build();
    }

    @Override
    public List<Integer> generateNumbers() {
        int minimum = (Integer) minimumInput.getValue();
        int maximum = (Integer) maximumInput.getValue();
        LocalDate date = ((Date) dateInput.getValue()).toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        long seed = date.toEpochDay();
        seed = 31 * seed + minimum;
        seed = 31 * seed + maximum;
        return LottoNumberGenerator.generate(minimum, maximum, 6, new Random(seed));
    }

    void setOptions(int minimum, int maximum, Date date) {
        minimumInput.setValue(minimum);
        maximumInput.setValue(maximum);
        dateInput.setValue(date);
    }
}
