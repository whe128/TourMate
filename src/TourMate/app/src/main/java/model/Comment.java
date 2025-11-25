package model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * The Comment class represents a user comment on a specific spot.
 * Each Comment object contains the ID of the user who made the comment,
 * the ID of the spot the comment is associated with, and the comment text itself.
 *
 * This class provides getter and setter methods for each attribute, as well as
 * a toString method for easy representation of the comment details.
 *
 * Example usage:
 * <pre>
 *     Comment comment = new Comment(userId, spotId, "Beautiful place!");
 *     System.out.println(comment.toString()); // Output: userId->spotId:Beautiful place!
 * </pre>
 */
public class Comment {
    private int userId;
    private int spotId;
    private String comment;


    public Comment(int userId, int spotId, String comment) {
        this.userId = userId;
        this.spotId = spotId;
        this.comment = comment;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getSpotId() {
        return spotId;
    }

    public void setSpotId(int spotId) {
        this.spotId = spotId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    @NonNull
    @Override
    public String toString() {
        return userId + "->" + spotId + ":"+comment;
    }
}
