package queryProcessor;

/**
 * Represents a token in the query language.
 * Each token has a type and a value.
 */
public class Token {

    /**
     * the type of token, there are 4 types, word, and, or, not
     */
    public enum TokenType {
        WORD, AND, OR, NOT
    }
    /**
     * Illegal Token Exception
     */
    public static class IllegalTokenException extends IllegalArgumentException {
        public IllegalTokenException(String s) {
            super(s);
        }
    }

    private final TokenType type;
    private final String value;

    public Token(TokenType type, String value) {
        this.type = type;
        this.value = value;
    }

    public TokenType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }
}
