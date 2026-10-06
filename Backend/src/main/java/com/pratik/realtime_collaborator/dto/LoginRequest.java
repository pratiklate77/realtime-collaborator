package com.pratik.realtime_collaborator.dto;

import lombok.Getter;

import java.util.ServiceLoader;

@Getter
public class LoginRequest {
    private String email;
    private String password;


}
