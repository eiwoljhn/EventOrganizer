package com.example.eventorganizer;

public class OrganizerEventAttendee {
    private String name;
    private String email;

    public OrganizerEventAttendee() {
        // Empty constructor required for Firestore deserialization
    }

    public OrganizerEventAttendee(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
