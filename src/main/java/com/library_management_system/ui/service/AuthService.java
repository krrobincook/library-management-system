package com.library_management_system.ui.service;

import java.util.List;

/**
 * Manages the user's session data (token, roles, etc.) across the application.
 * This class uses the Singleton design pattern to ensure only one instance exists.
 */
public class AuthService {

    // The single, static instance of this class
    private static AuthService instance;

    // Fields to store the session data
    private String token;
    private String username;
    private List<String> roles;

    /**
     * Private constructor to prevent anyone else from creating a new instance.
     */
    private AuthService() {
        // Private constructor for Singleton
    }

    /**
     * The only way to get the instance of this class.
     *
     * @return The single AuthService instance.
     */
    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    /**
     * Stores the user's data after a successful login.
     * This is typically called by the LoginFrame.
     *
     * @param token    The JWT token from the backend.
     * @param username The user's username.
     * @param roles    A list of the user's roles (e.g., "ROLE_ADMIN").
     */
    public void storeLoginData(String token, String username, List<String> roles) {
        this.token = token;
        this.username = username;
        this.roles = roles;
    }

    /**
     * Clears all session data upon logout.
     */
    public void clearLoginData() {
        this.token = null;
        this.username = null;
        this.roles = null;
    }

    /**
     * Gets the current user's JWT token.
     *
     * @return The token string, or null if not authenticated.
     */
    public String getToken() {
        return token;
    }

    /**
     * Gets the current user's username.
     *
     * @return The username string, or null if not authenticated.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Checks if a user is currently authenticated.
     *
     * @return true if a token is present, false otherwise.
     */
    public boolean isAuthenticated() {
        return token != null && !token.isEmpty();
    }

    /**
     * Checks if the current user has admin privileges.
     *
     * @return true if the user's roles list contains "ROLE_ADMIN", false otherwise.
     */
    public boolean isAdmin() {
        return roles != null && roles.contains("ROLE_ADMIN");
    }

    /**
     * Gets the list of roles for the current user.
     *
     * @return The list of roles, or null if not authenticated.
     */
    public List<String> getRoles() {
        return roles;
    }
}

