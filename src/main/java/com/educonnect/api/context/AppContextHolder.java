package com.educonnect.api.context;

public class AppContextHolder {

    private static final ThreadLocal<String> TERM = new ThreadLocal<>();

    private AppContextHolder() {}

    public static void set(String value) {
        TERM.set(value);
    }

    public static String get() {
        return TERM.get();
    }

    public static void clear() {
        TERM.remove();
    }
}
