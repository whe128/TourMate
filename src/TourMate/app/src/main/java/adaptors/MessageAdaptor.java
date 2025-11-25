package adaptors;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourmate.MessagePageActivity;
import com.example.tourmate.R;
import com.squareup.picasso.Picasso;

import java.util.List;

import control.UserSystem;
import control.impl.UserSystemConcrete;
import model.Message;
import model.User;

/**
 * RecyclerView Adapter for displaying a list of messages.
 * show each message through messageAdaptor and allows navigation to the message details.
 * It is used in MessageFragment
 */
public class MessageAdaptor extends RecyclerView.Adapter<MessageAdaptor.MessageAdaptorHolder> {
    private List<Message> messages; // List of messages to be displayed

    /**
     * Constructor to initialise the adapter with a list of messages.
     *
     * @param messages List of messages.
     */
    public MessageAdaptor(List<Message> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public MessageAdaptorHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MessageAdaptorHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MessageAdaptorHolder holder, int position) {
        UserSystem userSystem = UserSystemConcrete.getInstance();
        Message message = messages.get(position);

        // Get the user associated with the message
        User otherUser = userSystem.getUserById(message.getOtherUserID());
        if(otherUser != null) {
            holder.username.setText(otherUser.getName());
            if (otherUser.getAvatarUrl() != null) {
                Picasso.get().load(otherUser.getAvatarUrl()).into(holder.profile);
            }
        }

        // Display the timestamp and message content
        holder.timeStamp.setText(message.getTimestamp());
        holder.message.setText(message.getContent());

        // Set click listener to navigate to the message details page
        holder.item.setOnClickListener(v->navigateToMessagePage(v.getContext(), message));
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    /**
     * ViewHolder class for holding views related to a message item.
     */
    public static class MessageAdaptorHolder extends RecyclerView.ViewHolder {
        TextView username;
        TextView timeStamp;
        TextView message;
        ImageView profile;
        ConstraintLayout item;

        public MessageAdaptorHolder(View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.item_message_username);
            timeStamp = itemView.findViewById(R.id.item_message_time_stamp);
            message = itemView.findViewById(R.id.item_message_message);
            profile = itemView.findViewById(R.id.item_message_profile);
            item = itemView.findViewById(R.id.item_message_user);
        }
    }

    /**
     * Navigates to the MessagePageActivity to view message details.
     *
     * @param context The context from which the activity is started.
     * @param message The message to be displayed.
     */
    private void navigateToMessagePage(Context context, Message message) {
        Intent intent = new Intent(context, MessagePageActivity.class);
        intent.putExtra("message", message);
        context.startActivity(intent);
    }
}
