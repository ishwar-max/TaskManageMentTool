package com.TaskManageMentTool_DB.Service;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.TaskManageMentTool_DB.Entity.UserAuth;
import com.TaskManageMentTool_DB.Repository.UserAuthRepository;
import com.TaskManageMentTool_DB.Security.EmailService;
import com.TaskManageMentTool_DB.Security.JWTUtil;
import com.TaskManageMentTool_DB.Security.TokenKillingService;

import TaskManageMentTool_DB.DTO.AuthResponseDTO;
import TaskManageMentTool_DB.DTO.LoginRequestDTO;
import TaskManageMentTool_DB.DTO.RegisterRequestDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserAuthService {

    @Autowired private UserAuthRepository userRepo;
    @Autowired private JWTUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private EmailService emailService;
    @Autowired private TokenKillingService tokenKilling;

    public AuthResponseDTO register(RegisterRequestDTO register) {
        Optional<UserAuth> existUser = userRepo.findByUserOfficialEmail(register.userOfficialEmail);
        if (existUser.isPresent()) {
            throw new RuntimeException("User Already exists");
        }

        UserAuth user = new UserAuth();
        user.setUserFullName(register.userName);
        user.setUserOfficialEmail(register.userOfficialEmail);
        user.setPassword(passwordEncoder.encode(register.password));
        user.setRole(register.role);
        userRepo.save(user);

        String token = jwtUtil.generateToken(user);
        return new AuthResponseDTO(token, "User Registered Successfully");
    }

    public String login(LoginRequestDTO login) {

        UserAuth user = userRepo.findByUserOfficialEmail(login.userOfficialEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(login.password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        return jwtUtil.generateToken(user);
    }
    public void forgotPassword(String email) {
        UserAuth user = userRepo.findByUserOfficialEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(new Date(System.currentTimeMillis() + 15 * 60 * 1000)); // Correct setter
        userRepo.save(user);

        emailService.sendResetPasswordEmail(email, token);
    }

    public void resetPassword(String token, String newPassword) {
        UserAuth user = userRepo.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (user.getResetTokenExpiry().before(new Date())) {
            throw new RuntimeException("Token expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetToken(null);
        userRepo.save(user);
    }

    public String loogedOut(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        String token = jwtUtil.extractToken(header);
        if (token != null) {
            tokenKilling.blockToken(token);
        }
        return "Logged out successfully";
    }
}