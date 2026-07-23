import javax.swing.JFrame;

public final class Application {
    private LottoState state;
    private JFrame frame;
    private MainView view;
    private static final Application instance = new Application();

    private Application() {
        state = new CommunityState();
    }

    public static Application getInstance() {
        return instance;
    }

    public LottoState getState() {
        return state;
    }

    public void setState(LottoState state) {
        if (state == null) {
            throw new IllegalArgumentException("State cannot be null.");
        }
        this.state = state;
        if (view != null) {
            view.showState(state);
        }
    }

    public void start() {
        if (frame != null) {
            frame.toFront();
            return;
        }

        view = new MainView();
        new MainController(this, view);
        view.showState(state);

        frame = new JFrame("Lotto Numbers");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(view.getRoot());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
