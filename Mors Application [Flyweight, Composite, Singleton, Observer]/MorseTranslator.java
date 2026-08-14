import java.util.ArrayList;
import java.util.List;

/** Translates extrinsic input text using shared MorseSymbol flyweights. */
public final class MorseTranslator {
    private final MorseSymbolFactory symbolFactory;

    public MorseTranslator(MorseSymbolFactory symbolFactory) {
        if (symbolFactory == null) {
            throw new IllegalArgumentException("Symbol factory cannot be null.");
        }
        this.symbolFactory = symbolFactory;
    }

    public String translate(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null.");
        }

        List<String> words = new ArrayList<>();
        List<String> currentWord = new ArrayList<>();
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (Character.isWhitespace(character)) {
                finishWord(words, currentWord);
            } else {
                currentWord.add(symbolFactory.getSymbol(character).getCode());
            }
        }
        finishWord(words, currentWord);
        return String.join(" / ", words);
    }

    private static void finishWord(List<String> words, List<String> currentWord) {
        if (!currentWord.isEmpty()) {
            words.add(String.join(" ", currentWord));
            currentWord.clear();
        }
    }
}
