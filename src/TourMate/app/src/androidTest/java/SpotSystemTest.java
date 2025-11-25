import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import control.SpotSystem;
import control.impl.SpotSystemConcrete;
import model.Comment;
import model.Spot;
import org.junit.BeforeClass;
import org.junit.Test;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.Assert.*;

/**
 * Unit test class for testing the SpotSystemConcrete implementation.
 * It tests the functionality of the SpotSystem related methods such as
 * singleton pattern, fetching all spots, fetching a spot by ID, and fetching spots by category.
 *
 * This class includes test cases that ensure proper loading and retrieval of spot data
 * from the system.
 */
public class SpotSystemTest {
    static SpotSystem instance;
    static Context context;

    /**
     * Sets up the test environment before any tests are run.
     * This method is executed once before all the tests in this class.
     * It initializes the singleton instance of SpotSystem and loads the spot data from the context.
     */
    @BeforeClass
    public static void setUpBeforeClass() {
        instance = SpotSystemConcrete.getInstance();
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        instance.loadSpot(context);
        instance.loadComments(context);
    }
    /**
     * Tests the singleton instance of SpotSystem.
     * Ensures that multiple calls to getInstance() return the same instance.
     */
    @Test
    public void testSingletonInstance() {
        SpotSystem instance1 = SpotSystemConcrete.getInstance();
        SpotSystem instance2 = SpotSystemConcrete.getInstance();
        assertSame(instance1, instance2);
    }

    /**
     * Tests whether all spots are correctly loaded into the system.
     * This test verifies that the system contains exactly 100 spots, as expected.
     */
    @Test
    public void testGetAllSpot(){
        assertEquals(100, instance.getAllSpots().size());
    }

    /**
     * Tests the retrieval of spots by their unique ID.
     * This test ensures that the correct spot names are returned for specific spot IDs.
     */
    @Test
    public void testGetSpotByID(){
        int[] ids = {1, 2, 3, 4, 5};
        String[] names = {"Sydney Opera House", "Sydney Harbour Bridge", "Great Barrier Reef", "Uluru", "Blue Mountains National Park"};
        for (int i = 0; i < ids.length; i++) {
            Spot spot = instance.getSpotById(ids[i]);
            assertEquals(names[i], spot.getName());
        }
    }

    /**
     * Tests the retrieval of spots by their category.
     * This test checks whether the correct category name is associated with each spot in a given category.
     */
    @Test
    public void testGetSpotsByCategory(){
        String[] category = {"Landmarks", "Natural Wonders", "Wildlife", "Beaches", "Cultural Sites"};
        for (String categoryName : category) {
            List<Spot> spots = instance.getSpotsByCategory(categoryName);

            for (Spot spot : spots) {
                assertEquals(categoryName, spot.getCategory());
            }
        }
    }

    /**
     * Tests the functionality of sending and deleting comments for a spot.
     * Ensures that comments are correctly added to the system and can be deleted.
     */
    @Test
    public void sendCommentTest(){
        int spotId = 1;
        int senderId = 1;
        String commentText = "test comment";
        List<Comment> commentList = instance.getCommentsById(spotId);

        Predicate<List<Comment>> commentPredicate = list -> {
            //find the comment return ture
            for (Comment comment : list) {
                if(comment.getComment().equals(commentText) && comment.getUserId() == senderId) {
                    return true;
                }
            }
            return false;
        };
        //first should be empty for the test comment
        assertFalse(commentPredicate.test(commentList));
        instance.sendComment(new Comment(senderId, spotId, commentText), context);
        //after send, the comment should add the comment
        assertTrue(commentPredicate.test(commentList));
        //clear the comment to avoid the normal use
        instance.deleteComment(senderId, spotId, commentText, context);
    }

    /**
     * Tests the search functionality in the SpotSystem.
     * Ensures that spots are returned correctly based on search strings.
     */
    @Test
    public void searchTest(){
        String[] searchString = {"adelaide", "sydney and opera","sydney not opera", "adelaide or opera"};
        String[][] result = {
                {"Adelaide Hills",  "Art Gallery of South Australia"},
                {"Sydney Opera House"},
                {"Circular Quay", "Darling Harbour", "Parsley Bay Reserve", "Royal Botanic Garden", "SEA LIFE Sydney Aquarium", "Sydney Harbour Bridge", "Sydney Tower Eye"},
                {"Adelaide Hills", "Art Gallery of South Australia", "Arthurs Seat", "Coober Pedy", "Cottesloe Beach", "Leighton Beach", "Rottnest Island", "Sydney Opera House", "Yorke Peninsula"}
        };

        for (int i = 0; i < searchString.length; i++) {
            List<Spot> searchResultList = instance.getSearchSpots(searchString[i]);
            //test the number of search result
            assertEquals(result[i].length, searchResultList.size());
            //test each spot name in the search result
            for (int j = 0; j < Math.min(searchResultList.size(), result[i].length); j++) {
                assertEquals(result[i][j], searchResultList.get(j).getName());
            }
        }
    }
}
