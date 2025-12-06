package com.edtech.edtechplatform.dtos;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class SendOtpRequestDto {

    @NotBlank(message = "Email is require")
    private String email;
}
