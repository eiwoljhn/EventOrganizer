package com.example.eventorganizer;

import android.content.SharedPreferences;
import android.content.Context;

public class EventManager {
    private static final String PREF_NAME = "EventSessionPreferences";
    private static final String KEY_EVENT_ID = "eventID";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public EventManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save the event ID
    public void saveEventID(String eventID) {
        editor.putString(KEY_EVENT_ID, eventID);
        editor.apply();
    }

    // Retrieve the event ID
    public String getEventID() {
        return sharedPreferences.getString(KEY_EVENT_ID, null);
    }

    // Clear the event ID
    public void clearEventID() {
        editor.remove(KEY_EVENT_ID);
        editor.apply();
    }
}
