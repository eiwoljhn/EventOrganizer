package com.example.eventorganizer;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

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

import com.google.firebase.firestore.FirebaseFirestore;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OrganizerAddEventFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OrganizerAddEventFragment extends Fragment {

    private static final int MAP_ACTIVITY_REQUEST_CODE = 1;

    EditText eventNameTxt, eventDescriptionTxt, eventVenueTxt, eventDateTxt, eventTimeTxt;
    Button addEventBtn;
    Switch statusID;
    TextView statusTextID;
    ProgressBar addEventProgressBar;
    FirebaseFirestore fStore;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public OrganizerAddEventFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment OrganizerAddEventFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static OrganizerAddEventFragment newInstance(String param1, String param2) {
        OrganizerAddEventFragment fragment = new OrganizerAddEventFragment();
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
        View view = inflater.inflate(R.layout.fragment_organizer_add_event, container, false);
        fStore = FirebaseFirestore.getInstance();

        eventNameTxt = view.findViewById(R.id.eventNameID);
        eventDescriptionTxt = view.findViewById(R.id.eventDescriptionID);
        eventVenueTxt = view.findViewById(R.id.eventVenueID);
        eventDateTxt = view.findViewById(R.id.eventDateID);
        eventTimeTxt = view.findViewById(R.id.eventTimeID);
        statusID = view.findViewById(R.id.statusID);
        statusTextID = view.findViewById(R.id.statusTextID);
        addEventProgressBar = view.findViewById(R.id.addEventProgressBar);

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

        addEventBtn = view.findViewById(R.id.addEventBtn);
        addEventBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addEvent();
            }
        });

        // Inflate the layout for this fragment
        return view;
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

    public void addEvent(){
        String eventName, eventDescription, eventVenue, eventDate, eventTime, organizerID, status;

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

        addEventProgressBar.setVisibility(View.VISIBLE);

        SessionManager sessionManager = new SessionManager(getContext());
        organizerID = sessionManager.getUserID();

        // Create a map to store event details
        Map<String, Object> event = new HashMap<>();
        event.put("organizerID", organizerID);
        event.put("eventName", eventName);
        event.put("eventDescription", eventDescription);
        event.put("eventVenue", eventVenue);
        event.put("eventDate", eventDate);
        event.put("eventTime", eventTime);
        event.put("status", status);

        // Add a new document with a generated ID
        fStore.collection("events").add(event)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(getContext(), "Event Added.", Toast.LENGTH_SHORT).show();

                    if (getActivity() instanceof OrganizerLandingPage) {
                        ((OrganizerLandingPage) getActivity()).addEventResult();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "An error occurred while adding the event.", Toast.LENGTH_SHORT).show();
                    addEventProgressBar.setVisibility(View.INVISIBLE);
                });
    }


}