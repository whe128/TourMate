package adaptors;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourmate.ProfilePageActivity;
import com.example.tourmate.R;
import com.squareup.picasso.Picasso;

import java.util.List;

import control.UserSystem;
import control.impl.UserSystemConcrete;
import model.User;

/**
 * RecyclerView Adapter for displaying a list of blocked users.
 * Allows users to view blocked users' profiles and unblock them.
 * It is used in BlockedUserActivity
 */
public class BlockedUserAdaptor extends RecyclerView.Adapter<BlockedUserAdaptor.BlockedUserAdaptorHolder> {
    List<User> blockedUsers;

    /**
     * Constructor to initialise the adapter with a list of blocked users.
     *
     * @param list List of blocked users.
     */
    public BlockedUserAdaptor(List<User> list){
        this.blockedUsers = list;
    }

    @NonNull
    @Override
    public BlockedUserAdaptorHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BlockedUserAdaptor.BlockedUserAdaptorHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_blocked_user,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull BlockedUserAdaptorHolder holder, int position) {
        User user = blockedUsers.get(position);
        if(user != null){
            // Set the username of the blocked user
            holder.username.setText(user.getName());

            // Load the user's avatar if available
            if(user.getAvatarUrl() != null){
                Picasso.get().load(user.getAvatarUrl()).into(holder.profileView);
            }
        }

        // Handle click event to navigate to the user's profile page
        holder.item.setOnClickListener( view ->navigateToProfile(view.getContext(), user));

        // Handle click event to unblock the user
        holder.unBlockButton.setOnClickListener(view -> unblockUser(user, position, view));
    }

    @Override
    public int getItemCount() {
        return blockedUsers.size();
    }

    /**
     * ViewHolder class for holding views related to a blocked user item.
     */
    public static class BlockedUserAdaptorHolder extends RecyclerView.ViewHolder{
        TextView username;
        ImageView profileView;
        ConstraintLayout item;
        Button unBlockButton;

        /**
         * Constructor for BlockedUserAdaptorHolder.
         *
         * @param itemView The View that holds the UI elements for each blocked user item.
         */
        public BlockedUserAdaptorHolder(@NonNull View itemView) {
            super(itemView);
            this.username =itemView.findViewById(R.id.item_blocked_user_username);
            this.profileView = itemView.findViewById(R.id.item_blocked_user_profile);
            this.item = itemView.findViewById(R.id.item_blocked_user);
            this.unBlockButton = itemView.findViewById(R.id.item_blocked_user_unblock);
        }
    }

    /**
     * Navigates to the ProfilePageActivity of the given user.
     *
     * @param context The context from which the activity is started.
     * @param user    The user whose profile will be viewed.
     */
    private void navigateToProfile(Context context, User user) {
        Intent intent = new Intent(context, ProfilePageActivity.class);
        intent.putExtra("user", user);
        context.startActivity(intent);
    }

    /**
     * Unblocks a user and updates the list accordingly.
     *
     * @param user     The user to unblock.
     * @param position The position of the user in the list.
     * @param view     The view from which the method is called.
     */
    private void unblockUser(User user, int position, View view) {
        UserSystem userSystem = UserSystemConcrete.getInstance();  // Get instance of UserSystem
        userSystem.unBlockUser(user.getUid(), view.getContext());  // Unblock the user

        // Remove the user from the blocked list and notify the adapter
        blockedUsers.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, blockedUsers.size());
    }
}
