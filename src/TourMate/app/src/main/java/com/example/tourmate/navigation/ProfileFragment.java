package com.example.tourmate.navigation;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import android.widget.ImageView;
import android.widget.TextView;

import com.example.tourmate.BlockedUserActivity;
import com.example.tourmate.LoginActivity;
import com.example.tourmate.R;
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
 * ProfileFragment is responsible for managing the user's profile page, which includes
 * a logout button and a display of the user's followed spots.
 * This fragment is used as part of the HomePageActivity and is activated when the user selects
 * the 'profile' icon from the navigation bar.
 */
public class ProfileFragment extends Fragment {
    // Number of columns in the staggered grid layout for the RecyclerView
    private static final int SPAN_COUNT = 2;

    //UI component
    private ImageView profile_image;
    private TextView username_textView;
    private Button logout_button;
    private RecyclerView spot_recycler;
    private Button blocked_list_button;

    //maintain the recycler view, use follow list and adaptor
    List<Spot> followSpotList;
    SpotAdaptor followAdaptor;
    /**
     * Called to have the fragment instantiate its user interface view.
     * This sets up the profile page with a logout button and a list of favorite spots.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        //init
        initUIComponents(view);
        initRecyclerView();
        //put information
        putUserProfile();
        putFollowImage();

        // Set up the logout button and define its action when clicked
        logout_button.setOnClickListener(v->logOutButtonClick(view));
        //go to the block list activity
        blocked_list_button.setOnClickListener(v->blockedListButtonClick(view));
        return view;
    }

    /**
     * main for flush the follow Spot list for every time return to this fragment
     */
    @Override
    public void onResume() {
        super.onResume();
        //flush the follow spot
        putFollowImage();
    }

    /**
     * Initializes the UI components by binding them to their corresponding views in the layout.
     * @param view The root view of the fragment
     */
    private void initUIComponents(View view){
        //initialize the component
        profile_image = view.findViewById(R.id.frag_profile_image);
        username_textView = view.findViewById(R.id.frag_profile_username);
        logout_button = view.findViewById(R.id.frag_profile_logout);
        spot_recycler = view.findViewById(R.id.frag_profile_recyclerview);
        blocked_list_button = view.findViewById(R.id.frag_profile_block_list);
    }

    /**
     * Initializes the RecyclerView for displaying the list of followed spots.
     */
    private void initRecyclerView() {
        // Setting up the comments
        followSpotList = new ArrayList<>();
        followAdaptor = new SpotAdaptor(followSpotList);
        // Set a staggered grid layout manager with 2 columns for displaying the viewpoints
        spot_recycler.setLayoutManager(new StaggeredGridLayoutManager(SPAN_COUNT, StaggeredGridLayoutManager.VERTICAL));
        // Set the adapter for the RecyclerView to display the list of viewpoints
        spot_recycler.setAdapter(followAdaptor);
    }

    /**
     * put the user's profile information
     */
    private void putUserProfile(){
        UserSystem userSystem = UserSystemConcrete.getInstance();

        User user = userSystem.getLoggedUser();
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
     * put the follow spot that the logged user followed, updates the list of
     * followed spots in the RecyclerView.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void putFollowImage(){
        UserSystem userSystem = UserSystemConcrete.getInstance();
        SpotSystem spotSystem = SpotSystemConcrete.getInstance();
        User user = userSystem.getLoggedUser();
        if(user == null){
            return;
        }

        //get the follow list first
        //there are the spot id
        List<Integer> followList = userSystem.getFollowList();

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

    /**
     * Action for the logout button click. the action is to
     * log out and go to the login activity
     *
     * @param view The view of this fragment.
     */
    private void logOutButtonClick(View view){
        //first should clear the user in the userSystem
        UserSystemConcrete.getInstance().logOut();
        // Navigate to Log in Activity when the logout button is clicked
        Intent intent = new Intent(view.getContext(), LoginActivity.class);
        startActivity(intent);
    }

    /**
     * Action for the click event for the blocked list button.
     * This action is go to the BlockedUserActivity
     *
     * @param view The view of this fragment.
     */
    private void blockedListButtonClick(View view){
        Intent intent = new Intent(view.getContext(), BlockedUserActivity.class);
        startActivity(intent);
    }
}
