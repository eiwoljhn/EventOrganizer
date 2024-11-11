package com.example.eventorganizer;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OrganizerHomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OrganizerHomeFragment extends Fragment {

    FirebaseFirestore fStore;
    TextView nameTxt, totalEventsIDTxt, totalAttendeesHomeIDTxt;
    String name, organizerID;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public OrganizerHomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment OrganizerHomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static OrganizerHomeFragment newInstance(String param1, String param2) {
        OrganizerHomeFragment fragment = new OrganizerHomeFragment();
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
        View view = inflater.inflate(R.layout.fragment_organizer_home, container, false);
        Context context = getActivity();
        fStore = FirebaseFirestore.getInstance();

        nameTxt = view.findViewById(R.id.organizerNameID);
        totalEventsIDTxt = view.findViewById(R.id.totalEventsID);
        totalAttendeesHomeIDTxt = view.findViewById(R.id.totalAttendeesHomeID);

        SessionManager sessionManager = new SessionManager(context);
        name = sessionManager.getUserName();
        organizerID = sessionManager.getUserID();

        nameTxt.setText(name);

        countTotalEventsAndAttendees(organizerID);

        // Inflate the layout for this fragment
        return view;
    }

    private void countTotalEventsAndAttendees(String organizerID) {
        CollectionReference eventsRef = fStore.collection("events");

        // Query events created by the organizer
        eventsRef.whereEqualTo("organizerID", organizerID).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot eventSnapshot = task.getResult();
                        int totalEvents = eventSnapshot.size();  // Count of events
                        final int[] totalAttendees = {0};

                        // Loop through each event to count attendees
                        for (DocumentSnapshot eventDoc : eventSnapshot) {
                            String eventID = eventDoc.getId();
                            CollectionReference attendanceRef = fStore.collection("attendance");

                            // Query attendance for the current event
                            attendanceRef.whereEqualTo("eventID", eventID).get()
                                    .addOnCompleteListener(attendanceTask -> {
                                        if (attendanceTask.isSuccessful()) {
                                            QuerySnapshot attendanceSnapshot = attendanceTask.getResult();
                                            totalAttendees[0] += attendanceSnapshot.size(); // Add number of attendees for this event

                                            // Update the TextViews with the final counts
                                            totalEventsIDTxt.setText(String.valueOf(totalEvents));
                                            totalAttendeesHomeIDTxt.setText(String.valueOf(totalAttendees[0]));
                                        } else {
                                            totalAttendeesHomeIDTxt.setText("0");
                                        }
                                    });
                        }
                    } else {
                        totalEventsIDTxt.setText("0");
                    }
                });
    }

}