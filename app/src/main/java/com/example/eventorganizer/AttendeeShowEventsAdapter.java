package com.example.eventorganizer;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.List;

public class AttendeeShowEventsAdapter extends RecyclerView.Adapter<AttendeeShowEventsAdapter.EventViewHolder> {

    private List<DocumentSnapshot> eventList;
    private Context context;

    public AttendeeShowEventsAdapter(List<DocumentSnapshot> eventList, Context context) {
        this.eventList = eventList;
        this.context = context;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.show_events_card, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        DocumentSnapshot document = eventList.get(position);
        holder.bind(document);

        // Set OnClickListener for the card
        holder.itemView.setOnClickListener(v -> showEventDetailsDialog(document));
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    private void showEventDetailsDialog(DocumentSnapshot document) {
        // Inflate the custom layout for the dialog
        View dialogView = LayoutInflater.from(context).inflate(R.layout.attendee_show_event_details, null);

        // Initialize dialog views
        EditText eventName = dialogView.findViewById(R.id.eventDetailsNameID);
        EditText eventDescription = dialogView.findViewById(R.id.eventDetailsDescriptionID);
        EditText eventVenue = dialogView.findViewById(R.id.eventDetailsVenueID);
        EditText eventDate = dialogView.findViewById(R.id.eventDetailsDateID);
        EditText eventTime = dialogView.findViewById(R.id.eventDetailsTimeID);
        Button closeButton = dialogView.findViewById(R.id.closeButtonID);

        // Populate dialog fields with event details
        eventName.setText(document.getString("eventName"));
        eventDescription.setText(document.getString("eventDescription"));
        eventVenue.setText(document.getString("eventVenue"));
        eventDate.setText(document.getString("eventDate"));
        eventTime.setText(document.getString("eventTime"));

        // Make EditText fields non-editable
        eventName.setFocusable(false);
        eventDescription.setFocusable(false);
        eventVenue.setFocusable(false);
        eventDate.setFocusable(false);
        eventTime.setFocusable(false);

        // Create and show the dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setView(dialogView)
                .setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();

        // Close button listener
        closeButton.setOnClickListener(v -> dialog.dismiss());
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {

        TextView eventName, eventDescription, eventVenue, eventDate, eventTime, eventId;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.eventNameCardID);
            eventDescription = itemView.findViewById(R.id.eventDescriptionCardID);
            eventVenue = itemView.findViewById(R.id.eventVenueCardID);
            eventDate = itemView.findViewById(R.id.eventDateCardID);
            eventTime = itemView.findViewById(R.id.eventTimeCardID);
            eventId = itemView.findViewById(R.id.eventIdCardID);
        }

        public void bind(DocumentSnapshot document) {
            eventName.setText(document.getString("eventName"));
            eventDescription.setText(document.getString("eventDescription"));
            eventVenue.setText(document.getString("eventVenue"));
            eventDate.setText(document.getString("eventDate"));
            eventTime.setText(document.getString("eventTime"));
            eventId.setText(document.getId());
        }
    }
}
