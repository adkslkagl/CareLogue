package com.example.CareLogue.domain.email.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class EmailCheckDto {
    private String email;
    private String code;
}