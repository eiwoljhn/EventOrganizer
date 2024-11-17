package com.example.eventorganizer;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OrganizerProfileFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OrganizerProfileFragment extends Fragment {

    TextView nameTxt, emailTxt, dateCreatedTxt, dateUpdatedTxt;
    Button logOutBtn, editAccBtn, deleteAccBtn;
    String name, email, dateCreated, dateUpdated;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public OrganizerProfileFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment OrganizerProfileFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static OrganizerProfileFragment newInstance(String param1, String param2) {
        OrganizerProfileFragment fragment = new OrganizerProfileFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_organizer_profile, container, false);

        nameTxt = view.findViewById(R.id.nameID);
        emailTxt = view.findViewById(R.id.emailID);
        dateCreatedTxt = view.findViewById(R.id.dateCreatedID);
        dateUpdatedTxt = view.findViewById(R.id.dateUpdatedID);

        setAccDetails();

        editAccBtn = view.findViewById(R.id.editAccBtn);
        editAccBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showChangeNameDialog();
            }
        });

        deleteAccBtn = view.findViewById(R.id.deleteAccBtn);
        deleteAccBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                deleteAccConfirmation();
            }
        });

        logOutBtn = view.findViewById(R.id.logOutBtn);
        logOutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logOutConfirmation();
            }
        });

        // Inflate the layout for this fragment
        return view;
    }

    private void setAccDetails(){
        SessionManager sessionManager = new SessionManager(getContext());
        name = sessionManager.getUserName();
        email = sessionManager.getUserEmail();
        dateCreated = sessionManager.getAccCreated();
        dateUpdated = sessionManager.getAccUpdated();

        nameTxt.setText(name);
        emailTxt.setText(email);
        dateCreatedTxt.setText(dateCreated);
        dateUpdatedTxt.setText(dateUpdated);
    }

    private void showChangeNameDialog() {
        // Create an AlertDialog Builder
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Change Account Name");

        // Inflate the custom layout for the dialog
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_change_name, null);
        builder.setView(dialogView);

        // Initialize the EditText and buttons from the custom layout
        EditText newNameEditText = dialogView.findViewById(R.id.newNameEditText);

        // Set the dialog buttons
        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = newNameEditText.getText().toString().trim();
            if (!newName.isEmpty()) {
                SessionManager sessionManager = new SessionManager(getContext());
                String userID = sessionManager.getUserID();

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                String currentDate = sdf.format(new Date());

                FirebaseFirestore.getInstance().collection("users").document(userID)
                        .update("userName", newName,
                                "dateUpdated", currentDate)
                        .addOnSuccessListener(unused -> {
                            sessionManager.setUserName(newName);
                            sessionManager.setAccUpdated(currentDate);

                            nameTxt.setText(newName);
                            dateUpdatedTxt.setText(currentDate);

                            Toast.makeText(getContext(), "Name updated successfully", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(getContext(), "Failed to update name: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                Toast.makeText(getContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show();
            }


        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        // Show the dialog
        builder.create().show();
    }

    private void logOutConfirmation(){
        // Create an AlertDialog to confirm log out
        new AlertDialog.Builder(requireContext())
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        logOut();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void logOut(){
        SessionManager sessionManager = new SessionManager(getActivity());
        sessionManager.logout();

        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(getActivity(), MainActivity.class);
        startActivity(intent);
    }

    private void deleteAccConfirmation(){
        // Create an AlertDialog to confirm log out
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteUserAccount();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void deleteUserAccount() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            // Get the user ID
            SessionManager sessionManager = new SessionManager(getContext());
            String userID = sessionManager.getUserID();

            // Get the current date to set in Firestore
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String currentDate = sdf.format(new Date());

            // Update Firestore document first
            FirebaseFirestore.getInstance().collection("users").document(userID)
                    .update("dateUpdated", currentDate, "dateDeleted", currentDate)
                    .addOnCompleteListener(updateTask -> {
                        if (updateTask.isSuccessful()) {
                            // If Firestore update is successful, delete the user account
                            user.delete()
                                    .addOnCompleteListener(deleteTask -> {
                                        if (deleteTask.isSuccessful()) {
                                            // Notify the user that the account has been deleted
                                            Toast.makeText(getContext(), "User account deleted successfully", Toast.LENGTH_SHORT).show();

                                            // Log out the user and redirect to the login screen
                                            sessionManager.logout();
                                            Intent intent = new Intent(getContext(), MainActivity.class);
                                            startActivity(intent);
                                            getActivity().finish();
                                        } else {
                                            // Handle account deletion failure
                                            Toast.makeText(getContext(), "Failed to delete account: " + deleteTask.getException(), Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        } else {
                            // Handle Firestore update failure
                            Toast.makeText(getContext(), "Failed to update Firestore: " + updateTask.getException(), Toast.LENGTH_SHORT).show();
                        }
                    });

        } else {
            Toast.makeText(getContext(), "No user is currently signed in.", Toast.LENGTH_SHORT).show();
        }
    }
}