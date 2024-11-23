package com.example.eventorganizer;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OrganizerEditEventFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OrganizerEditEventFragment extends Fragment {

    private static final int MAP_ACTIVITY_REQUEST_CODE = 1;

    EditText eventNameTxt, eventDescriptionTxt, eventVenueTxt, eventDateTxt, eventTimeTxt;
    String eventName, eventDescription, eventVenue, eventDate, eventTime, eventID, status;
    Switch statusID;
    TextView statusTextID;
    Button editEventBtn;
    ProgressBar editEventProgressBar;
    FirebaseFirestore fStore;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public OrganizerEditEventFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment OrganizerEditEventFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static OrganizerEditEventFragment newInstance(String param1, String param2) {
        OrganizerEditEventFragment fragment = new OrganizerEditEventFragment();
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
        View view = inflater.inflate(R.layout.fragment_organizer_edit_event, container, false);
        fStore = FirebaseFirestore.getInstance();

        EventManager eventManager = new EventManager(getContext());
        eventID = eventManager.getEventID();

        eventNameTxt = view.findViewById(R.id.eventNameID);
        eventDescriptionTxt = view.findViewById(R.id.eventDescriptionID);
        eventVenueTxt = view.findViewById(R.id.eventVenueID);
        eventDateTxt = view.findViewById(R.id.eventDateID);
        eventTimeTxt = view.findViewById(R.id.eventTimeID);
        statusID = view.findViewById(R.id.statusID);
        statusTextID = view.findViewById(R.id.statusTextID);
        editEventProgressBar = view.findViewById(R.id.editEventProgressBar);

        setEventDetails();

        eventVenueTxt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openMapActivity();
            }
        });

        eventDateTxt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                datePicker();
            }
        });

        eventTimeTxt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                timePicker();
            }
        });

        statusID.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Update the TextView based on the Switch state
            if (isChecked) {
                statusTextID.setText("Active");
            } else {
                statusTextID.setText("Inactive");
            }
        });

        editEventBtn = view.findViewById(R.id.editEventBtn);
        editEventBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editEvent();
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

                            eventNameTxt.setText(eventName);
                            eventDescriptionTxt.setText(eventDescription);
                            eventVenueTxt.setText(eventVenue);
                            eventDateTxt.setText(eventDate);
                            eventTimeTxt.setText(eventTime);
                            statusTextID.setText(status);

                            if(status.equals("Active")){
                                statusID.setChecked(true);
                            } else {
                                statusID.setChecked(false);
                            }
                        } else {
                            Toast.makeText(getContext(), "No such document with ID: " + eventID, Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getContext(), "Failed to get document: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void openMapActivity() {
        Intent mapIntent = new Intent(getActivity(), MapActivity.class);
        startActivityForResult(mapIntent, MAP_ACTIVITY_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MAP_ACTIVITY_REQUEST_CODE && resultCode == getActivity().RESULT_OK) {
            if (data != null) {
                String selectedAddress = data.getStringExtra("selectedAddress");
                eventVenueTxt.setText(selectedAddress);
            }
        }
    }

    public void datePicker(){
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(getContext(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int pickedYear, int pickedMonth, int pickedDay) {
                String date = String.format("%02d/%02d/%d", pickedDay, pickedMonth + 1, pickedYear);
                eventDateTxt.setText(date);
            }
        },year, month, day);
        dialog.show();
    }

    public void timePicker(){
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(getContext(), new TimePickerDialog.OnTimeSetListener() {
            @Override
            public void onTimeSet(TimePicker timePicker, int pickedHour, int pickedMinute) {
                // Format the time in 12-hour format with AM/PM
                String period = pickedHour >= 12 ? "PM" : "AM";
                int formattedHour = pickedHour % 12;
                if (formattedHour == 0) {
                    formattedHour = 12; // Handle 12 PM and 12 AM cases
                }

                String formattedTime = String.format("%02d:%02d %s", formattedHour, pickedMinute, period);
                eventTimeTxt.setText(formattedTime);
            }
        }, hour, minute, false);
        dialog.show();
    }

    public void editEvent(){

        // Get the updated details from the EditText fields
        eventName = eventNameTxt.getText().toString().trim();
        eventDescription = eventDescriptionTxt.getText().toString().trim();
        eventVenue = eventVenueTxt.getText().toString().trim();
        eventDate = eventDateTxt.getText().toString().trim();
        eventTime = eventTimeTxt.getText().toString().trim();
        status = statusTextID.getText().toString().trim();

        if(TextUtils.isEmpty(eventName)){
            eventNameTxt.setError("Please provide an Event Name.");
            return;
        }

        if(TextUtils.isEmpty(eventDescription)){
            eventDescriptionTxt.setError("Please provide an Event Description.");
            return;
        }

        if(TextUtils.isEmpty(eventVenue)){
            eventVenueTxt.setError("Please provide an Event Venue.");
            return;
        }

        if(TextUtils.isEmpty(eventDate)){
            eventDateTxt.setError("Please provide an Event Date.");
            return;
        }

        if(TextUtils.isEmpty(eventTime)){
            eventTimeTxt.setError("Please provide an Event Time.");
            return;
        }

        // Show the progress bar while updating
        editEventProgressBar.setVisibility(View.VISIBLE);

        // Create a map with the updated values
        Map<String, Object> updatedEvent = new HashMap<>();
        updatedEvent.put("eventName", eventName);
        updatedEvent.put("eventDescription", eventDescription);
        updatedEvent.put("eventVenue", eventVenue);
        updatedEvent.put("eventDate", eventDate);
        updatedEvent.put("eventTime", eventTime);
        updatedEvent.put("status", status);

        // Update the document in Firestore
        fStore.collection("events").document(eventID)
                .update(updatedEvent)
                .addOnSuccessListener(aVoid -> {
                    // Hide the progress bar and show success message
                    editEventProgressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Event details updated successfully.", Toast.LENGTH_SHORT).show();

                    if (getActivity() instanceof OrganizerLandingPage) {
                        ((OrganizerLandingPage) getActivity()).eventDetails();
                    }
                })
                .addOnFailureListener(e -> {
                    // Hide the progress bar and show error message
                    editEventProgressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Failed to update event: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}