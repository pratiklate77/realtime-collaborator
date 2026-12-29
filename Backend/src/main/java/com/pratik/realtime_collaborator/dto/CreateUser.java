package com.pratik.realtime_collaborator.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CreateUser {
    private String username;
    private String email;
    private String password;
    
}


