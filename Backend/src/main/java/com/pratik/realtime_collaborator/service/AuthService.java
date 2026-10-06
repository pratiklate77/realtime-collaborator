package com.pratik.realtime_collaborator.service;

import com.pratik.realtime_collaborator.dto.CreateUser;
import com.pratik.realtime_collaborator.mapper.UserMapper;
import com.pratik.realtime_collaborator.model.User;
import com.pratik.realtime_collaborator.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public AuthService(UserRepository userRepository, UserMapper userMapper){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public User saveUser(CreateUser userDto){
        User user = new User();
        user = userMapper.mapUserWithUserDto(userDto, user);

        return  userRepository.save(user);
    }

    public User login(String email, String password ){
        User user = userRepository.findByEmailAndPassword(email, password);
        if (user == null) {
            System.out.println("Email or password is incorrecet !!");
            return null;
        }
        return user;
    }

}
