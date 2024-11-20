package com.example.eventorganizer;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.eventorganizer.databinding.ActivityOrganizerLandingPageBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class OrganizerLandingPage extends AppCompatActivity {

    BottomNavigationView OrganizerBottomNavigationView;
    private long backPressedTime;
    private Toast backToast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        ActivityOrganizerLandingPageBinding binding;
        binding = ActivityOrganizerLandingPageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        OrganizerBottomNavigationView = findViewById(R.id.OrganizerBottomNavigationView);

        replaceFragment(new OrganizerHomeFragment());

        // Set up BottomNavigationView listener
        binding.OrganizerBottomNavigationView.setOnItemSelectedListener(item -> {
            // Use if-else instead of switch
            if (item.getItemId() == R.id.OrganizerHomeID) {
                replaceFragment(new OrganizerHomeFragment());
            } else if (item.getItemId() == R.id.OrganizerEventsID) {
                replaceFragment(new OrganizerEventsFragment());
            } else if (item.getItemId() == R.id.OrganizerProfileID) {
                replaceFragment(new OrganizerProfileFragment());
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
                .replace(R.id.OrganizerFrameLayout, fragment)
                .commit();
    }

    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.OrganizerFrameLayout);

        if (currentFragment instanceof OrganizerEventsFragment ||
                currentFragment instanceof OrganizerProfileFragment ) {
            // If the current fragment is AttendedEvents or Profile, switch to Home fragment
            replaceFragment(new OrganizerHomeFragment());

            OrganizerBottomNavigationView.setSelectedItemId(R.id.OrganizerHomeID);
        } else if (currentFragment instanceof OrganizerAddEventFragment) {
            replaceFragment(new OrganizerEventsFragment());
        } else if (currentFragment instanceof OrganizerEventDetailsFragment) {
            EventManager eventManager = new EventManager(this);
            eventManager.clearEventID();

            replaceFragment(new OrganizerEventsFragment());
        } else if (currentFragment instanceof OrganizerEditEventFragment) {
            replaceFragment(new OrganizerEventDetailsFragment());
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

    public void addEvent() {
//        Toast.makeText(this , "asdfasdfas", Toast.LENGTH_SHORT).show();
        replaceFragment(new OrganizerAddEventFragment());
    }

    public void addEventResult(){
        replaceFragment(new OrganizerEventsFragment());
    }

    public void eventDetails(){
        replaceFragment(new OrganizerEventDetailsFragment());
    }

    public void editEvents(){
        replaceFragment(new OrganizerEditEventFragment());
    }

    public void deleteEventResult(){
        replaceFragment(new OrganizerEventsFragment());
    }
}