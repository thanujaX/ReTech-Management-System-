package com.retech.session;

public final class Session {

    private static final Session INSTANCE = new Session();
    private String username;

    private Session() {}

    public static Session getInstance() {
        return INSTANCE;
    }

    public void start(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public boolean isActive() {
        return username != null && !username.isBlank();
    }

    public void clear() {
        username = null;
    }
}
