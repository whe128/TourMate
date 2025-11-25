package com.example.tourmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.squareup.picasso.Picasso;

import control.CallBack;
import control.MessageSystem;
import control.UserSystem;
import control.impl.MessageSystemConcrete;
import control.impl.UserSystemConcrete;
import dataBase.DataBaseContext;
import model.User;
/**
 * Activity for sending messages between users.
 * This class provides the UI and functionality for sending a message to another user.
 * The send process is related to fireBase, use the message system to maintain the process.
 */
public class SendMessagePageActivity extends AppCompatActivity {
    //system
    UserSystem userSystem;
    MessageSystem messageSystem;
    DataBaseContext dataBaseContext;

    //UI component
    TextView sender_text;
    TextView receiver_text;
    EditText message_edit;
    ImageView profile_image;
    User receiveUser;
    Button send_button;
    ConstraintLayout user_profile_layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_send_message_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //init ui component
        initUIComponent();
        initSystem();
        //get information from the previous activity
        loadReceiverUser();
        putUserInformation();
        initToolbar();
        initSendButton();
        initUserProfileClick();
    }

    /**
     *  Handles item selection in the menu.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Initializes the user interface components, linking them to their respective views.
     */
    private void initUIComponent(){
        message_edit = findViewById(R.id.send_message_page_message_content);
        sender_text = findViewById(R.id.send_message_page_sender);
        receiver_text = findViewById(R.id.send_message_page_recevier);
        profile_image = findViewById(R.id.send_message_page_profile_image);
        send_button = findViewById(R.id.send_message_page_send);
        user_profile_layout = findViewById(R.id.send_message_user_profile);
    }

    /**
     * Initializes the systems required for user management,
     * messaging, and database operations.
     */
    private void initSystem(){
        userSystem = UserSystemConcrete.getInstance();
        dataBaseContext = DataBaseContext.getInstance();
        messageSystem = MessageSystemConcrete.getInstance();
    }

    /**
     * load the user data from the previous activity
     */
    private void loadReceiverUser(){
        Intent intent = getIntent();
        receiveUser = (User) intent.getExtras().getSerializable("user");
    }
    /**
     * put the user information,includes sender and receiver name,
     * and the receiver's profile image.
     */
    private void putUserInformation(){
        User senderUser = userSystem.getLoggedUser();
        sender_text.setText(senderUser.getName());
        Picasso.get().load(receiveUser.getAvatarUrl()).into(profile_image);
        receiver_text.setText(receiveUser.getName());
    }

    /**
     * Action for the send button. When clicked, it sends the message
     * to the receiver and finishes the activity.
     */
    private void initSendButton(){
        send_button.setOnClickListener(v-> {
            String content = message_edit.getText().toString().trim();
            int senderID = userSystem.getLoggedUser().getUid();
            int receiveId = receiveUser.getUid();
            if (content.isEmpty()) {
                Toast.makeText(this, R.string.context_empty, Toast.LENGTH_SHORT).show();
            } else {
                sendMessage(senderID,receiveId,content);
            }
        });
    }

    /**
     * set the user profile layout click, will go to the  profile activity
     */
    private void initUserProfileClick(){
        user_profile_layout.setOnClickListener(v->{
            //if is in message, the other user is sender, otherwise, it is receiver
            Intent intent = new Intent(this, ProfilePageActivity.class);
            intent.putExtra("user", receiveUser);
            startActivity(intent);
        });
    }

    /**
     * Initialise the toolbar with action button (back arrow) that have a custom image
     */
    private void initToolbar(){
        Toolbar toolbar = findViewById(R.id.send_message_page_tool_bar);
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
     * Sends a message from the sender to the receiver. content cannot be
     * empty(cannot send empty message), when call the send message in message
     * system, it should register the call back method first.
     *
     * @param senderId  The ID of sender.
     * @param receiverId The ID of receiver.
     * @param content The message content.
     */
    private void sendMessage(int senderId, int receiverId, String content){
        //message must have content
        if(content.isEmpty()){
            return;
        }

        //success call back
        CallBack success = object -> {
            dataBaseContext.completeQuery();
            //give the success toast
            Toast.makeText(this,R.string.send_message_success,Toast.LENGTH_SHORT).show();
            dataBaseContext.getQueryResult();
            //after the sending successful, then can auto finish
            finish();
        };

        //fail call back
        CallBack fail = object -> {
            dataBaseContext.completeQuery();
            //toast fail
            Toast.makeText(this,R.string.send_message_fail,Toast.LENGTH_SHORT).show();
            dataBaseContext.getQueryResult();
        };

        //register the send function
        messageSystem.registerSendMessageCallBack(success,fail);

        //check whether start query successfully
        if(dataBaseContext.startQuery()){
            messageSystem.sendMessage(senderId,receiverId,content);
        }else{
            //toast busy
            Toast.makeText(this,R.string.busy_dataBase,Toast.LENGTH_SHORT).show();
        }
    }
}
