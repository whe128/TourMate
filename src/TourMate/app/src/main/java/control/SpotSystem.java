package control;

import android.content.Context;

import java.util.List;

import model.Comment;
import model.Spot;

/**
 * this is for Spot management system, UI will directly use that to get the information of spots
 * the data of spots is stored in this system, and UI just use this and can find the spots
 */
public interface SpotSystem {

   /**
    * Loads spot data from the data source.
    *
    * @param context the context in which the operation is performed, providing access to application resources.
    */
   void loadSpot(Context context);

   /**
    * Retrieves a list of all available spots.
    *
    * @return a list of all spots managed by the system.
    */
   List<Spot> getAllSpots();

   /**
    * Retrieves a list of spots filtered by a specified category.
    *
    * @param category the category by which to filter spots
    * @return a list of spots that belong to the specified category
    */
   List<Spot> getSpotsByCategory(String category);

   /**
    * Retrieves a spot by its unique identifier.
    *
    * @param spotId the unique identifier of the spot to retrieve
    * @return the spot associated with the given ID, or null if not found
    */
   Spot getSpotById(int spotId);

   /**
    * Loads comments related to spots from the data source.
    *
    * @param context the context in which the operation is performed, providing access to application resources.
    */
   void loadComments(Context context);

   /**
    * Retrieves a list of comments associated with a specific spot.
    *
    * @param spotId the ID of the spot for which to retrieve comments
    * @return a list of comments related to the specified spot
    */
   List<Comment> getCommentsById(int spotId);

   /**
    * Sends a comment related to a specific spot.
    *
    * @param comment the comment to be sent
    * @param context the context in which the operation is performed, providing access to application resources
    */
   void sendComment(Comment comment, Context context);


   /**
    * delete the comment by the userId, spotId, comment,
    * @param userId user who sent the comment
    * @param spotId spotId
    * @param comment commentText
    * @param context the context in which the operation is performed, providing access to application resources.
    */
   void deleteComment(int userId, int spotId, String comment, Context context);

   /**
    * Searches for spots that match the provided search string.
    *
    * @param searchString the string used to search for spots
    * @return a list of spots that match the search criteria
    */
   List<Spot> getSearchSpots(String searchString);
}
