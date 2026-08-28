package com.brainstudio.paystream.auth.service;

import com.brainstudio.paystream.auth.dto.RegisterDto;
import com.brainstudio.paystream.auth.dto.RegistrationResponseDto;
import com.brainstudio.paystream.auth.exception.UserAlreadyRegisteredException;
import com.brainstudio.paystream.auth.model.Role;
import com.brainstudio.paystream.auth.model.Users;
import com.brainstudio.paystream.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UserRegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationResponseDto registerNewUser(RegisterDto registerDto){

        if(userRepository.existsByUsername(registerDto.getUsername()))
            throw new UserAlreadyRegisteredException("User with username : "+registerDto.getUsername()+" already exists");

        String passwordHash = passwordEncoder.encode(registerDto.getPassword());

        Users users = Users.builder()
                .username(registerDto.getUsername())
                .passwordHash(passwordHash)
                .role(Role.USER)
                .enabled(true)
                .createdAt(Instant.now())
                .build();

        Users savedUser = userRepository.save(users);

        return RegistrationResponseDto.builder()
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .build();

    }

}
