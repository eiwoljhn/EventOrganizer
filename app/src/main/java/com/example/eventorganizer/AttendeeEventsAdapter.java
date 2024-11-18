package com.example.eventorganizer;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import android.app.Dialog;
import android.widget.Button;
import android.widget.EditText;


import java.util.List;

public class AttendeeEventsAdapter extends RecyclerView.Adapter<AttendeeEventsAdapter.EventViewHolder> {

    private Context context;
    private List<String> eventIDs;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String userID;

    public AttendeeEventsAdapter(Context context, List<String> eventIDs, String userID) {
        this.context = context;
        this.eventIDs = eventIDs;
        this.userID = userID;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.show_events_card, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        String eventID = eventIDs.get(position);

        // Get event data from Firestore
        db.collection("events").document(eventID)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String eventName = documentSnapshot.getString("eventName");
                        String eventDescription = documentSnapshot.getString("eventDescription");
                        String eventVenue = documentSnapshot.getString("eventVenue");
                        String eventDate = documentSnapshot.getString("eventDate");
                        String eventTime = documentSnapshot.getString("eventTime");

                        // Set data in views
                        holder.eventName.setText(eventName);
                        holder.eventDescription.setText(eventDescription);
                        holder.eventVenue.setText(eventVenue);
                        holder.eventDate.setText(eventDate);
                        holder.eventTime.setText(eventTime);

                        // Set click listener for showing details in a dialog
                        holder.itemView.setOnClickListener(view -> {
                            // Create and show the custom dialog
                            View dialogView = LayoutInflater.from(context).inflate(R.layout.attendee_show_event_details, null);

                            // Initialize dialog views
                            EditText eventNameEditText = dialogView.findViewById(R.id.eventDetailsNameID);
                            EditText eventDescriptionEditText = dialogView.findViewById(R.id.eventDetailsDescriptionID);
                            EditText eventVenueEditText = dialogView.findViewById(R.id.eventDetailsVenueID);
                            EditText eventDateEditText = dialogView.findViewById(R.id.eventDetailsDateID);
                            EditText eventTimeEditText = dialogView.findViewById(R.id.eventDetailsTimeID);
                            Button closeButton = dialogView.findViewById(R.id.closeButtonID);

                            // Set data in the dialog views
                            eventNameEditText.setText(eventName);
                            eventDescriptionEditText.setText(eventDescription);
                            eventVenueEditText.setText(eventVenue);
                            eventDateEditText.setText(eventDate);
                            eventTimeEditText.setText(eventTime);

                            // Disable editing in the EditText fields
                            eventNameEditText.setFocusable(false);
                            eventDescriptionEditText.setFocusable(false);
                            eventVenueEditText.setFocusable(false);
                            eventDateEditText.setFocusable(false);
                            eventTimeEditText.setFocusable(false);

                            AlertDialog.Builder builder = new AlertDialog.Builder(context);
                            builder.setView(dialogView)
                                    .setCancelable(false);
                            AlertDialog dialog = builder.create();
                            dialog.show();

                            // Close button listener
                            closeButton.setOnClickListener(v -> dialog.dismiss());
                        });
                    }
                });
    }

    @Override
    public int getItemCount() {
        return eventIDs.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {

        TextView eventName, eventDescription, eventVenue, eventDate, eventTime;

        public EventViewHolder(View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.eventNameCardID);
            eventDescription = itemView.findViewById(R.id.eventDescriptionCardID);
            eventVenue = itemView.findViewById(R.id.eventVenueCardID);
            eventDate = itemView.findViewById(R.id.eventDateCardID);
            eventTime = itemView.findViewById(R.id.eventTimeCardID);
        }
    }
}
