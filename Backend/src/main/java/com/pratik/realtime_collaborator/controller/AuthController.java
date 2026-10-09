package com.pratik.realtime_collaborator.controller;

import com.pratik.realtime_collaborator.dto.CreateUser;
import com.pratik.realtime_collaborator.dto.LoginRequest;
import com.pratik.realtime_collaborator.model.User;
import com.pratik.realtime_collaborator.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;

    }

    @PostMapping("/api/auth/register")
    public User register(@RequestBody CreateUser createUser){
        User user;
        user = authService.saveUser(createUser);
        System.out.println("USer Saved with info :: "+ user.toString());
        return user;
    }

    @PostMapping("/api/auth/login")
    public User login(@RequestBody LoginRequest loginRequest){
        String email=loginRequest.getEmail();
        String password = loginRequest.getPassword();
        return authService.login(email, password);
    }






}
