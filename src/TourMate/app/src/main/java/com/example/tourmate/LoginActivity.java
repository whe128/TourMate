package com.example.tourmate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import control.SpotSystem;
import control.impl.SpotSystemConcrete;
import control.impl.UserSystemConcrete;
import control.UserSystem;

/**
 * LoginActivity handles the user authentication process.
 * This activity is launched when the app is initialized and navigates to HomePageActivity upon successful login.
 */
public class LoginActivity extends AppCompatActivity {
    // UI Components
    private EditText userName_field; // Input field for username
    private EditText password_field; // Input field for password
    private Button loginBtn;

    //System Components
    private UserSystem userSystem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize components and set up event handlers
        initUIComponents();
        initUserSystem();
        initLoginBTNAction();
    }

    /**
     * Initialize the user system and load user data from the repository.
     */
    private void initUserSystem(){
        userSystem = UserSystemConcrete.getInstance();
        userSystem.loadUsers(this);
    }

    /**
     * Initialize UI components from the layout.
     */
    private void initUIComponents(){
        userName_field = findViewById(R.id.login_text_username);    // Username input field
        password_field = findViewById(R.id.login_text_password);    // Password input field
        loginBtn = findViewById(R.id.login_btn_login);       // Login button
    }

    /**
     * Set up the login button click listener.
     */
    private void initLoginBTNAction(){
        loginBtn.setOnClickListener(v -> {
            // Get the input from EditText fields
            String username = userName_field.getText().toString().trim();
            String password = password_field.getText().toString().trim();

            // Check if the user system is loaded
            if(userSystem == null){
                Toast.makeText(LoginActivity.this, R.string.error_login, Toast.LENGTH_SHORT).show();
            } else {
                // Attempt to authenticate the user
                if (authenticate(username,password)){
                    // If authentication is successful, navigate to HomePageActivity
                    Intent intent = new Intent(this, HomePageActivity.class);
                    startActivity(intent);
                    finish();
                }else{
                    // If authentication fails, show an error toast
                    Toast.makeText(LoginActivity.this, R.string.error_authentication, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Authenticate the user using the provided username and password.
     *
     * @param username the entered username
     * @param password the entered password
     * @return true if authentication is successful, false otherwise
     */
    private boolean authenticate (String username, String password){
        if(userSystem.authentication(username, password)){
            // If authentication is successful, load additional app data

            //load the spot data
            SpotSystem spotSystem = SpotSystemConcrete.getInstance();
            spotSystem.loadSpot(this);
            spotSystem.loadComments(this);

            //load login user related data
            userSystem.loadFollow(this);
            userSystem.loadBlock(this);
            return true;
        }
        // Authentication failed
        return false;
    }
}
