package com.example.javaproject;

public class SessionManager {

    // Example variable to hold the current user's session data
    private static String currentUser;

    // Call this method to clear session data (for logout)
    public static void clearSession() {
        currentUser = null;
        // You can add any additional cleanup logic here.
        System.out.println("Session cleared");
    }

    // Optionally, you can add methods to set or get session data.
    public static void setCurrentUser(String user) {
        currentUser = user;
    }

    public static String getCurrentUser() {
        return currentUser;
    }
}
