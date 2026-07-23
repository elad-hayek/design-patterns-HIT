import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class LottoNumberGenerator {
    private LottoNumberGenerator() {
    }

    public static List<Integer> generate(int minimum, int maximum, int count, Random random) {
        if (minimum > maximum) {
            throw new IllegalArgumentException("Minimum must not exceed maximum.");
        }
        if ((long) maximum - minimum + 1 < count) {
            throw new IllegalArgumentException("Range must contain at least " + count + " numbers.");
        }

        List<Integer> candidates = new ArrayList<>();
        for (int number = minimum; number <= maximum; number++) {
            candidates.add(number);
            if (number == Integer.MAX_VALUE) {
                break;
            }
        }
        Collections.shuffle(candidates, random);

        List<Integer> result = new ArrayList<>(candidates.subList(0, count));
        Collections.sort(result);
        return result;
    }
}
