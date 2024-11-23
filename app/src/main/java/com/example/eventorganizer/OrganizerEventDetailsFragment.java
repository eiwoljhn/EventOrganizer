package com.example.eventorganizer;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OrganizerEventDetailsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OrganizerEventDetailsFragment extends Fragment {

    TextView eventNameDetailsTxt, eventDescriptionDetailsTxt, eventVenueDetailsTxt,
            eventDateDetailsTxt, eventTimeDetailsTxt, eventidDetailsTxt, totalAttEvDetTxt,
            eventStatusID;
    String eventName, eventDescription, eventVenue, eventDate, eventTime, eventID, status;
    Button editEventBtn, deleteEventBtn, showAttendaceBtn;
    FloatingActionButton eventAttScanBtn;
    FirebaseFirestore fStore;
    RecyclerView attendeesRecyclerView;
    OrganizerShowAttendeesAdapter attendeesAdapter;
    List<OrganizerEventAttendee> organizerEventAttendeeList;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public OrganizerEventDetailsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment OrganizerEventDetailsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static OrganizerEventDetailsFragment newInstance(String param1, String param2) {
        OrganizerEventDetailsFragment fragment = new OrganizerEventDetailsFragment();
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
        View view = inflater.inflate(R.layout.fragment_organizer_event_details, container, false);

        fStore = FirebaseFirestore.getInstance();

        EventManager eventManager = new EventManager(getContext());
        eventID = eventManager.getEventID();

        eventNameDetailsTxt = view.findViewById(R.id.eventNameDetailsID);
        eventDescriptionDetailsTxt = view.findViewById(R.id.eventDescriptionDetailsID);
        eventVenueDetailsTxt = view.findViewById(R.id.eventVenueDetailsID);
        eventDateDetailsTxt = view.findViewById(R.id.eventDateDetailsID);
        eventTimeDetailsTxt = view.findViewById(R.id.eventTimeDetailsID);
        eventidDetailsTxt = view.findViewById(R.id.eventIdDetailsID);
        eventStatusID = view.findViewById(R.id.eventStatusID);

        totalAttEvDetTxt = view.findViewById(R.id.totalAttendeesEvDetID);

        eventidDetailsTxt.setText(eventID);

        setEventDetails();

        attendeesRecyclerView = view.findViewById(R.id.attendeesRecyclerView);
        attendeesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        organizerEventAttendeeList = new ArrayList<>();
        attendeesAdapter = new OrganizerShowAttendeesAdapter(organizerEventAttendeeList);
        attendeesRecyclerView.setAdapter(attendeesAdapter);

        editEventBtn = view.findViewById(R.id.editEventBtn);
        editEventBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editEvent();
            }
        });

        deleteEventBtn = view.findViewById(R.id.deleteEventBtn);
        deleteEventBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                deleteEvent();
            }
        });

        showAttendaceBtn = view.findViewById(R.id.showAttendanceBtn);
        showAttendaceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fetchAttendees();
            }
        });

        eventAttScanBtn = view.findViewById(R.id.eventAttScanBtn);
        eventAttScanBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                attendanceScan();
            }
        });

        // Inflate the layout for this fragment
        return view;
    }

    public void setEventDetails(){
        fStore.collection("events").document(eventID)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            // Retrieve the field values
                            eventName = document.getString("eventName");
                            eventDescription = document.getString("eventDescription");
                            eventVenue = document.getString("eventVenue");
                            eventDate = document.getString("eventDate");
                            eventTime = document.getString("eventTime");
                            status = document.getString("status");

                            eventNameDetailsTxt.setText(eventName);
                            eventDescriptionDetailsTxt.setText(eventDescription);
                            eventVenueDetailsTxt.setText(eventVenue);
                            eventDateDetailsTxt.setText(eventDate);
                            eventTimeDetailsTxt.setText(eventTime);
                            eventStatusID.setText("Status: " + status);
                        } else {
                            Toast.makeText(getContext(), "No such document with ID: " + eventID, Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getContext(), "Failed to get document: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchAttendees() {
        // Clear the current list and reset the count before fetching new attendees
        organizerEventAttendeeList.clear();
        attendeesAdapter.notifyDataSetChanged(); // Notifies the adapter that the dataset has changed
        totalAttEvDetTxt.setText("0"); // Reset the total attendance count to 0

        fStore.collection("attendance")
                .whereEqualTo("eventID", eventID)
                .get()
                .addOnSuccessListener(attendanceSnapshot -> {
                    if (!attendanceSnapshot.isEmpty()) {
                        for (DocumentSnapshot doc : attendanceSnapshot.getDocuments()) {
                            String participantID = doc.getString("participantID");
                            fetchParticipantDetails(participantID);
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to fetch attendees.", Toast.LENGTH_SHORT).show());
    }

    private void fetchParticipantDetails(String participantID) {
        fStore.collection("users")
                .document(participantID)
                .get()
                .addOnSuccessListener(userSnapshot -> {
                    if (userSnapshot.exists()) {
                        String name = userSnapshot.getString("userName");
                        String email = userSnapshot.getString("userEmail");
                        organizerEventAttendeeList.add(new OrganizerEventAttendee(name, email));
                        attendeesAdapter.notifyDataSetChanged();
                        totalAttEvDetTxt.setText(String.valueOf(organizerEventAttendeeList.size()));
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to fetch participant details.", Toast.LENGTH_SHORT).show());
    }

    public void editEvent(){
        if (getActivity() instanceof OrganizerLandingPage) {
            ((OrganizerLandingPage) getActivity()).editEvents();
        }
    }

    public void deleteEvent(){
        fStore.collection("attendance")
                .whereEqualTo("eventID", eventID)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                            String docID = document.getId();
                            fStore.collection("attendance").document(docID)
                                    .delete()
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(getContext(), "Error deleting attendance record: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        }
                    }

                    // Step 2: Delete the event after all attendance records are deleted
                    fStore.collection("events").document(eventID)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Event deleted successfully", Toast.LENGTH_SHORT).show();

                                EventManager eventManager = new EventManager(getContext());
                                eventManager.clearEventID();

                                if (getActivity() instanceof OrganizerLandingPage) {
                                    ((OrganizerLandingPage) getActivity()).deleteEventResult();
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Error deleting event: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to retrieve attendance records: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    public void attendanceScan(){
        ScanOptions options = new ScanOptions();
        options.setPrompt("Volume up to set flash on.");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(CaptureAct.class);
        barLauncher.launch(options);
    }

    ActivityResultLauncher<ScanOptions> barLauncher = registerForActivityResult(new ScanContract(), result -> {
        // Guard clause for null scan result
        if (result.getContents() == null) return;

        String scannedID = result.getContents();

        // Fetch the user document using the scanned ID
        fStore.collection("users").document(scannedID).get().addOnCompleteListener(task -> {
            // Guard clause for failed Firestore request
            if (!task.isSuccessful()) {
                Toast.makeText(getContext(), "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            DocumentSnapshot document = task.getResult();

            // Guard clause for user not found
            if (!document.exists()) {
                new AlertDialog.Builder(getContext())
                        .setTitle("User Not Found")
                        .setMessage("No user found.")
                        .setPositiveButton("Ok", (dialogInterface, i) -> dialogInterface.dismiss())
                        .show();
                return;
            }

            // Get user details
            String name = document.getString("userName");
            String email = document.getString("userEmail");

            // Create attendance map
            Map<String, Object> attendance = new HashMap<>();
            attendance.put("eventID", eventID);
            attendance.put("participantID", scannedID);

            // Check if attendance record already exists
            fStore.collection("attendance")
                    .whereEqualTo("eventID", eventID)
                    .whereEqualTo("participantID", scannedID)
                    .get()
                    .addOnCompleteListener(queryTask -> {
                        // Guard clause for failed attendance query
                        if (!queryTask.isSuccessful()) {
                            Toast.makeText(getContext(), "Error checking existing attendance: " + queryTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Guard clause for existing attendance record
                        if (!queryTask.getResult().isEmpty()) {
                            new AlertDialog.Builder(getContext())
                                    .setTitle("Duplicate Attendance")
                                    .setMessage("This user has already been marked for attendance for this event:\n\n" + name + "\n" + email)
                                    .setPositiveButton("Ok", (dialogInterface, i) -> dialogInterface.dismiss())
                                    .setCancelable(false)
                                    .show();
                            return;
                        }

                        // Add new attendance record
                        fStore.collection("attendance").add(attendance)
                                .addOnSuccessListener(documentReference -> {
                                    new AlertDialog.Builder(getContext())
                                            .setTitle("Saved User Details")
                                            .setMessage("Participant\n\n\t" + name + "\n\t" + email + "\n\nHas been saved for attendance.")
                                            .setPositiveButton("Ok", (dialogInterface, i) -> dialogInterface.dismiss())
                                            .setCancelable(false)
                                            .show();

                                })
                                .addOnFailureListener(e -> {
                                    new AlertDialog.Builder(getContext())
                                            .setTitle("User Details")
                                            .setMessage("Error saving attendance of:\n\n" + name + "\n" + email)
                                            .setPositiveButton("Ok", (dialogInterface, i) -> dialogInterface.dismiss())
                                            .setCancelable(false)
                                            .show();
                                });
                    });
        });
    });

}