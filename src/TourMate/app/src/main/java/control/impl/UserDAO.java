package control.impl;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import control.DAO;
import model.User;
import repository.UserRepository;

/**
 * UserDAO is a Data Access Object (DAO) class for managing and accessing user data.
 * It provides a set of methods that enable external applications to load, retrieve,
 * and query user information from the UserRepository without having to directly manipulate
 * the underlying data structures.UserDAO implements the generic DAO<User> interface,
 * which allows it to follow a uniform data access pattern and ensures code flexibility
 * and maintainability.)
 */
public class UserDAO implements DAO<User> {
    UserRepository userRepository;

    /**
     * Loads user data from the repository.
     * @param context the context required to initialize the repository.
     */
    @Override
    public void loadItem(Context context) {
        userRepository = UserRepository.getInstance();
        userRepository.loadData(context);
    }

    /**
     * Empty implementation for saving user data.
     * @param context the context required to save data.
     * Note: Method is currently not implemented.
     */
    @Override
    public void saveItem(Context context) { }

    /**
     * Retrieves all user items from the repository.
     * @return a list of all users, or an empty list if the repository is not initialized.
     */
    @Override
    public List<User> getAllItem() {
        if (userRepository != null) {
            return userRepository.getAllUsers();
        }
        return new ArrayList<>();
    }

    /**
     * Retrieves a user by their name.
     * @param name the name of the user to retrieve.
     * @return the user with the specified name, or null if no such user is found.
     */
    public User getUserByName(String name) {
        for (User user : getAllItem()) {
            if (user.getName().equals(name)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Retrieves a user by their unique ID (UID).
     * @param uid the unique ID of the user to retrieve.
     * @return the user with the specified UID, or null if the repository is not initialized or the user is not found.
     */
    public User getUserByUID(int uid) {
        if (userRepository != null) {
            return userRepository.getUserById(uid);
        }
        return null;
    }
}
