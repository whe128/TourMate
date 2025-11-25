import static org.junit.Assert.*;
import org.junit.Test;
import queryProcessor.*;

/**
 * Test the different situation of input and check whether the parser can recognize each situation.
 */
public class ParserTest {
    /**
     * Test case for an empty search expression.
     * It verifies that an empty query results in an empty SearchExp.
     */
    @Test
    public void testEmptySearchExp() {
        // Test an empty query
        String emptyQuery = "";
        Parser emptyParser = new Parser(new Tokenizer(emptyQuery));
        SearchExp searchExp = emptyParser.parserSearchExp();

        // Assert the searchExp is empty as expected
        assertNotNull(searchExp);
        assertTrue(searchExp.getSelectExp().getAndExpList().isEmpty());
        assertTrue(searchExp.getFilterExp().getFilterList().isEmpty());
    }

    /**
     * Test case for simple search expressions.
     * It checks that single words are parsed correctly into SearchExp.
     */
    @Test
    public void testSimpleSearchExp() {

        String[] strings = {"A", "CD", "E F","G H  I", "  J  K   L   M  N "};
        String[] expect = {"A", "CD", "E F","G H I", "J K L M N"};
        for (int i = 0; i < strings.length; i++) {
            String string = strings[i];
            Parser parser = new Parser(new Tokenizer(string));
            // Test a simple query with no NOT keyword
            SearchExp searchExp = parser.parserSearchExp();

            // Assert that the select expression and filter expression are parsed correctly
            assertNotNull(searchExp);
            assertNotNull(searchExp.getSelectExp());
            //just one word
            assertEquals(1, searchExp.getSelectExp().getAndExpList().size());
            assertTrue(searchExp.getFilterExp().getFilterList().isEmpty());
            System.out.println(searchExp);
            // Check the AND expression contains correct words
            AndExp andExp = searchExp.getSelectExp().getAndExpList().get(0);
            assertEquals(1, andExp.getAndStringList().size());
            assertEquals(expect[i],  andExp.getAndStringList().get(0));
        }
    }

    /**
     * Test case for parsing AND expressions.
     * It verifies that multiple words combined with 'and' are correctly parsed.
     */
    @Test
    public void testAndParsing() {
        String string = " A and B C and D  E F   and G H and I J";
        // Test AND expression parsing
        Parser parser = new Parser(new Tokenizer(string));
        SearchExp searchExp = parser.parserSearchExp();

        //just one and exp
        assertEquals(1, searchExp.getSelectExp().getAndExpList().size());
        assertTrue(searchExp.getFilterExp().getFilterList().isEmpty());

        // Check the AND expression contains correct words
        AndExp andExp = searchExp.getSelectExp().getAndExpList().get(0);

        assertEquals(5, andExp.getAndStringList().size());
        assertEquals("A", andExp.getAndStringList().get(0));
        assertEquals("B C", andExp.getAndStringList().get(1));
        assertEquals("D E F", andExp.getAndStringList().get(2));
        assertEquals("G H", andExp.getAndStringList().get(3));
        assertEquals("I J", andExp.getAndStringList().get(4));
    }

    /**
     * Test case for parsing filter expressions with NOT keyword.
     * It checks that the filter expressions are correctly parsed into the SearchExp.
     */
    @Test
    public void testFilterExpParsing() {
        // Test a query with NOT keyword and a valid filter expression
        String query = "not A B CD E";
        Parser filterParser = new Parser(new Tokenizer(query));
        SearchExp searchExp = filterParser.parserSearchExp();
        System.out.println(searchExp);

        assertNotNull(searchExp.getFilterExp());
        assertEquals(4, searchExp.getFilterExp().getFilterList().size());
        assertEquals("A", searchExp.getFilterExp().getFilterList().get(0));
        assertEquals("B", searchExp.getFilterExp().getFilterList().get(1));
        assertEquals("CD", searchExp.getFilterExp().getFilterList().get(2));
        assertEquals("E", searchExp.getFilterExp().getFilterList().get(3));
    }

    /**
     * Test case for invalid queries with consecutive 'and'.
     * It should throw IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidDoubleAnd() {
        // Test an invalid query that should throw an exception
        String invalidQuery = "A and and B";
        Parser invalidParser = new Parser(new Tokenizer(invalidQuery));
        invalidParser.parserSearchExp();
    }

    /**
     * Test case for invalid queries with 'and or'.
     * It should throw IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidAndOr() {
        // Test an invalid query that should throw an exception
        String invalidQuery = "A and or B";
        Parser invalidParser = new Parser(new Tokenizer(invalidQuery));
        invalidParser.parserSearchExp();
    }

    /**
     * Test case for invalid queries starting with 'or'.
     * It should throw IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidStartAnd() {
        // Test an invalid query that should throw an exception
        String invalidQuery = "or B";
        Parser invalidParser = new Parser(new Tokenizer(invalidQuery));
        invalidParser.parserSearchExp();
    }

    /**
     * Test case for invalid queries with 'and' without a following word.
     * It should throw IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidNoWordAfterAnd() {
        // Test an invalid query that should throw an exception
        String invalidQuery = "A and";
        Parser invalidParser = new Parser(new Tokenizer(invalidQuery));
        invalidParser.parserSearchExp();
    }

    /**
     * Test case for invalid queries with 'or' without a following word.
     * It should throw IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidNoWordAfterOr() {
        // Test an invalid query that should throw an exception
        String invalidQuery = "A or";
        Parser invalidParser = new Parser(new Tokenizer(invalidQuery));
        invalidParser.parserSearchExp();
    }

    /**
     * Tests an invalid filter expression where 'not' is followed by a valid word,
     * but the expression is incomplete (missing words after 'and').
     * This should throw a Parser.IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidFilterExpOnlyNot() {
        // Test an invalid filter expression with missing words
        String invalidFilterQuery = "not";
        Parser invalidParser = new Parser(new Tokenizer(invalidFilterQuery));
        invalidParser.parserSearchExp();
    }

    /**
     * Tests an invalid filter expression where 'not' is followed by a valid word
     * and 'and', but there are no subsequent valid words after 'and'.
     * This should throw a Parser.IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidFilterExpWithAnd() {
        // Test an invalid filter expression with missing words
        String invalidFilterQuery = "not A and B";
        Parser invalidParser = new Parser(new Tokenizer(invalidFilterQuery));
        invalidParser.parserSearchExp();
    }

    /**
     * Tests an invalid filter expression where 'not' is followed by a valid word
     * and 'or', but there are no subsequent valid words after 'or'.
     * This should throw a Parser.IllegalProductionException.
     */
    @Test(expected = Parser.IllegalProductionException.class)
    public void testInvalidFilterExpWithOr() {
        // Test an invalid filter expression with missing words
        String invalidFilterQuery = "not A or B";
        Parser invalidParser = new Parser(new Tokenizer(invalidFilterQuery));
        invalidParser.parserSearchExp();
    }
}
