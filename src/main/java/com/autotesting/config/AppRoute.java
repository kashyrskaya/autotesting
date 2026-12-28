package com.autotesting.config;

public enum AppRoute {
    MAIN("/"),
    LOGIN("/admin"),
    ADMIN_ROOMS("/admin/rooms");

    private static final String BASE_URL = System.getProperty("baseUrl", "https://automationintesting.online");

    private final String path;

    AppRoute(String path) {
        this.path = path;
    }

    public String fullUrl() {
        return BASE_URL + path;
    }
}
