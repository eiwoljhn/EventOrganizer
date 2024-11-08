package com.example.eventorganizer;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SignIn extends AppCompatActivity {

    EditText nameTxt, emailTxt, passwordTxt, confirmPassTxt;
    ProgressBar progressBar;
    FirebaseAuth fAuth;
    FirebaseFirestore fStore;
    String userID, currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);

        nameTxt = findViewById(R.id.nameID);
        emailTxt = findViewById(R.id.emailID);
        passwordTxt = findViewById(R.id.passwordID);
        confirmPassTxt = findViewById(R.id.confirmPasswordID);

        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();

        progressBar = findViewById(R.id.progressBar);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        currentDate = sdf.format(new Date());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.signInActivityID), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void signUpAcc(View view) {
        String name, email, password, confirmPass;

        name = nameTxt.getText().toString().trim();
        email = emailTxt.getText().toString().trim();
        password = passwordTxt.getText().toString().trim();
        confirmPass = confirmPassTxt.getText().toString().trim();

        if(TextUtils.isEmpty(name)){
            nameTxt.setError("Please provide a name.");
            return;
        }

        if(TextUtils.isEmpty(email)){
            emailTxt.setError("Please provide an email.");
            return;
        }

        if(TextUtils.isEmpty(password)){
            passwordTxt.setError("Please provide a password.");
            return;
        }

        if (password.length() < 8) {
            passwordTxt.setError("Password length must be 8 characters or higher.");
            return;
        }

        if (!password.matches(".*[A-Z].*")) {
            passwordTxt.setError("Password must contain at least one uppercase character.");
            return;
        }

        if (!password.matches(".*[a-z].*")) {
            passwordTxt.setError("Password must contain at least one lowercase character.");
            return;
        }

        if (!password.matches(".*\\d.*")) {
            passwordTxt.setError("Password must contain at least one numeric character.");
            return;
        }

        if (!password.matches(".*[!@#$%^&*()\\-_=+{}|?>.<,:;~`’\"\\[\\]/\\\\].*")) {
            passwordTxt.setError("Password must contain at least one special character.");
            return;
        }

        if (!password.equals(confirmPass)) {
            confirmPassTxt.setError("Passwords do not match.");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        fAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    userID = fAuth.getCurrentUser().getUid();

                    DocumentReference documentReference = fStore.collection("users").document(userID);
                    Map<String, Object> user = new HashMap<>();
                    user.put("userName", name);
                    user.put("userEmail", email);
                    user.put("userRole", "Participant");
                    user.put("dateCreated", currentDate);
                    user.put("dateUpdated", "-");
                    user.put("dateDeleted", "-");
                    documentReference.set(user);

                    SessionManager sessionManager = new SessionManager(SignIn.this);
                    sessionManager.createSession(userID, new SessionManager.SessionCreationCallback() {
                        @Override
                        public void onSessionCreated() {
                            startActivity(new Intent(SignIn.this, AttendeeLandingPage.class));

                        }

                        @Override
                        public void onError(Exception e) {
                            // Handle error if session creation fails
                            Toast.makeText(SignIn.this, "Failed to create session: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.INVISIBLE);
                        }
                    });

                }else{
                    Toast.makeText(SignIn.this, "An Error uccurred: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.INVISIBLE);
                }
            }
        });

    }



}