package repository;

import static repository.JSONUtils.writeJSONToInner;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.*;

import model.Comment;

/**
 * The AVLTree class represents a self-balancing binary search tree where the height difference
 * between left and right subtrees is maintained within a balance factor of 1. This class provides
 * methods to insert elements, check if the tree is empty, and obtain an iterator for in-order traversal.
 * The tree supports basic rotations (left and right) to ensure balance is maintained after each insertion.
 */
//  comment database, load JSON data, store data, and provide corresponding queries
public class CommentRepository {
    private static final String COMMENT_JSON_FILE = "comment.json";
    //  Singleton
    private static CommentRepository instance;
    //  Comment map, key is spotId, value is a List of Comment
    private final Map<Integer, List<Comment>> commentMap;


    /**
     * Private constructor to ensure singleton pattern.
     */
    private CommentRepository() {
        commentMap = new HashMap<>();
    }


    /**
     * Retrieves the singleton instance of the CommentRepository.
     *
     * @return the single instance of CommentRepository
     */
    public static CommentRepository getInstance() {
        if (instance == null) {
            instance = new CommentRepository();
        }
        return instance;
    }


    /**
     * Loads comment data from internal storage at application startup.
     * The data is read from a JSON file specified by COMMENT_JSON_FILE.
     *
     * @param context the application context
     */
    public void loadData(Context context) {
        if (commentMap.isEmpty()) {
            String jsonString = JSONUtils.loadJSONFromAsset(context, COMMENT_JSON_FILE);
            List<Comment> commentList = JSONUtils.parseJSON(jsonString, Comment.class);

            for (Comment comment : commentList) {
                commentMap.computeIfAbsent(comment.getSpotId(), k -> new ArrayList<>()).add(comment);
            }

        }
    }


    /**
     * Retrieves all comments for a specified spot ID.
     *
     * @param spotId the ID of the spot
     * @return a list of comments for the specified spot, or an empty list if none exist
     */
    public List<Comment> getCommentsBySpotId(int spotId){
        if(commentMap.containsKey(spotId)){
            return commentMap.get(spotId);
        }
        return new ArrayList<>();
    }

    /**
     * Retrieves all comments across all spots.
     *
     * @return a list of all comments
     */
    public List<Comment> getAllComments(){
        List<Comment> commentList = new ArrayList<>();
        for(List<Comment> list : commentMap.values()){
            commentList.addAll(list);
        }
        return commentList;
    }

    /**
     * Retrieves the comment data for a specified spot ID, ensuring a list exists for the spot.
     *
     * @param spotId the ID of the spot
     * @return the list of comments for the specified spot
     */
    public List<Comment> getCommentData(int spotId){
        if(!commentMap.containsKey(spotId)){
            commentMap.put(spotId, new LinkedList<>());
        }
        return commentMap.get(spotId);
    }

    /**
     * delete the comment by spotId, userId, and comment Text, it will remove all the comment
     * with the same content of comment in a same spot and same user
     * @param spotId spotId
     * @param userId userId
     * @param commentText commentText
     */
    public void deleteComment(int spotId, int userId, String commentText){
        if(!commentMap.containsKey(spotId)){
            //do nothing, no comment
            return;
        }
        List<Comment> commentList = commentMap.get(spotId);
        if (commentList == null) {
            return;
        }

        List<Comment> removeList = new ArrayList<>();
        //extract the remove comment, store in a list
        for(Comment comment : commentList){
            if(comment == null){
                continue;
            }
            if(comment.getUserId() == userId && Objects.equals(commentText, comment.getComment()) && comment.getSpotId() == spotId){
                removeList.add(comment);
            }
        }
        //remove the comment
        for(Comment removeComment : removeList){
            if(removeComment == null){
                continue;
            }
            commentList.remove(removeComment);
        }
    }

    /**
     * Sends a comment for a specific spot, adding it to the beginning of the comment list.
     *
     * @param comment the comment to be added
     */
    public void sendComment(Comment comment){
        if(comment == null){
            return;
        }
        if(comment.getComment() == null || comment.getComment().isEmpty()){
            return;
        }
        List<Comment> commentList = getCommentData(comment.getSpotId());
        commentList.add(0,comment);
    }

    /**
     * Saves the current comment data to internal storage in JSON format.
     *
     * @param context the application context
     */
    public void saveCommentData(Context context){
        JsonArray jsonArray = new JsonArray();

        for(List<Comment> commentList : commentMap.values()){
            for(Comment comment : commentList){
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("userId", comment.getUserId());
                jsonObject.addProperty("spotId", comment.getSpotId());
                jsonObject.addProperty("comment", comment.getComment());
                jsonArray.add(jsonObject);
            }
        }
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(jsonArray);
        writeJSONToInner(context,COMMENT_JSON_FILE,json);
    }
}
