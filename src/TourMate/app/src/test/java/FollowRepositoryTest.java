import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.List;
import java.util.Map;
import model.Follow;
import repository.FollowRepository;

/**
 * Testing the follow module.
 * This class tests the functionality of the FollowRepository class.
 */
public class FollowRepositoryTest {

    private static FollowRepository instance;

    /**
     * Sets up the test environment before each test.
     * Initializes the FollowRepository instance and adds a sample Follow object
     * with user ID 14 that follows spot IDs 1 through 10.
     */
    @Before
    public void before() {
        instance = FollowRepository.getTestInstance();

        Follow follow = new Follow(14);
        for (int i = 1; i <= 10; i++) {
            follow.getSpotIds().add(i);
        }

        instance.getFollowMap().put(14, follow);
    }

    /**
     * Tests the follow method in the FollowRepository.
     * It follows two new spot IDs for two different users and verifies
     * that the follow relationships are correctly established.
     */
    @Test
    public void testFollow(){
        instance.follow(1, 67);
        instance.follow(2, 96);

        Map<Integer, Follow> map = instance.getFollowMap();

        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(2));

        assertTrue(map.get(1).getSpotIds().contains(67));
        assertTrue(map.get(2).getSpotIds().contains(96));

    }


    /**
     * Tests the unfollow method in the FollowRepository.
     * It unfollows two spot IDs for user ID 1 and verifies that those
     * spot IDs are no longer in the user's follow list.
     */
    @Test
    public void testUnfollow(){
        instance.unfollow(1, 3);
        instance.unfollow(1, 9);

        Map<Integer, Follow> map = instance.getFollowMap();

        assertFalse(map.get(1).getSpotIds().contains(3));
        assertFalse(map.get(1).getSpotIds().contains(9));
    }

    /**
     * Tests the followList method in the FollowRepository.
     * It retrieves the follow list for user ID 14 and verifies that
     * it contains the correct number of spot IDs (10) and all expected IDs.
     */
    @Test
    public void testFollowList(){
        List<Integer> list = instance.followList(14);
        assertEquals(10, list.size());

        for (int i = 1; i <= 10; i++) {
            assertTrue(list.contains(i));
        }
    }

    /**
     * Tests the getAllFollow method in the FollowRepository.
     * It retrieves all follow relationships and verifies that the
     * correct number of Follow objects is returned and that their
     * associated spot IDs match expected values for user ID 14.
     */
    @Test
    public void testGetAllFollow(){
        List<Follow> list = instance.getAllFollow();

        assertEquals(1, list.size());

        Follow follow = list.get(0);

        assertEquals(14, follow.getUserId());

        for (int i = 1; i <= 10; i++) {
            assertTrue(follow.getSpotIds().contains(i));
        }
    }
}
