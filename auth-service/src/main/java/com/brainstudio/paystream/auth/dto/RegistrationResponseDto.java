package com.brainstudio.paystream.auth.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationResponseDto {

    private Long userId;
    private String username;

}
