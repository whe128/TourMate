package control.impl;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import control.DAO;
import model.Block;
import repository.BlockRepository;


/**
 * BlockDAO is a Data Access Object (DAO) class that manages data operations related to blocking users.
 * It uses BlockRepository to load, save, and retrieve block-related data, allowing users to block or
 * unblock other users within the application.
 * This class provides an interface to interact with block data without requiring direct access to the
 * underlying data structures, ensuring a separation of concerns and facilitating easier maintenance.
 */
public class BlockDAO implements DAO<Block> {
    private BlockRepository blockRepository;

    /**
     * Loads block data from the repository.
     *
     * @param context the context required to initialize the repository.
     */
    @Override
    public void loadItem(Context context) {
        blockRepository = BlockRepository.getInstance(context);
        blockRepository.loadData(context);
    }

    /**
     * Saves block data to the local storage using the repository.
     *
     * @param context the context required to save data.
     */
    @Override
    public void saveItem(Context context) {
        if (blockRepository != null) {
            blockRepository.saveBlockData();
        }
    }

    /**
     * Retrieves a list of all block items from the repository.
     *
     * @return a list of all block items, or an empty list if the repository is not initialized.
     */
    @Override
    public List<Block> getAllItem() {
        if (blockRepository != null) {
            return blockRepository.getAllBlock();
        }
        // If repository is null, return an empty list
        return Collections.emptyList();
    }

    /**
     * Blocks a user by adding them to the blocker's block list.
     *
     * @param userId the ID of the user to be blocked.
     * @param blockerUserId the ID of the user who is blocking.
     * @return whether block user successfully
     */
    public boolean blockUser(int userId, int blockerUserId) {
        if (blockRepository != null) {
            return blockRepository.blockUser(userId, blockerUserId);
        }
        return false;
    }

    /**
     * Unblocks a user by removing them from the blocker's block list.
     *
     * @param userId the ID of the user to be unblocked.
     * @param blockerUserId the ID of the user who is unblocking.
     * @return whether unBlock user successfully
     */
    public boolean unBlockerUser(int userId, int blockerUserId) {
        if (blockRepository != null) {
            return blockRepository.unBlockUser(userId, blockerUserId);
        }
        return false;
    }

    /**
     * Retrieves a list of users blocked by a specific user.
     *
     * @param uid the ID of the user whose block list is to be retrieved.
     * @return a list of blocked user IDs, or an empty list if the repository is not initialized.
     */
    public List<Integer> getBlockUserListByUid(int uid) {
        if (blockRepository != null) {
            return blockRepository.blockUserList(uid);
        }
        // If repository is null, return an empty list
        return new ArrayList<>();
    }
}
