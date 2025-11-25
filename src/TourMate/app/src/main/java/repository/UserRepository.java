package repository;

import model.User;
import android.content.Context;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * The UserRepository class serves as a database for storing and managing User objects.
 * It provides methods to load user data, query users by ID, retrieve all users,
 * and add new users to the repository. This class follows the singleton pattern to
 * ensure a single instance throughout the application.
 */
public class UserRepository {
    private static final String USER_JSON_FILE = "user.json";

    private static UserRepository instance;

    // Map to store User objects with user ID as the key
    private Map<Integer, User> userMap;

    // Private constructor for singleton pattern
    private UserRepository() {
        userMap = new HashMap<>();
    }

    /**
     * Returns the singleton instance of UserRepository.
     *
     * @return the single instance of UserRepository
     */
    public static UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    /**
     * Loads User data from a JSON file when the application starts.
     *
     * @param context the application context
     */
    public void loadData(Context context) {
        if (userMap.isEmpty()) {
            String jsonString = JSONUtils.loadJSONFromAsset(context, USER_JSON_FILE);
            List<User> userList = JSONUtils.parseJSON(jsonString, User.class);

            for (User user : userList) {
                userMap.put(user.getUid(), user);
            }
        }
    }

    /**
     * Retrieves the User object associated with a given user ID (uid).
     *
     * @param uid the user ID to look up
     * @return the User object associated with the specified ID, or null if not found
     */
    public User getUserById(int uid) {
        return userMap.get(uid);
    }

    /**
     * Retrieves a list of all User objects stored in the repository.
     *
     * @return a list of all User objects
     */
    public List<User> getAllUsers() {
        return new ArrayList<>(userMap.values());
    }

    /**
     * Adds a new User to the repository.
     *
     * @param user the User object to add
     */
    public void addUser(User user) {
        userMap.put(user.getUid(), user);
    }
}
