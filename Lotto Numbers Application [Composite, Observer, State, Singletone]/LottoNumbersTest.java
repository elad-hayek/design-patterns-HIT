import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public final class LottoNumbersTest {
    private LottoNumbersTest() {
    }

    public static void main(String[] args) {
        testSingleton();
        testGenerator();
        testCommunityState();
        testProfessionalState();
        testObserver();
        System.out.println("All tests passed.");
    }

    private static void testSingleton() {
        check(Application.getInstance() == Application.getInstance(),
                "Application must be a singleton.");
    }

    private static void testGenerator() {
        List<Integer> numbers = LottoNumberGenerator.generate(5, 10, 6, new Random(1));
        check(numbers.size() == 6, "Generator must return requested count.");
        check(new HashSet<>(numbers).size() == 6, "Numbers must be unique.");
        check(numbers.get(0) >= 5 && numbers.get(5) <= 10, "Numbers must be in range.");

        expectFailure(() -> LottoNumberGenerator.generate(1, 5, 6, new Random()));
        expectFailure(() -> LottoNumberGenerator.generate(10, 1, 6, new Random()));
    }

    private static void testCommunityState() {
        List<Integer> numbers = new CommunityState().generateNumbers();
        check(numbers.size() == 6, "Community state must generate 6 numbers.");
        check(numbers.get(0) >= 1 && numbers.get(5) <= 42,
                "Community numbers must be between 1 and 42.");
    }

    private static void testProfessionalState() {
        ProfessionalState state = new ProfessionalState();
        Date date = Date.from(LocalDate.of(2030, 6, 15)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        state.setOptions(20, 50, date);
        List<Integer> first = state.generateNumbers();
        List<Integer> second = state.generateNumbers();
        check(first.equals(second), "Same professional inputs must reproduce same draw.");
        check(first.get(0) >= 20 && first.get(5) <= 50,
                "Professional numbers must use selected range.");

        state.setOptions(1, 5, date);
        expectFailure(state::generateNumbers);
    }

    private static void testObserver() {
        UIEventPublisher publisher = new UIEventPublisher();
        AtomicInteger calls = new AtomicInteger();
        UIEventObserver observer = ignored -> calls.incrementAndGet();
        publisher.addObserver(observer);
        publisher.notifyObservers(UIEvent.GENERATE);
        publisher.removeObserver(observer);
        publisher.notifyObservers(UIEvent.GENERATE);
        check(calls.get() == 1, "Observer must receive events until removed.");
    }

    private static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException.");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
