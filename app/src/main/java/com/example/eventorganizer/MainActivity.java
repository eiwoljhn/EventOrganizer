package com.example.eventorganizer;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    FirebaseAuth fAuth;
    EditText emailTxt, passwordTxt;
    TextView registerTxt;
    Button logInBtn, signInBtn;
    ProgressBar loginBar;
    String userID, userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        emailTxt = findViewById(R.id.emailID);
        passwordTxt = findViewById(R.id.passwordID);

        loginBar = findViewById(R.id.logInBar);

        registerTxt = findViewById(R.id.registerTxt);

        logInBtn = findViewById(R.id.logInBtn);
        signInBtn = findViewById(R.id.signInBtn);

        fAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = fAuth.getCurrentUser();


        if (!isConnectedToInternet()) {
            Toast.makeText(this, "No internet connection. Closing application.", Toast.LENGTH_LONG).show();

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                onBackPressed();
            }

            onBackPressed();
        } else {
            if (currentUser != null) {
                loginBar.setVisibility(View.VISIBLE);

                emailTxt.setVisibility(View.INVISIBLE);
                passwordTxt.setVisibility(View.INVISIBLE);
                logInBtn.setVisibility(View.INVISIBLE);
                signInBtn.setVisibility(View.INVISIBLE);
                registerTxt.setVisibility(View.INVISIBLE);

                String userId = currentUser.getUid(); // Get the user ID
                redirectToNextActivity(userId);
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void signUp(View view){
        Intent intent = new Intent(MainActivity.this, SignIn.class);
        startActivity(intent);
    }

    public void logIn(View view) {
        String email, password;

        email = emailTxt.getText().toString().trim();
        password = passwordTxt.getText().toString().trim();

        if(TextUtils.isEmpty(email)){
            emailTxt.setError("Please provide an email.");
            return;
        }

        if(TextUtils.isEmpty(password)){
            passwordTxt.setError("Please provide a password.");
            return;
        }

        loginBar.setVisibility(View.VISIBLE);

        fAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    userID = fAuth.getCurrentUser().getUid();
                    redirectToNextActivity(userID);

                } else {
                    Toast.makeText(MainActivity.this, "An Error occurred: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    loginBar.setVisibility(View.INVISIBLE);
                }
            }
        });

    }

    public void redirectToNextActivity(String userID){
        SessionManager sessionManager = new SessionManager(MainActivity.this);
        sessionManager.createSession(userID, new SessionManager.SessionCreationCallback() {
            @Override
            public void onSessionCreated() {
                // Retrieve userRole from shared preferences after session creation
                userRole = sessionManager.getUserRole();

                if(userRole != null && userRole.equals("Admin")){
                    Toast.makeText(MainActivity.this, "Hi Admin, please refer to the web app.", Toast.LENGTH_LONG).show();
                    sessionManager.logout();
                    fAuth.signOut();

                    loginBar.setVisibility(View.INVISIBLE);

                    emailTxt.setText("");
                    passwordTxt.setText("");

                    return;
                }

                Intent intent;
                if (userRole != null && userRole.equals("Participant")) {
                    intent = new Intent(MainActivity.this, AttendeeLandingPage.class);
                } else {
                    intent = new Intent(MainActivity.this, OrganizerLandingPage.class);
                }

                startActivity(intent);
                finish();
            }

            @Override
            public void onError(Exception e) {
                // Handle the error case
                Toast.makeText(MainActivity.this, "Failed to create session: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                loginBar.setVisibility(View.INVISIBLE);
            }
        });
    }

    @Override
    public void onBackPressed() {

        super.onBackPressed();
        finishAffinity();  // Exit the app completely
    }

    private boolean isConnectedToInternet() {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

}