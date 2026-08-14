import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Creates and reuses one MorseSymbol flyweight per supported character. */
public final class MorseSymbolFactory {
    private static final Map<Character, String> DEFINITIONS = createDefinitions();
    private final Map<Character, MorseSymbol> cache = new HashMap<>();

    public MorseSymbol getSymbol(char character) {
        char normalized = Character.toUpperCase(character);
        String code = DEFINITIONS.get(normalized);
        if (code == null) {
            throw new IllegalArgumentException("Unsupported character: " + character);
        }
        return cache.computeIfAbsent(normalized,
                key -> new MorseSymbol(key, code));
    }

    public int getCachedSymbolCount() {
        return cache.size();
    }

    public boolean supports(char character) {
        return DEFINITIONS.containsKey(Character.toUpperCase(character));
    }

    private static Map<Character, String> createDefinitions() {
        Map<Character, String> values = new HashMap<>();
        add(values, "ABCDEFGHIJKLMNOPQRSTUVWXYZ", new String[]{
                ".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..",
                ".---", "-.-", ".-..", "--", "-.", "---", ".--.", "--.-", ".-.",
                "...", "-", "..-", "...-", ".--", "-..-", "-.--", "--.."
        });
        add(values, "0123456789", new String[]{
                "-----", ".----", "..---", "...--", "....-",
                ".....", "-....", "--...", "---..", "----."
        });
        values.put('.', ".-.-.-");
        values.put(',', "--..--");
        values.put('?', "..--..");
        values.put('\'', ".----.");
        values.put('!', "-.-.--");
        values.put('/', "-..-.");
        values.put('(', "-.--.");
        values.put(')', "-.--.-");
        values.put('&', ".-...");
        values.put(':', "---...");
        values.put(';', "-.-.-.");
        values.put('=', "-...-");
        values.put('+', ".-.-.");
        values.put('-', "-....-");
        values.put('_', "..--.-");
        values.put('"', ".-..-.");
        values.put('$', "...-..-");
        values.put('@', ".--.-.");
        return Collections.unmodifiableMap(values);
    }

    private static void add(Map<Character, String> values, String characters, String[] codes) {
        for (int index = 0; index < characters.length(); index++) {
            values.put(characters.charAt(index), codes[index]);
        }
    }
}
