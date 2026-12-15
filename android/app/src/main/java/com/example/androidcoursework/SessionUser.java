package com.example.androidcoursework;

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
