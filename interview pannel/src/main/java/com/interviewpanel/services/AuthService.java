package com.interviewpanel.services;

import com.interviewpanel.models.User;
import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private static final Map<String, User> users = new HashMap<>();

    static {
        // Initialize with some users
        users.put("admin", new User("admin", "admin123", "ADMIN"));
        users.put("recruiter", new User("recruiter", "recruiter123", "RECRUITER"));
    }

    public static boolean authenticate(String username, String password) {
        User user = users.get(username);
        return user != null && user.getPassword().equals(password);
    }
}