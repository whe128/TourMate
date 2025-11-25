package model;

import java.util.ArrayList;
import java.util.List;

/**
 * The Block class represents a user's block list, allowing the user to block
 * both other users and specific spots. Each Block instance is associated with
 * a particular user ID and maintains lists of blocked user IDs and blocked spot IDs.
 * This class provides methods to retrieve the user ID, the list of blocked user IDs,
 * and the list of blocked spot IDs.
 * Example usage:
 * <pre>
 *     Block block = new Block(userId);
 *     block.getBlockUserIds().add(anotherUserId);
 *     block.getBlockSpotIds().add(spotId);
 * </pre>
 */
public class Block {
    int userId;
    List<Integer> blockUserIds;

    public Block(int userId) {
        this.userId = userId;
        this.blockUserIds = new ArrayList<>();
    }

    public int getUserId() {
        return userId;
    }

    public List<Integer> getBlockUserIds() {
        return blockUserIds;
    }
}
