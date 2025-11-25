
import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import repository.UserRepository;
import model.User;
import repository.JSONUtils;

/**
 * Unit tests for the UserRepository class, focusing on verifying the retrieval
 * of user information by ID and the functionality of fetching all users.
 * <p>
 * The test cases ensure that user data is correctly loaded from a JSON file and validate that
 * the repository handles both existing and non-existing users appropriately.
 * <p>

 */
public class UserRepositoryTest {

    private UserRepository userRepository;

    /**
     * Sets up the test environment by initializing the UserRepository singleton
     * and populating it with test data loaded from a JSON file before each test.
     */
    @Before
    public void before() {
        userRepository = UserRepository.getInstance();

        String json = JSONUtils.loadJSONFromTestResources("userTest.json");
        List<User> userList = JSONUtils.parseJSON(json, User.class);

        for (User user : userList) {
            userRepository.addUser(user);
        }
    }

    /**
     * Tests the repository.UserRepository, for getUserById(int) method.
     * Verifies that users can be correctly retrieved by their ID, and checks if
     * the method returns null for non-existent users.
     */
    @Test
    public void testGetUserById() {

        User user1 = userRepository.getUserById(1);
        assertEquals("Liam Zhang", user1.getName());
        assertEquals("password9619", user1.getPassword());
        assertEquals("https://firebasestorage.googleapis.com/v0/b/gp-24-s2-g11.appspot.com/o/user_profile_1.jpg?alt=media&token=f3facaed-0697-42b4-b0e0-53ce7a214537", user1.getAvatarUrl());

        User user2 = userRepository.getUserById(2);
        assertEquals("Alice Clark", user2.getName());
        assertEquals("password2972", user2.getPassword());
        assertEquals("https://firebasestorage.googleapis.com/v0/b/gp-24-s2-g11.appspot.com/o/user_profile_1.jpg?alt=media&token=f3facaed-0697-42b4-b0e0-53ce7a214537", user2.getAvatarUrl());

        User user5 = userRepository.getUserById(5);
        assertEquals("Ian Davis", user5.getName());
        assertEquals("password9749", user5.getPassword());
        assertEquals("https://firebasestorage.googleapis.com/v0/b/gp-24-s2-g11.appspot.com/o/user_profile_1.jpg?alt=media&token=f3facaed-0697-42b4-b0e0-53ce7a214537", user5.getAvatarUrl());


        User nonExistentUser = userRepository.getUserById(100);
        assertEquals(null, nonExistentUser);
    }

    /**
     * Tests the repository.UserRepository for getAllUsers() method.
     * Verifies that all users are correctly retrieved and checks the size and contents
     * of the returned list.
     */
    @Test(timeout = 1000)
    public void testGetAllUsers() {
        List<User> allUsers = userRepository.getAllUsers();

        assertEquals(10, allUsers.size());

        assertEquals("Liam Zhang", allUsers.get(0).getName());
        assertEquals("Alice Clark", allUsers.get(1).getName());
        assertEquals("Tina Zhang", allUsers.get(2).getName());
        assertEquals("Mia Zhang", allUsers.get(3).getName());
        assertEquals("Ian Davis", allUsers.get(4).getName());
        assertEquals("Peter O'Connor", allUsers.get(5).getName());
        assertEquals("Tina Taylor", allUsers.get(6).getName());
        assertEquals("Sam Davis", allUsers.get(7).getName());
        assertEquals("Xander Zhang", allUsers.get(8).getName());
        assertEquals("Xander Evans", allUsers.get(9).getName());
    }
}
