package com.edtech.edtechplatform.dtos;

import com.edtech.edtechplatform.entities.User;
import lombok.Data;

@Data
@lombok.EqualsAndHashCode(callSuper = true)
public class LoginResponseDto extends ApiResponseDto {
    private String token;
    private User user;

    public LoginResponseDto(boolean success, String token, User user, String message) {
        super(success, message);
        this.token = token;
        this.user = user;
    }
}
