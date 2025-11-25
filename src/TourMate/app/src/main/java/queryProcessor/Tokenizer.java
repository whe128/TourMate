package queryProcessor;

/**
 * The Tokenizer class processes a given input string (query) and extracts individual tokens.
 * It identifies tokens based on keywords (such as "and", "or", "not") or treats the token as a general word.
 * Tokens are extracted sequentially, and the Tokenizer provides methods to access the current token and move to the next one.
 * This class is useful for parsing search queries by breaking them down into manageable units (tokens) for further processing.
 * Example usage:
 * <pre>
 *     Tokenizer tokenizer = new Tokenizer("sydney and melbourne");
 *     while (tokenizer.hasNext()) {
 *         Token token = tokenizer.currentToken();
 *         System.out.println(token.getValue());
 *         tokenizer.next();
 *     }
 * </pre>
 */
public class Tokenizer {

    private String buffer;
    private Token currentToken;

    /**
     * Constructs a Tokenizer with the specified query string and initializes
     * the first token.
     *
     * @param query the input string to be tokenized
     */
    public Tokenizer(String query) {
        buffer = query;
        next();
    }

    /**
     * Advances to the next token in the input string. If the buffer is empty or
     * no valid token is found, the current token is set to null.
     *
     * @throws Token.IllegalTokenException if an invalid character (non-letter/digit and non-whitespace) is encountered
     */
    public void next() {
        if (buffer.isEmpty()) {
            currentToken = null;
            return;
        }

        // Find the starting character of the next token
        int startIndex = -1;
        for (int i = 0; i < buffer.length(); i++) {
            char c = buffer.charAt(i);
            if (Character.isWhitespace(c)) {
                continue;
            } else if (Character.isDigit(c) || Character.isLetter(c)) {
                startIndex = i;
                break;
            } else {
                throw new Token.IllegalTokenException("Invalid string");
            }
        }

        if (startIndex == -1) {
            currentToken = null;
            buffer = "";
            return;
        }

        // Find the end of the token
        int endIndex = -1;
        for (int i = startIndex + 1; i < buffer.length(); i++) {
            char c = buffer.charAt(i);
            if (Character.isDigit(c) || Character.isLetter(c)) {
                continue;
            } else if (Character.isWhitespace(c)) {
                endIndex = i;
                break;
            } else {
                throw new Token.IllegalTokenException("Invalid string");
            }
        }

        if (endIndex == -1) {
            endIndex = buffer.length();
        }

        String tokenString = buffer.substring(startIndex, endIndex);
        Token.TokenType tokenType;
        switch (tokenString) {
            case "and":
                tokenType = Token.TokenType.AND;
                break;
            case "or":
                tokenType = Token.TokenType.OR;
                break;
            case "not":
                tokenType = Token.TokenType.NOT;
                break;
            default:
                tokenType = Token.TokenType.WORD;
                break;
        }

        currentToken = new Token(tokenType, tokenString);
        buffer = buffer.substring(endIndex);
    }

    /**
     * Returns the current token.
     *
     * @return the current Token object, or null if no token is available
     */
    public Token currentToken() {
        return currentToken;
    }

    /**
     * Checks if there are more tokens to process in the input string.
     *
     * @return true if there is a current token; false otherwise
     */
    public boolean hasNext() {
        return currentToken != null;
    }
}
