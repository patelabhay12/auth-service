package com.abhay.AuthService.service;

import com.abhay.AuthService.model.RefreshToken;
import com.abhay.AuthService.model.UserInfo;
import com.abhay.AuthService.repository.RefreshTokenRepository;
import com.abhay.AuthService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {


    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;


    public RefreshToken createRefreshToken(String username) {
        UserInfo userInfoExtracted = userRepository.findByUsername(username);

        RefreshToken refreshToken = RefreshToken.builder().userInfo(userInfoExtracted).token(UUID.randomUUID().toString()).expiryDate(Instant.now().plusMillis(600000)).build();

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken varifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException(token.getToken() + "Refresh token is Expired. Please make a new login..!");
        }
        return token;
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }
}
