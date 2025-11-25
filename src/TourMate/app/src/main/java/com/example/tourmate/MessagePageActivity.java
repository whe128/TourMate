package com.example.tourmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.squareup.picasso.Picasso;

import control.UserSystem;
import control.impl.UserSystemConcrete;
import model.InMessage;
import model.Message;
import model.OutMessage;
import model.User;

/**
 * The MessagePageActivity class represents an activity for displaying a single message.
 * It shows message details such as the sender, receiver, content, timestamp, and provides
 * functionality to send/reply the message to sender/receiver.
 */
public class MessagePageActivity extends AppCompatActivity {
    //UI component
    private ImageView profile_image;
    private TextView sender_text;
    private TextView receiver_text;
    private TextView content_text;
    private TextView timestamp_text;
    private Button reply_button;
    private ConstraintLayout user_layout;

    //system component
    private UserSystem userSystem;

    //get from the previous activity, conveyed by intent
    private Message message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_message_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //get initial state
        userSystem = UserSystemConcrete.getInstance();
        loadMessageData();
        //init ui
        initToolbar();
        initUIComponent();
        //put the profile on the UI
        putMessageInformation();
        //if the message is InMessage, the button text should use reply, otherwise ,send
        initReplyButton();
        //click the profile image, can go to the user's profile
        initProfileLayOutClick();
    }

    /**
     * Initializes the UI components such as TextViews, ImageView, and Button.
     */
    private void initUIComponent(){
        profile_image = findViewById(R.id.message_page_profile_image);
        sender_text = findViewById(R.id.message_page_sender);
        receiver_text = findViewById(R.id.message_page_recevier);
        content_text = findViewById(R.id.message_page_message_content);
        timestamp_text = findViewById(R.id.time_stamp_text);
        reply_button = findViewById(R.id.message_page_reply);
        user_layout = findViewById(R.id.send_message_user_profile);
    }

    /**
     * Load the information of message previous activity through intent extraction
     */
    private void loadMessageData(){
        //get information from the last intent
        Intent lastIntent = getIntent();
        message = (Message) lastIntent.getSerializableExtra("message");
    }

    /**
     * Fills the UI components with message information including the content, sender,
     * receiver, timestamp, and the sender's profile image.
     */
    private void putMessageInformation(){
        content_text.setText(message.getContent());

        if(message instanceof InMessage){
            sender_text.setText(userSystem.getUserById(message.getOtherUserID()).getName());
            receiver_text.setText(userSystem.getLoggedUser().getName());
        } else {
            //out the sender is the user himself
            sender_text.setText(userSystem.getLoggedUser().getName());
            receiver_text.setText(userSystem.getUserById(message.getOtherUserID()).getName());
        }


        timestamp_text.setText(message.getTimestamp());
        Picasso.get().load(userSystem.getUserById(message.getOtherUserID()).getAvatarUrl()).into(profile_image);
    }

    /**
     * The action for the reply button click. the action depend on the message class (in or out)
     */
    private void initReplyButton(){
        if (message instanceof OutMessage){
            reply_button.setText(R.string.send);
        } else {
            reply_button.setText(R.string.reply);
        }
        reply_button.setOnClickListener(v-> {
            Intent intent = new Intent(this, SendMessagePageActivity.class);

            User user = userSystem.getUserById(message.getOtherUserID());
            intent.putExtra("user",user);

            startActivity(intent);
            //finish the current activity
            finish();
        });
    }

    /**
     * The action the profile image click.
     */
    private void initProfileLayOutClick(){
        user_layout.setOnClickListener(v->{
            User user = userSystem.getUserById(message.getOtherUserID());
            Intent intent = new Intent(this, ProfilePageActivity.class);
            intent.putExtra("user",user);
            startActivity(intent);
        });
    }

    /**
     * Initialise the toolbar with action button (back arrow) that have a custom image
     */
    private void initToolbar(){
        Toolbar toolbar = findViewById(R.id.message_page_tool_bar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = getSupportActionBar();
        // Setting up the ActionBar with a custom back arrow
        if (actionBar != null) {
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24);
        }
    }

    /**
     * When clicking the back button on a toolbar, finish this activity
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
