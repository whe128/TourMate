package com.example.tourmate;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.tourmate.navigation.HomeFragment;
import com.example.tourmate.navigation.MessageFragment;
import com.example.tourmate.navigation.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * HomePageActivity manages the main user interface of the application.
 * It includes navigation through different fragments (Home, Message, Profile) via a bottom navigation bar.
 * This is the landing page of the application, and it dynamically loads different fragments
 * depending on the user's selection in the bottom navigation.
 */
public class HomePageActivity extends AppCompatActivity {
    // UI components
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_homepage);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get references to the BottomNavigationView and the FrameLayout (for fragment placement)
        bottomNavigationView = findViewById(R.id.home_page_bottome_navigation);

        // Initially the HomeFragment is loaded to FrameLayout
        replaceFragment(new HomeFragment());
        setupBottomNavigationListener();
    }

    /**
     * This method is used to replace the current fragment in the FrameLayout (R.id.hp_fl) with the provided fragment.
     *
     * @param fragment The fragment that will replace the current fragment displayed in the layout.
     */
    private void replaceFragment(Fragment fragment){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.home_page_frame_layout,fragment);
        fragmentTransaction.commit();
    }

    /**
     * Set up the actions for the bottom navigation bar.
     */
    private void setupBottomNavigationListener(){
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if(item.getItemId() == R.id.bn_home){
                replaceFragment(new HomeFragment());
            }else if(item.getItemId() == R.id.bn_message){
                replaceFragment(new MessageFragment());
            }else if(item.getItemId() == R.id.bn_profile){
                replaceFragment(new ProfileFragment());
            }

            return true;
        });
    }
}
