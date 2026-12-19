package com.example.societyhub.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.societyhub.data.model.User;

/** Persists the logged-in session (who, role, managed society) in SharedPreferences. */
public class SessionManager {
    private static final String PREFS = "society_session";
    private static final String K_ID = "user_id", K_NAME = "name", K_EMAIL = "email",
            K_ROLE = "role", K_SOCIETY = "society_id", K_NOTIF = "notif_enabled";

    private final SharedPreferences prefs;

    public SessionManager(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveSession(User u) {
        prefs.edit().putLong(K_ID, u.id).putString(K_NAME, u.name).putString(K_EMAIL, u.email)
                .putString(K_ROLE, u.role).putInt(K_SOCIETY, u.societyId).apply();
    }

    public boolean isLoggedIn() { return prefs.getLong(K_ID, -1) != -1; }
    public long getUserId() { return prefs.getLong(K_ID, -1); }
    public String getName() { return prefs.getString(K_NAME, ""); }
    public String getEmail() { return prefs.getString(K_EMAIL, ""); }
    public boolean isAdmin() { return User.ROLE_ADMIN.equals(prefs.getString(K_ROLE, User.ROLE_STUDENT)); }
    public int getSocietyId() { return prefs.getInt(K_SOCIETY, 0); }

    public boolean areNotificationsEnabled() { return prefs.getBoolean(K_NOTIF, true); }
    public void setNotificationsEnabled(boolean on) { prefs.edit().putBoolean(K_NOTIF, on).apply(); }

    public void clear() {
        prefs.edit().remove(K_ID).remove(K_NAME).remove(K_EMAIL).remove(K_ROLE).remove(K_SOCIETY).apply();
    }
}
