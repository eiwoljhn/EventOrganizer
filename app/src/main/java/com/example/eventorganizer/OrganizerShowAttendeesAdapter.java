package com.example.eventorganizer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrganizerShowAttendeesAdapter extends RecyclerView.Adapter<OrganizerShowAttendeesAdapter.AttendeeViewHolder> {

    private List<OrganizerEventAttendee> organizerEventAttendeeList;

    public OrganizerShowAttendeesAdapter(List<OrganizerEventAttendee> organizerEventAttendeeList) {
        this.organizerEventAttendeeList = organizerEventAttendeeList;
    }

    @NonNull
    @Override
    public AttendeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_attendees_card, parent, false);
        return new AttendeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendeeViewHolder holder, int position) {
        OrganizerEventAttendee organizerEventAttendee = organizerEventAttendeeList.get(position);
        holder.attendeeName.setText(organizerEventAttendee.getName());
        holder.attendeeEmail.setText(organizerEventAttendee.getEmail());
    }

    @Override
    public int getItemCount() {
        return organizerEventAttendeeList.size();
    }

    public static class AttendeeViewHolder extends RecyclerView.ViewHolder {
        TextView attendeeName, attendeeEmail;

        public AttendeeViewHolder(@NonNull View itemView) {
            super(itemView);
            attendeeName = itemView.findViewById(R.id.attendeeNameCardID);
            attendeeEmail = itemView.findViewById(R.id.attendeeEmailCardID);
        }
    }
}
