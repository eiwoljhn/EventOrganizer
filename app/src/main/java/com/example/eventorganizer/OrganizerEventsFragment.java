package com.example.eventorganizer;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OrganizerEventsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OrganizerEventsFragment extends Fragment {

    private String organizerID;
    private RecyclerView recyclerView;
    private OrganizerShowEventsAdapter adapter;
    private List<OrganizerShowEvents> organizerShowEventsList;
    private FirebaseFirestore db;
    FloatingActionButton addEventFloatingBtn;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public OrganizerEventsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment OrganizerEventsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static OrganizerEventsFragment newInstance(String param1, String param2) {
        OrganizerEventsFragment fragment = new OrganizerEventsFragment();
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
        View view = inflater.inflate(R.layout.fragment_organizer_events, container, false);

        SessionManager sessionManager = new SessionManager(getContext());
        organizerID = sessionManager.getUserID();

        recyclerView = view.findViewById(R.id.organizerEventsRecyclerViewID);
        db = FirebaseFirestore.getInstance();

        // Set up RecyclerView
        organizerShowEventsList = new ArrayList<>();
        adapter = new OrganizerShowEventsAdapter(organizerShowEventsList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Fetch events from Firestore
        fetchEventsFromFirestore();

        addEventFloatingBtn = view.findViewById(R.id.addEventFloatingBtn);
        addEventFloatingBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getActivity() instanceof OrganizerLandingPage) {
                    ((OrganizerLandingPage) getActivity()).addEvent();
                }
            }
        });

        // Inflate the layout for this fragment
        return view;
    }

    private void fetchEventsFromFirestore() {
        CollectionReference eventsRef = db.collection("events");

        eventsRef.whereEqualTo("organizerID", organizerID).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    organizerShowEventsList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        OrganizerShowEvents organizerShowEvents = new OrganizerShowEvents(
                                document.getString("eventName"),
                                document.getString("eventDescription"),
                                document.getString("eventVenue"),
                                document.getString("eventDate"),
                                document.getString("eventTime"),
                                document.getId() // Using document ID as eventID
                        );
                        organizerShowEventsList.add(organizerShowEvents);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    // Handle the error
                    e.printStackTrace();
                });
    }
}