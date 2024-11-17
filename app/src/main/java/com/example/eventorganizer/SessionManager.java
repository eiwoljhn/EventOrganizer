package com.example.eventorganizer;
import android.content.Context;
import android.content.SharedPreferences;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;


public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_USER_ID = "userID";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_ROLE = "userRole";
    private static final String KEY_ACC_CREATED = "dateCreated";
    private static final String KEY_ACC_UPDATED = "dateUpdated";
    private static final String KEY_ACC_DELETED = "dateDeleted";

    private SharedPreferences sharedPreferences;
    private FirebaseFirestore firestore;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        firestore = FirebaseFirestore.getInstance();
    }

    public interface SessionCreationCallback {
        void onSessionCreated();
        void onError(Exception e);
    }


    public void createSession(String userID, SessionCreationCallback callback) {
        firestore.collection("users").document(userID)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            DocumentSnapshot document = task.getResult();
                            String userName = document.getString("userName");
                            String userEmail = document.getString("userEmail");
                            String userRole = document.getString("userRole");
                            String dateCreated = document.getString("dateCreated");
                            String dateUpdated = document.getString("dateUpdated");
                            String dateDeleted = document.getString("dateDeleted");

                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString(KEY_USER_ID, userID);
                            editor.putString(KEY_USER_NAME, userName);
                            editor.putString(KEY_USER_EMAIL, userEmail);
                            editor.putString(KEY_USER_ROLE, userRole);
                            editor.putString(KEY_ACC_CREATED, dateCreated);
                            editor.putString(KEY_ACC_UPDATED, dateUpdated);
                            editor.putString(KEY_ACC_DELETED, dateDeleted);
                            editor.apply();

                            // Trigger the success callback
                            callback.onSessionCreated();
                        } else {
                            // Trigger the error callback if task is unsuccessful
                            callback.onError(task.getException());
                        }
                    }
                });
    }

    public String getUserID() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }

    public void setUserName(String userName) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_NAME, userName);
        editor.apply();
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, null);
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, null);
    }

    public String getUserRole() {
        return sharedPreferences.getString(KEY_USER_ROLE, null);
    }

    public String getAccCreated() {
        return sharedPreferences.getString(KEY_ACC_CREATED, null);
    }

    public String getAccUpdated() {
        return sharedPreferences.getString(KEY_ACC_UPDATED, null);
    }

    public void setAccUpdated(String accUpdated) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_ACC_UPDATED, accUpdated);
        editor.apply();
    }

    public String getAccDeleted() {
        return sharedPreferences.getString(KEY_ACC_DELETED, null);
    }

    public void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
}
