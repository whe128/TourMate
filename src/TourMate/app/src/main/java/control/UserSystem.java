package control;

import java.util.List;

import model.User;

import android.content.Context;

/**
 * this is for user management system, UI will directly use that to log in or log out the system
 * Also, UI can get the information from the system by using this method;
 */
public interface UserSystem {

    /**
     * Loads user data from the data source.
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    void loadUsers(Context context);

    /**
     * Retrieves the currently logged-in user.
     *
     * @return the logged-in user object, or null if no user is logged in.
     */
    User getLoggedUser();

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param uid the unique identifier of the user to retrieve
     * @return the user associated with the given ID, or null if not found
     */
    User getUserById(int uid);

    /**
     * Authenticates a user using their username and password.
     *
     * @param username the username of the user
     * @param password the password of the user
     * @return true if authentication is successful, false otherwise
     */
    boolean authentication(String username, String password);

    /**
     * Logs out the currently logged-in user.
     * This method should handle the logic required to log the user out of the system.
     */
    void logOut();

    /**
     * Loads the list of users that the currently logged-in user is following.
     *
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    void loadFollow(Context context);

    /**
     * Retrieves the list of IDs of spots that the currently logged-in user is following.
     *
     * @return a list of IDs of followed spots
     */
    List<Integer> getFollowList();

    /**
     * Follows a specific spot for the currently logged-in user.
     *
     * @param spotID the ID of the spot to follow
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    void followSpot(int spotID, Context context);

    /**
     * Unfollows a specific spot for the currently logged-in user.
     *
     * @param spotID the ID of the spot to unfollow
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    void unfollowSpot(int spotID, Context context);

    /**
     * Retrieves the list of IDs of spots followed by a specific user.
     *
     * @param uid the ID of the user whose followed spots are to be retrieved
     * @return a list of IDs of followed spots for the specified user
     */
    List<Integer> getFollowListByUid(int uid);

    /**
     * Loads the list of users that the currently logged-in user has blocked.
     *
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    void loadBlock(Context context);

    /**
     * Retrieves the list of IDs of users that the currently logged-in user has blocked.
     *
     * @return a list of IDs of blocked users
     */
    List<Integer> getBlockUserList();

    /**
     * Blocks a specific user for the currently logged-in user.
     *
     * @param blockUserId the ID of the user to block
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    void blockUser (int blockUserId, Context context);

    /**
     * Unblocks a specific user for the currently logged-in user.
     *
     * @param blockUserId the ID of the user to unblock
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    void unBlockUser (int blockUserId, Context context);
}
