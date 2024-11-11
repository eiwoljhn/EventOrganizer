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
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OrganizerProfileFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OrganizerProfileFragment extends Fragment {

    TextView nameTxt, emailTxt, dateCreatedTxt, dateUpdatedTxt;
    Button logOutBtn;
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

        Context context = getActivity();

        SessionManager sessionManager = new SessionManager(context);
        name = sessionManager.getUserName();
        email = sessionManager.getUserEmail();
        dateCreated = sessionManager.getAccCreated();
        dateUpdated = sessionManager.getAccUpdated();

        nameTxt.setText(name);
        emailTxt.setText(email);
        dateCreatedTxt.setText(dateCreated);
        dateUpdatedTxt.setText(dateUpdated);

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
}