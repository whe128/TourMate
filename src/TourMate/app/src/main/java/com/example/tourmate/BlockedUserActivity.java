package com.example.tourmate;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MenuItem;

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
import java.util.List;

import adaptors.BlockedUserAdaptor;
import control.UserSystem;
import control.impl.UserSystemConcrete;
import model.User;

/**
 * An Activity that displays the list of blocked users for the logged user.
 */
public class BlockedUserActivity extends AppCompatActivity {
    //UI component
    RecyclerView blocked_recycler;

    //maintain the recycler view, use follow list and adaptor
    List<User> blockedUserList;
    BlockedUserAdaptor blockedUserAdaptor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_blocked_user);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        blocked_recycler = findViewById(R.id.blocked_user_recycler_view);
        initToolbar();
        initRecyclerView();
        putBlockList();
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
     * This method refreshes the blocked user list by calling putBlockList() when go back to this activity.
     */
    @Override
    public void onResume() {
        super.onResume();
        //flush the comment spot
        putBlockList();
    }

    /**
     * show the blocked user list which comes from the UserSystem and. Update the information in
     * the RecyclerView.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void putBlockList() {
        UserSystem userSystem = UserSystemConcrete.getInstance();
        User user = userSystem.getLoggedUser();
        if (user == null) {
            return;
        }
        //get the block user list first
        //there are the spot id
        List<Integer> blockeUserList = userSystem.getBlockUserList();

        // Find the RecyclerView in the layout and set it up
        blockedUserList.clear();
        for (int blockedUserId : blockeUserList) {
            User blokcedUser = userSystem.getUserById(blockedUserId);
            if (blokcedUser == null) {
                continue;
            }
            blockedUserList.add(blokcedUser);
        }

        // Set a staggered grid layout manager with 2 columns for displaying the viewpoints
        blocked_recycler.setLayoutManager(new LinearLayoutManager(this));

        // Set the adapter for the RecyclerView to display the list of viewpoints
        blocked_recycler.setAdapter(blockedUserAdaptor);
        //after flush the list of block, notify the adaptor to show the new content of list
        blockedUserAdaptor.notifyDataSetChanged();
    }

    /**
     * Initialise the toolbar with action button (back arrow) that have a custom image
     */
    private void initToolbar(){
        Toolbar toolbar = findViewById(R.id.blocked_user_page_toolbar);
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
     * Initializes the RecyclerView and its adapter.
     */
    private void initRecyclerView(){
        blockedUserList = new ArrayList<>();
        blockedUserAdaptor = new BlockedUserAdaptor(blockedUserList);
        blocked_recycler.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false));
        blocked_recycler.setAdapter(blockedUserAdaptor);
    }
}
