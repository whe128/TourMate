import model.Spot;
import org.junit.BeforeClass;
import org.junit.Test;
import queryProcessor.FuzzySearch;
import queryProcessor.Parser;
import queryProcessor.Tokenizer;
import repository.AVLTree;
import static org.junit.Assert.*;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * The FuzzySearchTest class is a JUnit test class that tests the functionality of the FuzzySearch class.
 * It uses various test cases to validate the fuzzy search implementation on a collection of Spot objects
 * stored in an AVLTree. The tests check for matching, non-matching, filter conditions, and complex logical
 * conditions (AND, OR).
 *
 * The test dataset includes a collection of Spot objects with names, categories, and locations.
 */
public class FuzzySearchTest {
    // Sample Spot objects for testing
    static Spot[] spots= {
            new Spot("Sydney","Landmarks","Port Stephens, NSW, Australia"),
            new Spot("Canberra", "Natural Wonders", "Western Australia, Australia"),
            new Spot("Dunsborough", "Cultural Sites", "Victoria, Australia"),
            new Spot("Monaro Plain", "Wildlife", "Robe, South Australia, Australia"),
            new Spot("Healesville Sanctuary", "Beaches", "Brisbane, QLD, Australia")
    };

    // AVLTree to store and retrieve Spot objects
    static AVLTree<Spot> avlTree = new AVLTree<>();

    /**
     * Set up the AVLTree before running any tests by inserting all the Spot objects.
     * This method is called once before all test cases.
     *
     * @throws Exception if there is any issue during setup
     */
    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        for (Spot spot : spots) {
            avlTree.insert(spot);
        }
    }

    /**
     * Tests the fuzzy search functionality for matching Spot objects.
     * It searches for specific keywords (including misspelled ones) and checks
     * that the correct Spot object is returned based on fuzzy matching.
     */
    @Test
    public void testSearchWithMatchingSpots() {
        //contain the spell error key word
        String[] searchString = {"sydney", "syney", "natural", "western", "beach", "culture"};
        int[] expectResultNumber = {1, 1, 1, 1, 1, 1};
        String[] expectResultName = {"Sydney","Sydney","Canberra", "Canberra","Healesville Sanctuary","Dunsborough"};
        for (int i = 0; i < searchString.length; i++) {
            Parser parser = new Parser(new Tokenizer(searchString[i]));
            List<Spot> searchResult = FuzzySearch.search(parser.parserSearchExp(), avlTree.getIterator());
            assertEquals(expectResultNumber[i], searchResult.size());
            assertEquals(expectResultName[i], searchResult.get(0).getName());
        }
    }

    /**
     * Tests the fuzzy search functionality with no matching results.
     * It searches for keywords that do not match any Spot object and ensures that no results are returned.
     */
    @Test
    public void testSearchWithNoMatches() {
        String[] searchString = {"balloon", "chetsadf", "sydney not sydney", "sydney and canberra"};

        for (int i = 0; i < searchString.length; i++) {
            Parser parser = new Parser(new Tokenizer(searchString[i]));
            List<Spot> searchResult = FuzzySearch.search(parser.parserSearchExp(), avlTree.getIterator());
            assertEquals(0, searchResult.size());
        }
    }

    /**
     * Tests the fuzzy search functionality with filter conditions.
     * It ensures that Spot objects that meet filter conditions (i.e., "not" conditions) are excluded
     * from the results.
     */
    @Test
    public void testSearchWithFilterConditions() {
        //contain the spell error key word
        String[] searchString = {"not Sydney", "not natural", "not western", "not beach", "not culture"};
        int[] expectResultNumber = {4, 4, 4, 4, 4};
        String[] expectNotContainResultName = {"Sydney","Canberra", "Canberra","Healesville Sanctuary","Dunsborough"};
        for (int i = 0; i < searchString.length; i++) {
            Parser parser = new Parser(new Tokenizer(searchString[i]));
            List<Spot> searchResult = FuzzySearch.search(parser.parserSearchExp(), avlTree.getIterator());
            assertEquals(expectResultNumber[i], searchResult.size());
            assertFalse(searchResult.contains(expectNotContainResultName[i]));
        }
    }

    /**
     * Tests the fuzzy search functionality with AND conditions.
     * It ensures that Spot objects that meet all the AND conditions are returned.
     */
    @Test
    public void testSearchWitAndConditions() {

        Parser parser = new Parser(new Tokenizer("australia and NSW"));
        List<Spot> searchResult = FuzzySearch.search(parser.parserSearchExp(), avlTree.getIterator());
        assertEquals(1, searchResult.size());
        assertEquals("Sydney", searchResult.get(0).getName());
    }

    /**
     * Tests the fuzzy search functionality with OR conditions.
     * It ensures that Spot objects that meet any of the OR conditions are returned.
     */
    @Test
    public void testSearchWitOrConditions() {
        //contain the spell error key word
        String[] searchString = {"Sydney or natural ", "western or beach"};

        Parser parser = new Parser(new Tokenizer(searchString[0]));
        List<Spot> searchResult = FuzzySearch.search(parser.parserSearchExp(), avlTree.getIterator());
        assertEquals(2, searchResult.size());

        BiPredicate<List<Spot>, String> matchPredicate = (spots, spotName)->{
            for (Spot spot : spots) {
                if (spot.getName().equals(spotName)) {
                    return true;
                }
            }
            return false;
        };
        assertTrue(matchPredicate.test(searchResult,"Sydney"));
        assertTrue(matchPredicate.test(searchResult,"Canberra"));

        parser = new Parser(new Tokenizer(searchString[1]));
        searchResult = FuzzySearch.search(parser.parserSearchExp(), avlTree.getIterator());
        assertEquals(2, searchResult.size());
        assertTrue(matchPredicate.test(searchResult,"Canberra"));
        assertTrue(matchPredicate.test(searchResult,"Healesville Sanctuary"));
    }
}
