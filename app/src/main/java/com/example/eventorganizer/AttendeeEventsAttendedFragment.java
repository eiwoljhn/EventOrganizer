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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AttendeeEventsAttendedFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AttendeeEventsAttendedFragment extends Fragment {

    TextView totalEventsAttendedIDTxt;
    String userID;
    FirebaseFirestore fStore;
    RecyclerView recyclerView;
    AttendeeEventsAdapter adapter;
    List<String> eventIDs = new ArrayList<>();

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public AttendeeEventsAttendedFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AttendeeEventsAttendedFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AttendeeEventsAttendedFragment newInstance(String param1, String param2) {
        AttendeeEventsAttendedFragment fragment = new AttendeeEventsAttendedFragment();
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
        View view = inflater.inflate(R.layout.fragment_attendee_events_attended, container, false);
        Context context = getContext();
        fStore = FirebaseFirestore.getInstance();

        SessionManager sessionManager = new SessionManager(context);
        userID = sessionManager.getUserID();

        recyclerView = view.findViewById(R.id.attendeeEventsAttendedRecViewID);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        totalEventsAttendedIDTxt = view.findViewById(R.id.totalEventsAttendedID);

        fetchEventsAttended();

        // Inflate the layout for this fragment
        return view;
    }

    public void fetchEventsAttended(){
        // Fetch events the user attended
        fStore.collection("attendance")
                .whereEqualTo("participantID", userID)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // Loop through the query result and add event IDs to the list
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String eventID = document.getString("eventID");
                            eventIDs.add(eventID);
                        }

                        // Set the total number of events attended
                        int totalEventsAttended = eventIDs.size();
                        totalEventsAttendedIDTxt.setText("" + totalEventsAttended);

                        // Set the adapter for the RecyclerView to display the events
                        adapter = new AttendeeEventsAdapter(getContext(), eventIDs, userID);
                        recyclerView.setAdapter(adapter);
                    } else {
                        // Handle case when no events are attended
                        totalEventsAttendedIDTxt.setText("0");
                    }
                });
    }


}