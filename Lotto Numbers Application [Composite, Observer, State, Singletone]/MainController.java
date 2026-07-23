public final class MainController implements UIEventObserver {
    private final Application application;
    private final MainView view;

    public MainController(Application application, MainView view) {
        this.application = application;
        this.view = view;
        view.addObserver(this);
    }

    @Override
    public void onEvent(UIEvent event) {
        try {
            switch (event) {
                case GENERATE:
                    view.showNumbers(application.getState().generateNumbers());
                    break;
                case UPGRADE:
                    application.setState(new ProfessionalState());
                    break;
                case USE_COMMUNITY:
                    application.setState(new CommunityState());
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported event: " + event);
            }
        } catch (IllegalArgumentException exception) {
            view.showError(exception.getMessage());
        }
    }
}
