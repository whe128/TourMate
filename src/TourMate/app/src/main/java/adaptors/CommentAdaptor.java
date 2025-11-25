package adaptors;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourmate.ProfilePageActivity;
import com.example.tourmate.R;

import com.squareup.picasso.Picasso;

import java.util.List;

import control.UserSystem;
import control.impl.UserSystemConcrete;
import model.Comment;
import model.User;


/**
 * CommentAdaptor is a RecyclerView adapter that binds a list of Comment objects
 * to a RecyclerView to display a list of user comments with profile pictures and usernames.
 * It is used in Spot Page and Comment page
 */
public class CommentAdaptor extends RecyclerView.Adapter<CommentAdaptor.CommentAdaptorHolder> {
    // List to store the comments
    private List<Comment> comments;

    /**
     * Constructor for the CommentAdaptor.
     *
     * @param comments List of comments passed to the adapter.
     */
    public CommentAdaptor (List<Comment> comments) {
        this.comments = comments;
    }

    @NonNull
    @Override
    public CommentAdaptorHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CommentAdaptorHolder (LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CommentAdaptorHolder holder, int position) {
        UserSystem userSystem = UserSystemConcrete.getInstance();
        Comment comment = comments.get(position);
        int userID = comment.getUserId();
        User user = userSystem.getUserById(userID);

        // Set the comment text
        holder.comment.setText(comment.getComment());

        // Set user details if the user exists
        if(user != null){
            holder.username.setText(user.getName());
            if(user.getAvatarUrl() != null){
                Picasso.get().load(user.getAvatarUrl()).into(holder.profileView);
            }
        }

        holder.item.setOnClickListener(v-> navigateToProfile(v.getContext(), user));
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    /**
     * ViewHolder class that represents a single comment item in the RecyclerView.
     */
    public static class CommentAdaptorHolder extends RecyclerView.ViewHolder {
        TextView username;
        TextView comment;
        ImageView profileView;
        ConstraintLayout item;

        /**
         * Constructor for CommentAdaptorHolder.
         *
         * @param itemView The View that holds the UI elements for each comment item.
         */
        public CommentAdaptorHolder(View itemView) {
            super(itemView);
            this.username = itemView.findViewById(R.id.item_comment_username);
            this.comment = itemView.findViewById(R.id.item_comment_comment_text);
            this.profileView = itemView.findViewById(R.id.item_comment_user_profile);
            this.item = itemView.findViewById(R.id.item_comment);
        }
    }

    /**
     * Navigates to the ProfilePageActivity of the given user. And check to prevent
     * navigating to the logged-in user's own profile.
     *
     * @param context The context of the view.
     * @param user    The user object corresponding to the comment.
     */
    private void navigateToProfile(Context context, User user) {
        User loggedInUser = UserSystemConcrete.getInstance().getLoggedUser();

        // Prevent accessing the logged-in user's own profile
        if (loggedInUser.equals(user)) {
            Toast.makeText(context, R.string.loggedUser_self_hint, Toast.LENGTH_SHORT).show();
            return;
        }

        // Navigate to the profile page of the selected user
        Intent intent = new Intent(context, ProfilePageActivity.class);
        intent.putExtra("user", user);
        context.startActivity(intent);
    }
}

