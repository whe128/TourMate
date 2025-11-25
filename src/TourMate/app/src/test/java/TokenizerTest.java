import org.junit.Test;

import queryProcessor.Token;
import queryProcessor.Tokenizer;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the Tokenizer class.
 * This class verifies the correct tokenization behavior of the Tokenizer class,
 * ensuring that it handles various scenarios such as processing single words,
 * handling keywords (like "and", "or", "not"), managing multiple whitespaces,
 * and throwing exceptions for invalid characters.
 * Each test case checks specific conditions of the tokenization process, validating
 * the token type and value.
 */
public class TokenizerTest {

    /**
     * Tests that a single-word query is correctly tokenized as a single token.
     * Verifies that the token type is WORD, and the token value matches the input string.
     * Also ensures that after processing the token, the current token is null.
     */
    @Test
    public void testTokenizeSingleWord() {
        Tokenizer tokenizer = new Tokenizer("A");

        assertTrue(tokenizer.hasNext());
        Token token = tokenizer.currentToken();
        assertEquals(Token.TokenType.WORD, token.getType());
        assertEquals("A", token.getValue());

        tokenizer.next();
        assertNull(tokenizer.currentToken());
    }

    /**
     * Tests that a query containing the keyword "and" between two words is correctly tokenized.
     * It checks that the tokenizer correctly processes the keywords and the surrounding words.
     * Specifically, it verifies that "A" is a WORD, "and" is a keyword token, and "B" is a WORD.
     */
    @Test
    public void testTokenizeQueryWithKeywords() {
        Tokenizer  tokenizer = new Tokenizer("A and B");

        assertTrue(tokenizer.hasNext());
        Token token = tokenizer.currentToken();
        assertEquals(Token.TokenType.WORD, token.getType());
        assertEquals("A", token.getValue());

        tokenizer.next();
        token = tokenizer.currentToken();
        assertEquals(Token.TokenType.AND, token.getType());
        assertEquals("and", token.getValue());

        tokenizer.next();
        token = tokenizer.currentToken();
        assertEquals(Token.TokenType.WORD, token.getType());
        assertEquals("B", token.getValue());

        tokenizer.next();
        assertNull(tokenizer.currentToken());
    }

    /**
     * Tests the tokenizer's handling of the "not" and "or" keywords, ensuring correct tokenization.
     * It verifies that "not" and "or" are recognized as keywords, and "A" and "B" are processed as WORD tokens.
     */
    @Test
    public void testTokenizeQueryWithOrNot() {
        Tokenizer tokenizer = new Tokenizer("not A or B");

        Token token = tokenizer.currentToken();
        assertEquals(Token.TokenType.NOT, token.getType());
        assertEquals("not", token.getValue());

        tokenizer.next();
        token = tokenizer.currentToken();
        assertEquals(Token.TokenType.WORD, token.getType());
        assertEquals("A", token.getValue());

        tokenizer.next();
        token = tokenizer.currentToken();
        assertEquals(Token.TokenType.OR, token.getType());
        assertEquals("or", token.getValue());

        tokenizer.next();
        token = tokenizer.currentToken();
        assertEquals(Token.TokenType.WORD, token.getType());
        assertEquals("B", token.getValue());

        tokenizer.next();
        assertNull(tokenizer.currentToken());
    }

    /**
     * Tests the tokenizer's handling of queries with excessive whitespace between words.
     * It compares two tokenizers: one with a standard query and one with excessive whitespace.
     * The test ensures that both tokenizers produce identical tokens, disregarding the extra spaces.
     */
    @Test
    public void testTokenizeMultipleWhiteSpace() {

        String[][] strings = {
                {"A", "      A"},
                {"A B","A       B"},
                {"A and B", "     A       and     B     "},
                {"A not B or C", "   A     not    B    or    C    "},
        };

        for (String[] string : strings) {
            Tokenizer tokenizer1 = new Tokenizer(string[0]);
            Tokenizer tokenizer2 = new Tokenizer(string[1]);

            while(tokenizer1.hasNext()) {
                //tokenizer 2 also has next
                assertTrue(tokenizer2.hasNext());

                assertEquals(tokenizer1.currentToken().getType(), tokenizer2.currentToken().getType());
                assertEquals(tokenizer1.currentToken().getValue(), tokenizer2.currentToken().getValue());

                tokenizer1.next();
                tokenizer2.next();
            }

            assertNull(tokenizer1.currentToken());
            assertNull(tokenizer2.currentToken());
        }
    }

    /**
     * Tests the behavior of the tokenizer when the input string is empty.
     * It verifies that the tokenizer sets the current token to null for an empty query.
     */
    @Test
    public void testEmptyQuery() {
        Tokenizer tokenizer = new Tokenizer("");

        assertNull(tokenizer.currentToken());
    }

    /**
     * Tests that the tokenizer throws an IllegalTokenException when it encounters an invalid character.
     * only support the character letter and white space
     * The test expects a Token.IllegalTokenException to be thrown.
     */
    @Test(expected = Token.IllegalTokenException.class)
    public void testInvalidCharacter() {
        Tokenizer tokenizer = new Tokenizer("@ and d");
        //This should throw an exception
        tokenizer.next();
    }
}
