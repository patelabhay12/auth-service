package com.abhay.AuthService.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfoDto {
    private String userId;
    private String username;
    private String firstName;
    private String lastName;
    private Long phoneNumber;
    private String email;
    private String password;
}

