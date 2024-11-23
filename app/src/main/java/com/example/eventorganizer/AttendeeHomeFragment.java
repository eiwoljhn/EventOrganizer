package com.example.eventorganizer;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AttendeeHomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AttendeeHomeFragment extends Fragment {

    TextView nameTxt;
    String name;

    private RecyclerView attendeeEventsRecView;
    private AttendeeShowEventsAdapter adapter;
    private FirebaseFirestore firestore;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public AttendeeHomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AttendeeHomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AttendeeHomeFragment newInstance(String param1, String param2) {
        AttendeeHomeFragment fragment = new AttendeeHomeFragment();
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
        View view = inflater.inflate(R.layout.fragment_attendee_home, container, false);
        Context context = getActivity();

        nameTxt = view.findViewById(R.id.userNameID);

        SessionManager sessionManager = new SessionManager(context);
        name = sessionManager.getUserName();

        nameTxt.setText(name);

        attendeeEventsRecView = view.findViewById(R.id.attendeeEventsRecViewID);
        attendeeEventsRecView.setLayoutManager(new LinearLayoutManager(getContext()));

        firestore = FirebaseFirestore.getInstance();
        loadEvents();

        // Inflate the layout for this fragment
        return view;
    }

    private void loadEvents() {
        firestore.collection("events")
                .whereEqualTo("status", "Active")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<DocumentSnapshot> events = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        events.add(document);
                    }
                    adapter = new AttendeeShowEventsAdapter(events, getContext());
                    attendeeEventsRecView.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {
                    // Handle any errors
                });
    }
}