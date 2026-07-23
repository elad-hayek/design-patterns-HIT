import javax.swing.JComponent;
import java.util.List;

public interface LottoState {
    String getName();

    String getDescription();

    JComponent createOptionsComponent();

    List<Integer> generateNumbers();
}
