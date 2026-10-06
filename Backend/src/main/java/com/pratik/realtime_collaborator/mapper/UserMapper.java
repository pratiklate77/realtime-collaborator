package com.pratik.realtime_collaborator.mapper;

import com.pratik.realtime_collaborator.dto.CreateUser;
import com.pratik.realtime_collaborator.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User mapUserWithUserDto(CreateUser createUserDto, User user){
        user.setUserName(createUserDto.getUsername());
        user.setEmail(createUserDto.getEmail());
        user.setPassword(createUserDto.getPassword());
        return user;
    }
}
