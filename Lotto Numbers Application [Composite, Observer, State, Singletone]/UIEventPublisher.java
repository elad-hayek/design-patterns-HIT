import java.util.ArrayList;
import java.util.List;

public final class UIEventPublisher {
    private final List<UIEventObserver> observers = new ArrayList<>();

    public void addObserver(UIEventObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(UIEventObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(UIEvent event) {
        for (UIEventObserver observer : new ArrayList<>(observers)) {
            observer.onEvent(event);
        }
    }
}
