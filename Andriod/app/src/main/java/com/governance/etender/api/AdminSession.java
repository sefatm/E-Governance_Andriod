package com.governance.etender.api;

import android.content.Context;
import android.content.SharedPreferences;

public class AdminSession {

    private static final String PREFS = "admin_prefs";

    public static void save(Context context, int id, String name, String email,
                             String role, String token, String refreshToken) {
        save(context, id, name, email, role, null, token, refreshToken);
    }

    public static void save(Context context, int id, String name, String email,
                             String role, String photoUrl, String token, String refreshToken) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit()
                .putInt("admin_id", id)
                .putString("admin_name", name)
                .putString("admin_email", email)
                .putString("admin_role", role)
                .putString("admin_photo_url", photoUrl)
                .putString("admin_token", token)
                .putString("admin_refresh_token", refreshToken)
                .apply();
    }

    public static int getId(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("admin_id", 0);
    }

    public static String getEmail(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("admin_email", "");
    }

    public static String getPhotoUrl(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("admin_photo_url", null);
    }

    public static String getToken(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String token = prefs.getString("admin_token", null);
        return token != null ? "Bearer " + token : null;
    }

    public static String getName(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("admin_name", "");
    }

    public static String getRole(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("admin_role", "");
    }

    public static boolean isLoggedIn(Context context) {
        return getToken(context) != null;
    }

    /** Updates the cached name/email/photo after a profile edit, keeping the
     *  existing token/refreshToken/role untouched. */
    public static void updateLocalProfile(Context context, String name, String email, String photoUrl) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        if (name != null)     editor.putString("admin_name", name);
        if (email != null)    editor.putString("admin_email", email);
        if (photoUrl != null) editor.putString("admin_photo_url", photoUrl);
        editor.apply();
    }

    public static void clear(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
    }
}
