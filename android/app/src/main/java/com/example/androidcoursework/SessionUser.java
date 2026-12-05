package com.example.androidcoursework;

/** User information kept in memory for the current session. Never store a password here. */
public final class SessionUser {
    private final String login;
    private final int id;

    public SessionUser(String login, int id) {
        this.id = id;
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Login must not be empty");
        }
        this.login = login;
    }

    public String getLogin() {
        return login;
    }
}
