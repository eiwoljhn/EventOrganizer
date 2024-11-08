package com.example.eventorganizer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import java.util.List;

public class AttendeeShowEventsAdapter extends RecyclerView.Adapter<AttendeeShowEventsAdapter.EventViewHolder> {

    private List<DocumentSnapshot> eventList;

    public AttendeeShowEventsAdapter(List<DocumentSnapshot> eventList) {
        this.eventList = eventList;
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
    }

    @Override
    public int getItemCount() {
        return eventList.size();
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
