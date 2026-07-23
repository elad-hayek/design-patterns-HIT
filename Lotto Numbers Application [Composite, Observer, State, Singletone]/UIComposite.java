import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.LayoutManager;
import java.util.ArrayList;
import java.util.List;

public final class UIComposite implements UIComponent {
    private final JPanel panel;
    private final List<UIComponent> children = new ArrayList<>();

    public UIComposite(LayoutManager layout) {
        panel = new JPanel(layout);
    }

    public static UIComposite row(int gap) {
        return new UIComposite(new FlowLayout(FlowLayout.CENTER, gap, gap));
    }

    public static UIComposite column(int gap) {
        UIComposite composite = new UIComposite(new BorderLayout());
        composite.panel.setLayout(new BoxLayout(composite.panel, BoxLayout.Y_AXIS));
        composite.panel.setBorder(new EmptyBorder(gap, gap, gap, gap));
        return composite;
    }

    public UIComposite add(UIComponent child) {
        if (child == null) {
            throw new IllegalArgumentException("Child cannot be null.");
        }
        children.add(child);
        return this;
    }

    @Override
    public JComponent build() {
        panel.removeAll();
        for (UIComponent child : children) {
            panel.add(child.build());
        }
        return panel;
    }
}
