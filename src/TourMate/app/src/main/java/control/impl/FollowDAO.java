package control.impl;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import control.DAO;
import model.Follow;
import repository.FollowRepository;

/**
 * FollowDAO is a Data Access Object (DAO) class used to manage the follow relationship between
 * users and attractions. It relies on the FollowRepository class to load, save, and fetch follow
 * data, allowing users to follow or unfollow specific attractions within an application.
 */

public class FollowDAO implements DAO<Follow> {
    FollowRepository followRepository;

    /**
     * Loads the follow data from the repository.
     * @param context the context required to initialize the repository.
     */
    @Override
    public void loadItem(Context context) {
        followRepository = FollowRepository.getInstance(context);
        followRepository.loadData(context);
    }

    /**
     * Saves the follow data locally using the repository.
     * @param context the context required to save data.
     */
    @Override
    public void saveItem(Context context) {
        // Save to the local storage
        if(followRepository != null) {
            followRepository.saveFollowData();
        }
    }

    /**
     * Retrieves all follow items from the repository.
     * @return a list of all follow items, or an empty list if the repository is not initialized.
     */
    @Override
    public List<Follow> getAllItem() {
        if(followRepository != null) {
            return followRepository.getAllFollow();
        }
        // If null, return an empty list
        return Collections.emptyList();
    }

    /**
     * Gets a list of spot IDs followed by a specific user.
     * @param uid the user ID for which the follow list is retrieved.
     * @return a list of followed spot IDs, or an empty list if the repository is not initialized.
     */
    public List<Integer> getFollowListByUid(int uid) {
        if(followRepository != null) {
            return followRepository.followList(uid);
        }
        // If null, return an empty list
        return new ArrayList<>();
    }

    /**
     * Adds a spot to the follow list for a specific user.
     * @param userId the ID of the user following the spot.
     * @param spotId the ID of the spot to follow.
     * @return whether follow spot successfully
     */
    public boolean followSpot(int userId, int spotId) {
        if (followRepository != null) {
            return followRepository.follow(userId, spotId);
        }
        return false;
    }

    /**
     * Removes a spot from the follow list for a specific user.
     * @param userId the ID of the user unfollowing the spot.
     * @param spotId the ID of the spot to unfollow.
     * @return whether unfollow spot successfully
     */
    public boolean unfollowSpot(int userId, int spotId) {
        if(followRepository != null) {
            return followRepository.unfollow(userId, spotId);
        }
        return false;
    }
}
