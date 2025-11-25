package control.impl;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;

import control.UserSystem;
import model.User;

/**
 * UserSystemConcrete is a singleton implementation of the UserSystem interface.
 * It manages user authentication, user follow/block operations, and
 * maintains the current logged-in user's state.
 * The class utilizes UserDAO, FollowDAO, and BlockDAO to interact with user, follow, and block data.
 * This class ensures only one instance of UserSystem is created and provides
 * access to the logged-in user's functionalities within the application.
 */
public class UserSystemConcrete implements UserSystem {

    User loginUser;
    private static UserSystem userSystem = null;

    /**
     * Retrieves the singleton instance of UserSystemConcrete.
     * If the instance is null, it creates a new one.
     *
     * @return the singleton instance of UserSystemConcrete
     */
    public static UserSystem getInstance() {
        if (userSystem == null) {
            userSystem = new UserSystemConcrete();
        }
        return userSystem;
    }

    // Private constructor to prevent instantiation from outside the class
    private UserSystemConcrete() {}

    UserDAO userDAO = new UserDAO();
    FollowDAO followDAO = new FollowDAO();
    BlockDAO blockDAO = new BlockDAO();

    /**
     * Loads all user data using UserDAO.
     *
     * @param context the context needed to load user data
     */
    @Override
    public void loadUsers(Context context) {
        userDAO.loadItem(context);
    }

    /**
     * Retrieves the current logged-in user.
     *
     * @return the logged-in User object, or null if no user is logged in
     */
    @Override
    public User getLoggedUser() {
        return loginUser;
    }

    /**
     * Retrieves a user by their unique ID (UID).
     *
     * @param uid the unique identifier of the user
     * @return the User object that matches the specified UID, or null if not found
     */
    @Override
    public User getUserById(int uid) {
        return userDAO.getUserByUID(uid);
    }


    /**
     * Authenticates a user based on provided username and password.
     *
     * @param username the username of the user
     * @param password the password of the user
     * @return true if authentication is successful, false otherwise
     */
    @Override
    public boolean authentication(String username, String password) {
        loginUser = null;
        if (username == null || password == null) {
            return false;
        }
        User userInSystem = userDAO.getUserByName(username);
        if (userInSystem == null) {
            return false;
        }
        if (!userInSystem.getPassword().equals(password)) {
            return false;
        }
        loginUser = userInSystem;
        return true;
    }

    /**
     * Logs out the current user by setting the logged-in user to null.
     */
    @Override
    public void logOut() {
        loginUser = null;
    }

    /**
     * Loads all follow data using FollowDAO.
     *
     * @param context the context needed to load follow data
     */
    public void loadFollow(Context context) {
        followDAO.loadItem(context);
    }

    /**
     * Retrieves the list of Spot IDs that the current logged-in user follows.
     *
     * @return a list of Spot IDs the logged-in user follows, or an empty list if no user is logged in
     */
    @Override
    public List<Integer> getFollowList() {
        if (loginUser == null) {
            return new ArrayList<>();
        }
        return followDAO.getFollowListByUid(loginUser.getUid());
    }

    /**
     * Follows a Spot for the logged-in user and saves the updated follow data.
     *
     * @param spotID the ID of the Spot to follow
     * @param context the context needed to save follow data
     */
    @Override
    public void followSpot(int spotID, Context context) {
        if (loginUser == null) {
            return;
        }
        if(followDAO.followSpot(getLoggedUser().getUid(), spotID)){
            followDAO.saveItem(context);
        }
    }

    /**
     * Unfollows a Spot for the logged-in user and saves the updated follow data.
     *
     * @param spotID the ID of the Spot to unfollow
     * @param context the context needed to save follow data
     */
    @Override
    public void unfollowSpot(int spotID, Context context) {
        if (loginUser == null) {
            return;
        }
        if(followDAO.unfollowSpot(getLoggedUser().getUid(), spotID)){
            followDAO.saveItem(context);
        }
    }

    /**
     * Retrieves the list of Spot IDs followed by a specified user.
     *
     * @param uid the unique ID of the user to retrieve the follow list for
     * @return a list of Spot IDs followed by the specified user, or an empty list if no user is logged in
     */
    @Override
    public List<Integer> getFollowListByUid(int uid) {
        if (loginUser == null) {
            return new ArrayList<>();
        }
        return followDAO.getFollowListByUid(uid);
    }

    /**
     * Loads all block data using BlockDAO.
     *
     * @param context the context needed to load block data
     */
    @Override
    public void loadBlock(Context context) {
        blockDAO.loadItem(context);
    }

    /**
     * Retrieves the list of user IDs that the current logged-in user has blocked.
     *
     * @return a list of user IDs the logged-in user has blocked, or an empty list if no user is logged in
     */
    @Override
    public List<Integer> getBlockUserList() {
        if (loginUser == null) {
            return new ArrayList<>();
        }
        return blockDAO.getBlockUserListByUid(loginUser.getUid());
    }

    /**
     * Blocks a user for the logged-in user and saves the updated block data.
     *
     * @param blockUserId the ID of the user to block
     * @param context the context needed to save block data
     */
    @Override
    public void blockUser(int blockUserId, Context context) {
        if (loginUser == null) {
            return;
        }
        if(blockDAO.blockUser(getLoggedUser().getUid(), blockUserId)){
            blockDAO.saveItem(context);
        }
    }

    /**
     * Unblocks a user for the logged-in user and saves the updated block data.
     *
     * @param blockUserId the ID of the user to unblock
     * @param context the context needed to save block data
     */
    @Override
    public void unBlockUser(int blockUserId, Context context) {
        if (loginUser == null) {
            return;
        }
        if(blockDAO.unBlockerUser(getLoggedUser().getUid(), blockUserId)){
            blockDAO.saveItem(context);
        }
    }
}
