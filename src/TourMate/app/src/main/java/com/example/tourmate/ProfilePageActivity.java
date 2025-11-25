package com.example.tourmate;

import android.annotation.SuppressLint;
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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import adaptors.SpotAdaptor;
import control.SpotSystem;
import control.UserSystem;
import control.impl.SpotSystemConcrete;
import control.impl.UserSystemConcrete;
import model.Spot;
import model.User;

/**
 * This activity displays the profile of a user, including their name, profile picture,
 * followed spots, and provides options to send a message or block/unblock the user.
 */
public class ProfilePageActivity extends AppCompatActivity {
    private static final int SPAN_COUNT = 2;  // Number of columns in the grid layout

    // UI components
    private ImageView profile_image;
    private TextView username_textView;
    private Button send_message_btn;
    private Button block_btn;
    private RecyclerView spot_recycler_view;

    // Data model and adapter
    private User user;
    private List<Spot> followSpotList;
    private SpotAdaptor followAdaptor;

    // System controllers
    private UserSystem userSystem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userSystem = UserSystemConcrete.getInstance();
        initToolbar();
        initViews();
        initRecyclerView();
        loadUserDetail();
        setSendMessageButton();
        initBlockButton();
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

    /**
     * main for flush the follow spot

     */
    @Override
    public void onResume() {
        super.onResume();
        //flush the follow spot
        putUserFollowImage();
    }

    /**
     * Initialize all views in the layout.
     */
    private void initViews(){
        profile_image = findViewById(R.id.profile_page_image);
        username_textView = findViewById(R.id.profile_page_username);
        send_message_btn = findViewById(R.id.profile_page_send_message);
        block_btn = findViewById(R.id.profile_page_block);
        spot_recycler_view = findViewById(R.id.user_spot_recycler);
    }

    /**
     * Set up the ActionBar with a back navigation button.
     */
    private void initToolbar(){
        Toolbar toolbar = findViewById(R.id.profile_page_toolbar);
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
     * Initializes the RecyclerView with a StaggeredGridLayoutManager to display spots in a grid.
     */
    private void initRecyclerView() {
        // Setting up the comments
        followSpotList = new ArrayList<>();
        followAdaptor = new SpotAdaptor(followSpotList);
        // Set a staggered grid layout manager with 2 columns for displaying the viewpoints
        spot_recycler_view.setLayoutManager(new StaggeredGridLayoutManager(SPAN_COUNT, StaggeredGridLayoutManager.VERTICAL));
        // Set the adapter for the RecyclerView to display the list of viewpoints
        spot_recycler_view.setAdapter(followAdaptor);
    }

    /**
     * Load user details from the intent and display them.
     */
    private void loadUserDetail(){
        user = (User) getIntent().getExtras().getSerializable("user");
        putUserProfile();
        putUserFollowImage();
    }

    /**
     * Set user profile image and name in the UI.
     */
    private void putUserProfile(){
        if(user == null){
            return;
        }

        //set the profile image
        if (user.getAvatarUrl() == null) {
            profile_image.setImageResource(R.drawable.profile);
        } else {
            Picasso.get().load(user.getAvatarUrl()).into(profile_image);
        }
        //set username
        username_textView.setText(user.getName());
    }

    /**
     * Set up the send message button to navigate to the SendMessagePageActivity.
     */
    private void setSendMessageButton(){
        send_message_btn.setOnClickListener(v->{
            Intent intent =  new Intent(this, SendMessagePageActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });
    }

    /**
     * Initialize the block button with current status and set its click listener.
     */
    private void initBlockButton(){
        setBlockStatus();
        block_btn.setOnClickListener(view -> toggleBlockStatus());
    }

    /**
     * Update the text of the block button based on the user's current block status.
     */
    private void setBlockStatus(){
        if(userSystem.getBlockUserList().contains(user.getUid())){
            block_btn.setText(R.string.unblock);
        } else {
            block_btn.setText(R.string.block);
        }
    }

    /**
     * Toggle block/unblock status of the user and update UI accordingly.
     */
    private void toggleBlockStatus(){
        String buttonText = block_btn.getText().toString();

        if(buttonText.equals(getString(R.string.block))){
            //block
            block_btn.setText(R.string.unblock);
            userSystem.blockUser(user.getUid(),this);
        } else {
            //unblock
            block_btn.setText(R.string.block);
            userSystem.unBlockUser(user.getUid(),this);
        }
    }


    /**
     * Fetch and display the list of spots that the user follows.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void putUserFollowImage(){
        SpotSystem spotSystem = SpotSystemConcrete.getInstance();
        if(user == null){
            return;
        }

        //get the follow list first
        //there are the spot id
        List<Integer> followList = userSystem.getFollowListByUid(user.getUid());


        //clear first for flush
        followSpotList.clear();
        // Find the RecyclerView in the layout and set it up
        for (int spotId : followList) {
            Spot spot = spotSystem.getSpotById(spotId);
            if (spot == null) {
                continue;
            }
            followSpotList.add(spot);
        }
        followAdaptor.notifyDataSetChanged();
    }
}
