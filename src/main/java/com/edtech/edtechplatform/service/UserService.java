package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.SignupRequestDto;
import com.edtech.edtechplatform.entities.Profile;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // Create User during initial sign-up request
    public User createUser(SignupRequestDto signupRequestDto, String hashedPassword, boolean approved) {
        Profile profile = new Profile();

        User user = new User();
        user.setFirstName(signupRequestDto.getFirstName());
        user.setLastName(signupRequestDto.getLastName());
        user.setEmail(signupRequestDto.getEmail());
        user.setAdditionalDetails(profile);
        user.setPassword(hashedPassword);
        user.setAccountType(signupRequestDto.getAccountType());
        user.setApproved(approved);
        user.setImage("");

        return userRepository.save(user);
    }
}