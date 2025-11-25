package com.example.tourmate;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;

import java.util.ArrayList;
import java.util.List;

import adaptors.CommentAdaptor;
import control.SpotSystem;
import control.UserSystem;
import control.impl.SpotSystemConcrete;
import control.impl.UserSystemConcrete;
import model.Comment;
import model.Spot;

/**
 * Displays detailed information about a specific tourist spot including images, descriptions, comments,
 * and allows users to follow or unfollow the spot.
 */
public class SpotPageActivity extends AppCompatActivity {
    // UI components
    ImageSlider imageSlider;
    TextView nameView, locationView, phoneNumberView, businessHourView, descriptionView;
    Button followButton, writeCommentButton;

    // Current spot that is being displayed
    Spot spot;

    // Recycler View and its adaptor
    RecyclerView commentRecycler;
    List<Comment> commentAdaptorList;
    CommentAdaptor commentAdaptor;

    // Systems
    UserSystem userSystem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_spot_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userSystem = UserSystemConcrete.getInstance();
        initToolbar();
        initViews();
        initRecyclerView();
        loadSpotDetails();
        initFollowButton();
        initWriteCommentButton();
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
     * main for flush the comment list when return to this activity
     */
    @Override
    public void onResume() {
        super.onResume();
        //flush the comment spot
        if (spot != null) {
            //flush the comment spot
            updateCommentList();
        }
    }

    /**
     * Initialises toolbar with a custom back arrow for navigation.
     */
    private void initToolbar(){
        Toolbar toolbar = findViewById(R.id.spot_page_tool_bar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = getSupportActionBar();
        // Setting up the ActionBar with a custom back arrow
        if (actionBar != null) {
            actionBar.setDisplayShowTitleEnabled(false);
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24);
        }else{
            Toast.makeText(this,R.string.cannot_find_spot,Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /**
     * Initialises all UI components
     */
    private void initViews(){
        imageSlider = findViewById(R.id.spot_page_imageslider);
        nameView = findViewById(R.id.spot_page_name);
        locationView = findViewById(R.id.spot_page_location);
        phoneNumberView = findViewById(R.id.spot_page_phone_num);
        businessHourView = findViewById(R.id.spot_page_businesshour);
        descriptionView = findViewById(R.id.spot_page_description);
        followButton = findViewById(R.id.spot_page_follow_btn);
        writeCommentButton = findViewById(R.id.spot_page_write_comment_btn);
        commentRecycler = findViewById(R.id.spot_page_comment_recycler_view);
    }

    /**
     * Initialises RecyclerView with a LinearLayoutManager and an adapter.
     */
    private void initRecyclerView(){
        commentAdaptorList = new ArrayList<>();
        commentAdaptor = new CommentAdaptor(commentAdaptorList);
        commentRecycler.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false));
        commentRecycler.setAdapter(commentAdaptor);
    }

    /**
     * Retrieves and displays spot details passed through an Intent.
     */
    private void loadSpotDetails(){
        Intent intent = getIntent();
        spot = (Spot) intent.getSerializableExtra("spot");
        if (spot != null) {
            displaySpotDetails();
            setImageSlider();
            updateCommentList();
        }
    }

    /**
     * Updates UI elements with the spot's information.
     */
    private void displaySpotDetails() {
        nameView.setText(spot.getName());
        locationView.setText(spot.getLocation());
        phoneNumberView.setText(spot.getPhoneNumber());
        businessHourView.setText(spot.getBusinessHours());
        descriptionView.setText(spot.getDescription());
    }

    /**
     * Sets images for the ImageSlider from spot's image URLs.
     */
    private void setImageSlider() {
        ArrayList<SlideModel> imageList = new ArrayList<>();
        imageList.add(new SlideModel(spot.getImageUrl1(), ScaleTypes.FIT));
        imageList.add(new SlideModel(spot.getImageUrl2(), ScaleTypes.FIT));
        imageSlider.setImageList(imageList);
    }


    /**
     * Update the list of comments by filtering out those made by blocked users.
     */
    private void updateCommentList(){
        SpotSystem spotSystem = SpotSystemConcrete.getInstance();
        List<Comment> comments = spotSystem.getCommentsById(spot.getId());
        filterComments(comments);
    }

    /**
     * Filters out comments made by blocked users.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void filterComments(List<Comment> comments) {
        //filter the block user comment
        List<Integer> blockUserList = userSystem.getBlockUserList();
        List<Comment> blockUserCommentList = new ArrayList<>();
        for(Comment comment : comments){
            int commentUserId = comment.getUserId();
            if(blockUserList.contains(commentUserId)){
                //filter
                continue;
            }
            blockUserCommentList.add(comment);
        }

        //flush clear first
        commentAdaptorList.clear();
        commentAdaptorList.addAll(blockUserCommentList);
        commentAdaptor.notifyDataSetChanged();
    }

    /**
     * Initialises the follow/unfollow button based on the user's current follow status.
     */
    private void initFollowButton() {
        setFollowStatus();
        followButton.setOnClickListener(view -> toggleFollowStatus());
    }

    /**
     * Set up text of button based on current follow status
     */
    private void setFollowStatus() {
        if (userSystem.getFollowList().contains(spot.getId())) {
            followButton.setText(R.string.unfollow);
        } else {
            followButton.setText(R.string.follow);
        }
    }

    /**
     * Toggles the follow status of the spot and updates the button text accordingly.
     */
    private void toggleFollowStatus() {
        if (followButton.getText().equals(getString(R.string.follow))) {
            followButton.setText(R.string.unfollow);
            userSystem.followSpot(spot.getId(), this);
        } else {
            followButton.setText(R.string.follow);
            userSystem.unfollowSpot(spot.getId(), this);
        }
    }

    /**
     * Set up action for the button for writing comments, linking to the comment activity.
     */
    private void initWriteCommentButton() {
        writeCommentButton.setOnClickListener(v -> {
            Intent toCommentPage = new Intent(this,CommentPageActivity.class);
            toCommentPage.putExtra("spot", spot);
            startActivity(toCommentPage);
        });
    }
}
