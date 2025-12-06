package com.edtech.edtechplatform.controllers;

import com.edtech.edtechplatform.dtos.*;
import com.edtech.edtechplatform.entities.OTP;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.OTPRepository;
import com.edtech.edtechplatform.repository.UserRepository;
import com.edtech.edtechplatform.service.MailService;
import com.edtech.edtechplatform.service.UserService;
import com.edtech.edtechplatform.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final OTPRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final MailService mailService;
    private final UserService userService;

    // Signup
    @PostMapping("/signup")
    public ResponseEntity<SignUpResponseDto> signup(@Valid @RequestBody SignupRequestDto signupRequestDto) {

        if (!signupRequestDto.getPassword().equals(signupRequestDto.getConfirmPassword())) {
            return ResponseEntity.badRequest()
                    .body(new SignUpResponseDto(false,null, "Password and Confirm Password do not match. Please try again."));
        }
        if (userRepository.findByEmail(signupRequestDto.getEmail()).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(new SignUpResponseDto(false,null, "User already exists. Please sign in to continue."));
        }
        // Validate OTP
        Optional<OTP> otpRecord = otpRepository.findTopByEmailOrderByCreatedAtDesc(signupRequestDto.getEmail());
        if (otpRecord.isEmpty() || !otpRecord.get().getOtp().equals(signupRequestDto.getOtp())) {
            return ResponseEntity.badRequest().body(new SignUpResponseDto(false,null, "The OTP is not valid"));
        }
        // Hash password
        String hashedPassword = passwordEncoder.encode(signupRequestDto.getPassword());
        // Set approved based on accountType
        boolean approved = !"Instructor".equals(signupRequestDto.getAccountType());
        User user = userService.createUser(signupRequestDto, hashedPassword, approved);
        return ResponseEntity.ok(new SignUpResponseDto(true, user, "User registered successfully"));
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        Optional<User> userOpt = userRepository.findByEmail(loginRequestDto.getEmail());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401)
                    .body(new LoginResponseDto(false,null,null, "User is not Registered with Us Please SignUp to Continue"));
        }
        User user = userOpt.get();
        if (passwordEncoder.matches(loginRequestDto.getPassword(), user.getPassword())) {
            String token = jwtUtil.generateToken(user);
            user.setToken(token);
            user.setPassword(null); // Hide password
            LoginResponseDto loginResponseDto = new LoginResponseDto(true, token, user, "User Login Success");
            return ResponseEntity.ok(loginResponseDto);
        } else {
            return ResponseEntity.status(401).body(new LoginResponseDto(false,null,null, "Password is incorrect"));
        }
    }

    // Send OTP
    @PostMapping("/send-otp")
    public ResponseEntity<OtpResponseDto> sendOtp(@Valid @RequestBody SendOtpRequestDto sendOtpRequestDto) {
        // Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        // Ensure OTP is unique
        while (otpRepository.findByOtp(otp).isPresent()) {
            otp = String.format("%06d", new Random().nextInt(999999));
        }
        OTP otpEntity = new OTP();
        otpEntity.setEmail(sendOtpRequestDto.getEmail());
        otpEntity.setOtp(otp);
        otpEntity.setCreatedAt(LocalDateTime.now());
        otpRepository.save(otpEntity);
        // Optionally, send OTP via email
        mailService.sendOtp(sendOtpRequestDto.getEmail(), otp);
        return ResponseEntity.ok(new OtpResponseDto(true, "OTP Sent Successfully, Please check your mail!"));
    }

    // Change Password
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponseDto> changePassword(@RequestBody ChangePasswordRequestDto changePasswordRequestDto,
            @RequestHeader("userId") String userId) {
        Optional<User> userOpt = userRepository.findById(new ObjectId(userId));
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(new ApiResponseDto(false, "User not found"));
        }
        User user = userOpt.get();
        if (!passwordEncoder.matches(changePasswordRequestDto.getOldPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body(new ApiResponseDto(false, "The password is incorrect"));
        }
        user.setPassword(passwordEncoder.encode(changePasswordRequestDto.getNewPassword()));
        userRepository.save(user);
        // Future Add on: Send user an notification email that password is changed
        return ResponseEntity.ok(new ApiResponseDto(true, "Password updated successfully"));
    }

}
