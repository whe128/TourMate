import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import control.UserSystem;
import control.impl.UserSystemConcrete;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;


/**
 * This class tests the functionality of the UserSystem implementation.
 * The tests cover singleton instance retrieval, user authentication,
 * logging out, following spots, and blocking users.
 * The test uses Android instrumentation to simulate interaction with the context
 * of the application and ensure the appropriate system state for testing user operations.
 */
public class UserSystemTest {
    static UserSystem instance;
    static Context context;

    /**
     * Sets up the test environment before any tests are run.
     * This method is executed once before all the tests in this class.
     * It initializes the singleton instance of SpotSystem and loads the spot data from the context.
     */
    @BeforeClass
    public static void setUpBeforeClass() {
        instance = UserSystemConcrete.getInstance();
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        instance.loadUsers(context);
        instance.loadBlock(context);
        instance.loadFollow(context);
    }

    /**
     * Cleans up the system state after each test by logging out the user.
     * This ensures that the next test starts with no logged-in user.
     */
    @After
    public void tearDown() {
        instance.logOut();
    }
    /**
     * Tests the singleton instance of UserSystem.
     * Ensures that multiple calls to getInstance() return the same instance.
     */
    @Test
    public void testSingletonInstance() {
        UserSystem instance1 = UserSystemConcrete.getInstance();
        UserSystem instance2 = UserSystemConcrete.getInstance();
        assertSame(instance1, instance2);
    }

    /**
     * Tests the user authentication functionality of the system.
     * Validates that the system can authenticate users with valid credentials
     * and deny access for invalid credentials. It also checks the logged user’s details.
     */
    @Test
    public void testLogin() {
        assertNull(instance.getLoggedUser());

        // Invalid login
        assertFalse(instance.authentication("test", "test4"));
        assertNull(instance.getLoggedUser());
        // valid login
        assertTrue(instance.authentication("test", "test1234"));
        assertNotNull(instance.getLoggedUser());
        assertEquals("test", instance.getLoggedUser().getName());

        // Invalid login
        assertFalse(instance.authentication("comp2100@anu.edu.au", "comp6442"));
        assertNull(instance.getLoggedUser());
        // valid login
        assertTrue(instance.authentication("comp2100@anu.edu.au", "comp2100"));
        assertNotNull(instance.getLoggedUser());
        assertEquals("comp2100@anu.edu.au", instance.getLoggedUser().getName());

        // Invalid login
        assertFalse(instance.authentication("comp6442@anu.edu.au", "comp2100"));
        assertNull(instance.getLoggedUser());
        // valid login
        assertTrue(instance.authentication("comp6442@anu.edu.au", "comp6442"));
        assertNotNull(instance.getLoggedUser());
        assertEquals("comp6442@anu.edu.au", instance.getLoggedUser().getName());
    }

    /**
     * Tests the logout functionality of the system.
     * Verifies that after logging out, no user remains logged in.
     */
    @Test
    public void testLogOut(){
        // Test login and logout
        assertNull(instance.getLoggedUser());
        assertTrue(instance.authentication("comp2100@anu.edu.au", "comp2100"));
        assertNotNull(instance.getLoggedUser());
        instance.logOut();
        assertNull(instance.getLoggedUser());

        // Test login and logout
        assertTrue(instance.authentication("comp6442@anu.edu.au", "comp6442"));
        assertNotNull(instance.getLoggedUser());
        instance.logOut();
        assertNull(instance.getLoggedUser());

        // Test login and logout
        assertTrue(instance.authentication("test", "test1234"));
        assertNotNull(instance.getLoggedUser());
        instance.logOut();
        assertNull(instance.getLoggedUser());
    }

    /**
     * Tests the retrieval of users by their unique ID.
     * Verifies that the correct user is returned based on the ID provided.
     */
    @Test
    public void testGetUserByID(){
        assertEquals("comp2100@anu.edu.au", instance.getUserById(101).getName());
        assertEquals("comp6442@anu.edu.au", instance.getUserById(102).getName());
        assertEquals("test", instance.getUserById(103).getName());
    }

    /**
     * Tests the functionality of following a spot.
     * It verifies that a user can follow and unfollow a spot, and that the follow list updates accordingly.
     */
    @Test
    public void followSpotTest(){
        //first login
        instance.authentication("test", "test1234");
        int spotId = 1;

        //unfollow first
        instance.unfollowSpot(spotId, context);
        assertFalse(instance.getFollowList().contains(spotId));

        //follow
        instance.followSpot(spotId, context);
        assertTrue(instance.getFollowList().contains(spotId));

        //unfollow again
        instance.unfollowSpot(spotId, context);
        assertFalse(instance.getFollowList().contains(spotId));

    }

    /**
     * Tests the functionality of blocking a user.
     * It verifies that a user can block and unblock another user, and that the block list updates accordingly.
     */
    @Test
    public void blockUserTest(){
        //first login
        instance.authentication("test", "test1234");
        int blockerUserId = 1;

        //unBlock first
        instance.unBlockUser(blockerUserId, context);
        assertFalse(instance.getBlockUserList().contains(blockerUserId));

        //block
        instance.blockUser(blockerUserId, context);
        assertTrue(instance.getBlockUserList().contains(blockerUserId));

        //unBlock again
        instance.unBlockUser(blockerUserId, context);
        assertFalse(instance.getBlockUserList().contains(blockerUserId));
    }
}
