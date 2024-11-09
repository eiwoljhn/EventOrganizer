package com.example.eventorganizer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrganizerShowEventsAdapter extends RecyclerView.Adapter<OrganizerShowEventsAdapter.ViewHolder> {

    private List<OrganizerShowEvents> organizerShowEventsList;

    // Constructor
    public OrganizerShowEventsAdapter(List<OrganizerShowEvents> organizerShowEventsList) {
        this.organizerShowEventsList = organizerShowEventsList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_events_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrganizerShowEvents organizerShowEvents = organizerShowEventsList.get(position);

        holder.eventName.setText(organizerShowEvents.getEventName());
        holder.eventDescription.setText(organizerShowEvents.getEventDescription());
        holder.eventVenue.setText(organizerShowEvents.getEventVenue());
        holder.eventDate.setText(organizerShowEvents.getEventDate());
        holder.eventTime.setText(organizerShowEvents.getEventTime());
        holder.eventID.setText(organizerShowEvents.getEventID());

        // Set OnClickListener for the CardView
        holder.itemView.setOnClickListener(view -> {
            // Get the event ID from the TextView
            String eventID = organizerShowEvents.getEventID();

            // Store the event ID using SharedPreferences
            EventManager eventManager = new EventManager(view.getContext());
            eventManager.saveEventID(eventID);

            // Call the eventClick() method in OrganizerLandingPage
            if (view.getContext() instanceof OrganizerLandingPage) {
                ((OrganizerLandingPage) view.getContext()).eventClick();
            }
        });
    }

    @Override
    public int getItemCount() {
        return organizerShowEventsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView eventName, eventDescription, eventVenue, eventDate, eventTime, eventID;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.eventNameCardID);
            eventDescription = itemView.findViewById(R.id.eventDescriptionCardID);
            eventVenue = itemView.findViewById(R.id.eventVenueCardID);
            eventDate = itemView.findViewById(R.id.eventDateCardID);
            eventTime = itemView.findViewById(R.id.eventTimeCardID);
            eventID = itemView.findViewById(R.id.eventIdCardID);
        }
    }
}
