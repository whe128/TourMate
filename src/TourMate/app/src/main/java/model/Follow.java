package model;

import java.util.ArrayList;
import java.util.List;

/**
 * The Follow class represents a user's follow list, allowing the user to keep track
 * of specific spots they are interested in. Each Follow object is associated with
 * a user ID and maintains a list of spot IDs that the user follows.
 *
 * This class provides methods to retrieve the user ID and the list of followed spot IDs.
 *
 * Example usage:
 * <pre>
 *     Follow follow = new Follow(userId);
 *     follow.getSpotIds().add(spotId);
 * </pre>)
 */

public class Follow {
    private final int userId;
    private List<Integer> spotIds;


    public Follow(int userId) {
        this.userId = userId;
        this.spotIds = new ArrayList<>();
    }

    public int getUserId() {
        return userId;
    }

    public List<Integer> getSpotIds() {
        return spotIds;
    }
}
