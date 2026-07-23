import javax.swing.JComponent;

public final class UILeaf implements UIComponent {
    private final JComponent component;

    public UILeaf(JComponent component) {
        if (component == null) {
            throw new IllegalArgumentException("Component cannot be null.");
        }
        this.component = component;
    }

    @Override
    public JComponent build() {
        return component;
    }
}
