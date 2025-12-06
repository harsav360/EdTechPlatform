package com.edtech.edtechplatform.dtos;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class LoginRequestDto {
    @NotBlank(message = "Email is require")
    private String email;

    @NotBlank(message = "Password is require")
    private String password;
}
