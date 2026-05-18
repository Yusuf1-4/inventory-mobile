package com.inventory.mobile.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME  = "InventorySession";
    private static final String KEY_TOKEN  = "token";
    private static final String KEY_NAME   = "user_name";
    private static final String KEY_EMAIL  = "user_email";
    private static final String KEY_ROLE   = "user_role";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs  = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveSession(String token, String name, String email, String role) {
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_NAME,  name);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_ROLE,  role);
        editor.apply();
    }

    public String getToken()     { return prefs.getString(KEY_TOKEN, null); }
    public String getUserName()  { return prefs.getString(KEY_NAME,  null); }
    public String getUserEmail() { return prefs.getString(KEY_EMAIL, null); }
    public String getUserRole()  { return prefs.getString(KEY_ROLE,  null); }

    public boolean isLoggedIn() { return getToken() != null; }

    public void clearSession() { editor.clear().apply(); }
}
