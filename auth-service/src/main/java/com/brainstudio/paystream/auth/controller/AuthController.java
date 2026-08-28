package com.brainstudio.paystream.auth.controller;

import com.brainstudio.paystream.auth.dto.LoginRequest;
import com.brainstudio.paystream.auth.dto.LoginResponse;
import com.brainstudio.paystream.auth.dto.RegisterDto;
import com.brainstudio.paystream.auth.dto.RegistrationResponseDto;
import com.brainstudio.paystream.auth.service.JwtService;
import com.brainstudio.paystream.auth.service.LoginService;
import com.brainstudio.paystream.auth.service.UserRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRegistrationService userRegistrationService;
    private final LoginService loginService;

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponseDto> register(@RequestBody RegisterDto registerDto){

        RegistrationResponseDto registrationResponseDto = userRegistrationService
                .registerNewUser(registerDto);

        return new ResponseEntity<>(registrationResponseDto, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest){
        String token = loginService.login(loginRequest);
        LoginResponse loginResponse = new LoginResponse(token);
        return new ResponseEntity<>(loginResponse,HttpStatus.OK);
    }
}
