package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.entities.Profile;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for CustomUserDetailsService
 *
 * Tests the Spring Security UserDetailsService implementation
 */
@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedPassword");
        testUser.setAccountType("Student");
        testUser.setActive(true);
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setAdditionalDetails(new Profile());
    }

    @Test
    @DisplayName("Should load user by username (email) successfully")
    void testLoadUserByUsername_Success() {
        // Arrange
        String email = "test@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(email);

        // Assert
        assertNotNull(result);
        assertEquals(email, result.getUsername());
        assertEquals("hashedPassword", result.getPassword());
        assertTrue(result.isEnabled());
        assertTrue(result.isAccountNonExpired());
        assertTrue(result.isAccountNonLocked());
        assertTrue(result.isCredentialsNonExpired());

        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException when user not found")
    void testLoadUserByUsername_UserNotFound() {
        // Arrange
        String email = "nonexistent@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername(email);
        });

        assertEquals("User not found with email: " + email, exception.getMessage());
        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    @DisplayName("Should set correct authorities based on account type - Student")
    void testLoadUserByUsername_StudentAuthorities() {
        // Arrange
        String email = "student@example.com";
        testUser.setAccountType("Student");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(email);

        // Assert
        Collection<? extends GrantedAuthority> authorities = result.getAuthorities();
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_STUDENT")));
    }

    @Test
    @DisplayName("Should set correct authorities based on account type - Instructor")
    void testLoadUserByUsername_InstructorAuthorities() {
        // Arrange
        String email = "instructor@example.com";
        testUser.setEmail(email);
        testUser.setAccountType("Instructor");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(email);

        // Assert
        Collection<? extends GrantedAuthority> authorities = result.getAuthorities();
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_INSTRUCTOR")));
    }

    @Test
    @DisplayName("Should set correct authorities based on account type - Admin")
    void testLoadUserByUsername_AdminAuthorities() {
        // Arrange
        String email = "admin@example.com";
        testUser.setEmail(email);
        testUser.setAccountType("Admin");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(email);

        // Assert
        Collection<? extends GrantedAuthority> authorities = result.getAuthorities();
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("Should default to enabled=true when active is null")
    void testLoadUserByUsername_ActiveNull() {
        // Arrange
        String email = "test@example.com";
        testUser.setActive(null); // Explicitly set to null
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(email);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEnabled()); // Should default to true
    }

    @Test
    @DisplayName("Should set enabled=false when active is false")
    void testLoadUserByUsername_ActiveFalse() {
        // Arrange
        String email = "inactive@example.com";
        testUser.setEmail(email);
        testUser.setActive(false);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(email);

        // Assert
        assertNotNull(result);
        assertFalse(result.isEnabled());
    }

    @Test
    @DisplayName("Should handle lowercase account type correctly")
    void testLoadUserByUsername_LowercaseAccountType() {
        // Arrange
        String email = "test@example.com";
        testUser.setAccountType("student"); // lowercase
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails result = customUserDetailsService.loadUserByUsername(email);

        // Assert
        Collection<? extends GrantedAuthority> authorities = result.getAuthorities();
        assertTrue(authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_STUDENT")));
    }
}

