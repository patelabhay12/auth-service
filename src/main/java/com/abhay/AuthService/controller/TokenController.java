package com.abhay.AuthService.controller;

import com.abhay.AuthService.model.RefreshToken;
import com.abhay.AuthService.request.AuthRequestDTO;
import com.abhay.AuthService.request.RefreshTokenRequestDTO;
import com.abhay.AuthService.response.JwtResponseDTO;
import com.abhay.AuthService.service.JwtService;
import com.abhay.AuthService.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
@RequiredArgsConstructor
public class TokenController {

    private final AuthenticationManager authenticationManager;

    private final RefreshTokenService refreshTokenService;

    private final JwtService jwtService;


    @PostMapping("auth/v1/login")
    public ResponseEntity AuthenticateAndGetToken(@RequestBody AuthRequestDTO authRequestDTO) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequestDTO.getUsername(), authRequestDTO.getPassword()));
        if (authentication.isAuthenticated()) {
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(authRequestDTO.getUsername());
            return new ResponseEntity<>(JwtResponseDTO.builder().accessToken(jwtService.createToken(new HashMap<>(), authRequestDTO.getUsername())).token(refreshToken.getToken()).build(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Exception in User Service", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/auth/v1/refreshToken")
    public JwtResponseDTO refreshToken(@RequestBody RefreshTokenRequestDTO refreshTokenRequestDTO) {

        return refreshTokenService.findByToken(refreshTokenRequestDTO.getToken()).map(refreshTokenService::varifyExpiration).map(RefreshToken::getUserInfo).map(userInfo -> {
            String accessToken = jwtService.createToken(new HashMap<>(), userInfo.getUsername());
            return JwtResponseDTO.builder().accessToken(accessToken).token(refreshTokenRequestDTO.getToken()).build();
        }).orElseThrow(() -> new RuntimeException("Refresh Token is not in DB ...!!!"));
    }
}
