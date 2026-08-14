public final class MorseApplicationTest {
    private MorseApplicationTest() {
    }

    public static void main(String[] args) {
        testLettersDigitsAndWords();
        testPunctuationAndWhitespace();
        testFlyweightReuse();
        testValidation();
        System.out.println("All Morse application tests passed.");
    }

    private static void testLettersDigitsAndWords() {
        MorseTranslator translator = new MorseTranslator(new MorseSymbolFactory());
        check("... --- ...".equals(translator.translate("SOS")), "SOS translation failed.");
        check(".... . .-.. .-.. --- / .---- ..--- ...--".equals(
                translator.translate("Hello 123")), "Text translation failed.");
        check(".- -... -.-.".equals(translator.translate("abc")),
                "Translation must be case-insensitive.");
    }

    private static void testPunctuationAndWhitespace() {
        MorseTranslator translator = new MorseTranslator(new MorseSymbolFactory());
        check(".... .. / - .... . .-. . -.-.--".equals(translator.translate("Hi\nthere!")),
                "Whitespace or punctuation translation failed.");
        check("".equals(translator.translate("   \t")), "Whitespace-only input must be empty.");
    }

    private static void testFlyweightReuse() {
        MorseSymbolFactory factory = new MorseSymbolFactory();
        MorseSymbol upper = factory.getSymbol('A');
        MorseSymbol lower = factory.getSymbol('a');
        check(upper == lower, "Factory must reuse same flyweight regardless of case.");

        MorseTranslator translator = new MorseTranslator(factory);
        translator.translate("AAAAA");
        check(factory.getCachedSymbolCount() == 1,
                "Repeated characters must not create more flyweights.");
        translator.translate("ABBA");
        check(factory.getCachedSymbolCount() == 2,
                "Factory must cache exactly one flyweight per character.");
    }

    private static void testValidation() {
        expectFailure(() -> new MorseTranslator(null));
        MorseTranslator translator = new MorseTranslator(new MorseSymbolFactory());
        expectFailure(() -> translator.translate(null));
        expectFailure(() -> translator.translate("not supported: ש"));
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
