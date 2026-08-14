/**
 * Flyweight object. The character and its Morse representation are intrinsic,
 * immutable state shared by every translation.
 */
public final class MorseSymbol {
    private final char character;
    private final String code;

    MorseSymbol(char character, String code) {
        this.character = character;
        this.code = code;
    }

    public char getCharacter() {
        return character;
    }

    public String getCode() {
        return code;
    }
}
