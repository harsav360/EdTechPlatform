package com.edtech.edtechplatform.controllers;

import com.edtech.edtechplatform.dtos.ResetPasswordRequestDto;
import com.edtech.edtechplatform.dtos.ResetPasswordTokenRequestDto;
import com.edtech.edtechplatform.dtos.UserDto;
import com.edtech.edtechplatform.service.AuthService;
import com.edtech.edtechplatform.service.ProfileServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileServiceImpl profileService;
    private final AuthService authService;

    @PutMapping("/update")
    public ResponseEntity<?> updateProfile(@RequestBody UserDto dto, HttpServletRequest request) {
        return profileService.updateProfile(dto, request);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteAccount(HttpServletRequest request) {
        return profileService.deleteAccount(request);
    }

    @GetMapping("/details")
    public ResponseEntity<?> getAllUserDetails(HttpServletRequest request) {
        return profileService.getAllUserDetails(request);
    }

    @PostMapping("/update-display-picture")
    public ResponseEntity<?> updateDisplayPicture(@RequestParam MultipartFile displayPicture,
            HttpServletRequest request) {
        return profileService.updateDisplayPicture(displayPicture, request);
    }

    @GetMapping("/enrolled-courses")
    public ResponseEntity<?> getEnrolledCourses(HttpServletRequest request) {
        return profileService.getEnrolledCourses(request);
    }

    @GetMapping("/instructor-dashboard")
    public ResponseEntity<?> instructorDashboard(HttpServletRequest request) {
        return profileService.instructorDashboard(request);
    }

    @PostMapping("/reset-password-token")
    public ResponseEntity<?> sendResetPasswordToken(@RequestBody ResetPasswordTokenRequestDto request) {
        return authService.sendResetPasswordToken(request);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequestDto request) {
        return authService.resetPassword(request);
    }
}
