package com.example.tourmate;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;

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

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import adaptors.CommentAdaptor;
import control.SpotSystem;
import control.UserSystem;
import control.impl.SpotSystemConcrete;
import control.impl.UserSystemConcrete;
import model.Comment;
import model.Spot;
import model.User;


/**
 * An Activity that displays comments for a specific spot.
 * Users can view comments and send new comments related to the spot.
 */
public class CommentPageActivity extends AppCompatActivity {
    //UI component
    EditText commenttEditText;
    Button sendButton;
    RecyclerView commentRecycler;

    //maintain the recycler view, use follow list and adaptor
    List<Comment> commentViewList;
    CommentAdaptor commentAdaptor;

    //get from the previous activity, conveyed by intent
    Spot spot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_comment_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //initialization
        initUIComponent();
        initToolbar();
        loadSpotData();
        initRecyclerView();
        //set send button action
        sendButton.setOnClickListener(view -> sendComment());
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
     * main flush the comment of the spot
     */
    @Override
    public void onResume() {
        super.onResume();
        //flush the comment spot
        if (spot != null) {
            //flush the comment spot
            putCommentList();
        }
    }

    /**
     * Initializes the UI components for the activity.
     */
    private void initUIComponent(){
        commenttEditText = findViewById(R.id.comment_input);
        sendButton = findViewById(R.id.send_comment_button);
        commentRecycler = findViewById(R.id.comment_page_comments);
    }

    /**
     * Initialise the toolbar with action button (back arrow) that have a custom image
     */
    private void initToolbar(){
        Toolbar toolbar = findViewById(R.id.comment_page_toolbar);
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
     * load the data of spot from the previous activity
     */
    private void loadSpotData(){
        //get the spot from the intent
        Intent intent = getIntent();
        spot = (Spot) intent.getExtras().getSerializable("spot");
    }

    /**
     * Sends a comment to the spot and updates the comment list.
     * The comment is added to the comment list and the adapter is notified of data changes.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void sendComment(){
        //get comment string from editText
        String commentString = commenttEditText.getText().toString();
        //clear the text
        if(commentString.isEmpty()){
            //hint that empty comment cannot send
            Toast.makeText(this,R.string.context_empty,Toast.LENGTH_SHORT).show();
            return;
        }
        commenttEditText.setText("");

        SpotSystem spotSystem = SpotSystemConcrete.getInstance();
        User user = UserSystemConcrete.getInstance().getLoggedUser();
        if(user == null){
            return;
        }
        Comment comment = new Comment(user.getUid(),spot.getId(),commentString);
        spotSystem.sendComment(comment,this);

        //put at the top, so add the comment at the first
        if(commentViewList != null){
            commentViewList.add(0, comment);
        }
        //flush the adaptor
        if(commentAdaptor != null){
            commentAdaptor.notifyDataSetChanged();
        }
    }

    /**
     * Initializes the RecyclerView for displaying messages.
     * This method sets up the RecyclerView, assigns a layout manager, bind to the adapter.
     */
    private void initRecyclerView() {
        // Setting up the comments
        commentViewList = new LinkedList<>();
        commentAdaptor = new CommentAdaptor(commentViewList);
        commentRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        commentRecycler.setAdapter(commentAdaptor);
    }


    /**
     * Fetches the comments related to the spot and updates the comment view list.
     * It filters out comments from blocked users.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void putCommentList() {
        if (spot == null) {
            return;
        }
        SpotSystem spotSystem = SpotSystemConcrete.getInstance();
        List<Comment> commentList = spotSystem.getCommentsById(spot.getId());

        //filter the block user comment
        UserSystem userSystem = UserSystemConcrete.getInstance();
        List<Integer> blockUserList = userSystem.getBlockUserList();
        List<Comment> blockUserCommentList = new ArrayList<>();
        for (Comment comment : commentList) {
            int commentUserId = comment.getUserId();
            if (blockUserList.contains(commentUserId)) {
                //filter
                continue;
            }
            blockUserCommentList.add(comment);
        }

        //clear first for flush
        commentViewList.clear();
        commentViewList.addAll(blockUserCommentList);
        commentAdaptor.notifyDataSetChanged();
    }
}
