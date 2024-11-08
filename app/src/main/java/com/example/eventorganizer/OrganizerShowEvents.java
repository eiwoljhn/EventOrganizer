package com.example.eventorganizer;

public class OrganizerShowEvents {
    private String eventName;
    private String eventDescription;
    private String eventVenue;
    private String eventDate;
    private String eventTime;
    private String eventID;

    // Empty constructor required for Firestore
    public OrganizerShowEvents() {}

    // Constructor
    public OrganizerShowEvents(String eventName, String eventDescription, String eventVenue, String eventDate, String eventTime, String eventID) {
        this.eventName = eventName;
        this.eventDescription = eventDescription;
        this.eventVenue = eventVenue;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.eventID = eventID;
    }

    // Getters
    public String getEventName() { return eventName; }
    public String getEventDescription() { return eventDescription; }
    public String getEventVenue() { return eventVenue; }
    public String getEventDate() { return eventDate; }
    public String getEventTime() { return eventTime; }
    public String getEventID() { return eventID; }
}
