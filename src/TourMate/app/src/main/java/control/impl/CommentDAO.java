package control.impl;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import control.DAO;
import model.Comment;
import repository.CommentRepository;

/**
 * CommentDAO is a Data Access Object (DAO) class designed to handle data operations related to
 * user comments. It uses the CommentRepository to load, save, and retrieve comment data so that
 * users can view and submit comments in the application.
 */
public class CommentDAO implements DAO<Comment> {
    CommentRepository commentRepository;

    /**
     * Loads the comment data from the repository.
     * @param context the context required to initialize the repository.
     */
    @Override
    public void loadItem(Context context) {
        commentRepository = CommentRepository.getInstance();
        commentRepository.loadData(context);
    }

    /**
     * Saves the comment data locally using the repository.
     * @param context the context required to save data.
     */
    @Override
    public void saveItem(Context context) {
        if(commentRepository != null) {
            commentRepository.saveCommentData(context);
        }
    }

    /**
     * Retrieves all comments from the repository.
     * @return a list of all comments, or an empty list if the repository is not initialized.
     */
    @Override
    public List<Comment> getAllItem() {
        if(commentRepository == null) {
            return Collections.emptyList();
        }
        return commentRepository.getAllComments();
    }

    /**
     * Gets a list of comments by spot ID.
     * @param id the ID of the spot for which comments are retrieved.
     * @return a list of comments for the specified spot ID, or an empty list if the repository is not initialized.
     */
    public List<Comment> getCommentById(int id) {
        if(commentRepository == null) {
            return new ArrayList<>();
        }
        return commentRepository.getCommentsBySpotId(id);
    }

    /**
     * Sends a new comment to be added to the repository.
     * @param comment the comment object to be sent and stored.
     */
    public void sendComment(Comment comment) {
        if(commentRepository != null) {
            commentRepository.sendComment(comment);
        }
    }

    /**
     * delete the comment by the userId, spotId, comment,
     * @param userId user who sent the comment
     * @param spotId spotId
     * @param comment commentText
     */
    public void deleteComment(int userId, int spotId, String comment){
        if(commentRepository != null) {
            commentRepository.deleteComment(userId, spotId, comment);
        }
    }
}
