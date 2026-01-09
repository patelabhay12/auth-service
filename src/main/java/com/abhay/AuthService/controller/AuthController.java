package com.abhay.AuthService.controller;

import com.abhay.AuthService.dtos.UserInfoDto;
import com.abhay.AuthService.model.RefreshToken;
import com.abhay.AuthService.response.JwtResponseDTO;
import com.abhay.AuthService.service.JwtService;
import com.abhay.AuthService.service.RefreshTokenService;
import com.abhay.AuthService.service.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    private final UserDetailsServiceImpl userDetailsService;

    @PostMapping("auth/v1/signup")
    public ResponseEntity SignUpUser(@RequestBody UserInfoDto userInfoDto) {
        try {
            userDetailsService.signupUser(userInfoDto);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userInfoDto.getUsername());
            String jwtToken = jwtService.createToken(new HashMap<>(), userInfoDto.getUsername());
            return new ResponseEntity<>(JwtResponseDTO.builder().accessToken(jwtToken).token(refreshToken.getToken()).build(), HttpStatus.OK);
        } catch (Exception ex) {
            return new ResponseEntity<>("Exception in User Service", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
