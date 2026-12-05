package com.example.androidcoursework;
import android.content.Context;
import android.content.SharedPreferences;

import com.example.androidcoursework.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class SessionManager {
    private static final String PREFERENCES_NAME = "user_session";
    private static final String KEY_USER = "user";

    private final SharedPreferences preferences;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    public SessionManager(Context context) {
        this(context.getApplicationContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE));
    }

    SessionManager(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    public boolean saveUser(String response) {
        User user = parseUser(response);
        if (user == null) {
            return false;
        }

        // Išsaugome tik vartotojo duomenis, o slaptažodžio į įrenginį neįrašome.
        user.setPassword(null);
        preferences.edit().putString(KEY_USER, gson.toJson(user)).apply();
        return true;
    }

    public User getCurrentUser() {
        User user = parseUser(preferences.getString(KEY_USER, null));
        if (user == null) {
            clearSession();
        }
        return user;
    }

    public void clearSession() {
        preferences.edit().remove(KEY_USER).apply();
    }

    private User parseUser(String json) {
        try {
            User user = gson.fromJson(json, User.class);
            return user != null && user.getId() > 0 ? user : null;
        } catch (JsonParseException | DateTimeParseException e) {
            // Netinkami sesijos duomenys reiškia, kad reikia prisijungti iš naujo.
            return null;
        }
    }
}