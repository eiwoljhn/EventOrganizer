package com.example.eventorganizer;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.eventorganizer.databinding.ActivityAttendeeLandingPageBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AttendeeLandingPage extends AppCompatActivity {

    BottomNavigationView AttendeeBottomNavigationView;
    private long backPressedTime;
    private Toast backToast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        ActivityAttendeeLandingPageBinding binding;
        binding = ActivityAttendeeLandingPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        AttendeeBottomNavigationView = findViewById(R.id.AttendeeBottomNavigationView);

        replaceFragment(new AttendeeHomeFragment());

        // Set up BottomNavigationView listener
        binding.AttendeeBottomNavigationView.setOnItemSelectedListener(item -> {
            // Use if-else instead of switch
            if (item.getItemId() == R.id.AttendeeHomeID) {
                replaceFragment(new AttendeeHomeFragment());
            } else if (item.getItemId() == R.id.AttendeeQrID) {
                replaceFragment(new AttendeeQRCodeFragment());
            } else if (item.getItemId() == R.id.AttendeeAttendedID) {
                replaceFragment(new AttendeeEventsAttendedFragment());
            } else if (item.getItemId() == R.id.AttendeeProfileID) {
                replaceFragment(new AttendeeProfileFragment());
            } else {
                return false; // Return false if none of the IDs match
            }
            return true; // Return true to indicate item selection handled
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void replaceFragment(Fragment fragment){
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.AttendeeFrameLayout, fragment)
                .commit();
    }

    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.AttendeeFrameLayout);

        if (currentFragment instanceof AttendeeQRCodeFragment ||
                currentFragment instanceof AttendeeEventsAttendedFragment ||
                currentFragment instanceof AttendeeProfileFragment ) {

            // If the current fragment is AttendedEvents or Profile, switch to Home fragment
            replaceFragment(new AttendeeHomeFragment());
            AttendeeBottomNavigationView.setSelectedItemId(R.id.AttendeeHomeID);

        } else {
            // Check if back was pressed twice within 2 seconds
            if (backPressedTime + 2000 > System.currentTimeMillis()) {
                if (backToast != null) {
                    backToast.cancel();
                }
                super.onBackPressed();
                finishAffinity();  // Exit the app completely
            } else {
                // Show toast message to press back again to exit
                backToast = Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT);
                backToast.show();
            }
            backPressedTime = System.currentTimeMillis();
        }
    }


}