package com.abhay.AuthService.service;

import com.abhay.AuthService.dtos.UserInfoDto;
import com.abhay.AuthService.eventProducer.UserInfoProducer;
import com.abhay.AuthService.model.UserInfo;
import com.abhay.AuthService.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.UUID;

@Component
//@AllArgsConstructor
@Data
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final UserInfoProducer userInfoProducer;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        UserInfo userInfo = userRepository.findByUsername(username);
        if (userInfo == null) {
            throw new UsernameNotFoundException("could not found user..!!!");
        }
        return new CustomUserDetails(userInfo);
    }

    public UserInfo checkIfUserAlreadyExists(UserInfoDto userInfoDto) {
        return userRepository.findByUsername(userInfoDto.getUsername());
    }

    public void signupUser(UserInfoDto dto) throws Exception {

//        if (!Boolean.parseBoolean(ValidationUtils.validatePassword(dto.getPassword()))) {
//            throw new IllegalArgumentException(
//                    "Password must be at least 8 chars, include uppercase, lowercase, number and special character."
//            );
//        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Already Exists");
        }

        UserInfo user = new UserInfo();
        String userId = UUID.randomUUID().toString();

        user.setUserId(userId);
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setUsername(dto.getUsername());
        user.setRoles(new HashSet<>());
        userRepository.save(user);
        dto.setUserId(userId);
        userInfoProducer.sendEventToKafka(dto);

    }

}
