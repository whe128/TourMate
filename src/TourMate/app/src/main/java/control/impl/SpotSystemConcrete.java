package control.impl;

import android.content.Context;
import java.util.List;
import control.SpotSystem;
import model.Comment;
import model.Spot;
/**
 * SpotSystemConcrete is a singleton implementation of the SpotSystem interface.
 * This class provides methods to load and retrieve Spot and Comment data,
 * facilitating operations on Spots and their associated comments within the application.
 * It uses SpotDAO and CommentDAO to manage data interactions.
 * This class ensures only one instance of SpotSystem is created throughout the application.
 */
public class SpotSystemConcrete implements SpotSystem {
    public static SpotSystem spotSystem = null;

    /**
     * Retrieves the singleton instance of SpotSystemConcrete.
     * If the instance is null, it creates a new one.
     *
     * @return the singleton instance of SpotSystemConcrete
     */
    public static SpotSystem getInstance() {
        if (spotSystem == null) {
            spotSystem = new SpotSystemConcrete();
        }
        return spotSystem;
    }

    // Private constructor to prevent instantiation from outside the class
    private SpotSystemConcrete() {}

    SpotDAO spotDAO = new SpotDAO();
    CommentDAO commentDAO = new CommentDAO();

    /**
     * Loads Spot data using SpotDAO.
     *
     * @param context the context needed to load Spot data
     */
    @Override
    public void loadSpot(Context context) {
        spotDAO.loadItem(context);
    }

    /**
     * Retrieves a list of all Spots from the SpotDAO.
     *
     * @return a list of all Spot objects
     */
    @Override
    public List<Spot> getAllSpots() {
        return spotDAO.getAllItem();
    }

    /**
     * Retrieves Spots by their category using SpotDAO.
     *
     * @param category the category to filter Spots by
     * @return a list of Spots that match the specified category
     */
    @Override
    public List<Spot> getSpotsByCategory(String category) {
        return spotDAO.getSpotByCategory(category);
    }

    /**
     * Retrieves a specific Spot by its ID using SpotDAO.
     *
     * @param spotId the unique identifier of the Spot
     * @return the Spot object that matches the specified ID, or null if not found
     */
    @Override
    public Spot getSpotById(int spotId) {
        return spotDAO.getSpotById(spotId);
    }

    /**
     * Loads Comment data using CommentDAO.
     *
     * @param context the context needed to load Comment data
     */
    @Override
    public void loadComments(Context context) {
        commentDAO.loadItem(context);
    }

    /**
     * Retrieves comments associated with a specific Spot ID using CommentDAO.
     *
     * @param spotId the ID of the Spot to retrieve comments for
     * @return a list of Comment objects for the specified Spot ID
     */
    @Override
    public List<Comment> getCommentsById(int spotId) {
        return commentDAO.getCommentById(spotId);
    }

    /**
     * Sends a new comment for a Spot and saves the comment data.
     *
     * @param comment the Comment object to be sent
     * @param context the context needed to save Comment data
     */
    @Override
    public void sendComment(Comment comment, Context context) {
        commentDAO.sendComment(comment);
        commentDAO.saveItem(context);
    }

    /**
     * delete the comment by the userId, spotId, comment,
     * @param userId user who sent the comment
     * @param spotId spotId
     * @param comment commentText
     * @param context the context in which the operation is performed, providing access to application resources.
     */
    @Override
    public void deleteComment(int userId, int spotId, String comment, Context context) {
        commentDAO.deleteComment(userId, spotId, comment);
        commentDAO.saveItem(context);
    }

    /**
     * Searches for Spots based on a search query string using SpotDAO.
     *
     * @param searchString the search query to filter Spots by
     * @return a list of Spots that match the search criteria
     */
    @Override
    public List<Spot> getSearchSpots(String searchString) {
        return spotDAO.getSpotBySearch(searchString);
    }
}
