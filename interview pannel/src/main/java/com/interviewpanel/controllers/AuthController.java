package com.interviewpanel.controllers;

import com.interviewpanel.services.AuthService;

public class AuthController {
    public static boolean login(String username, String password) {
        return AuthService.authenticate(username, password);
    }
}