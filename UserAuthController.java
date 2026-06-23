package com.TaskmanageMent_DB.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import TaskManageMentTool_DB.DTO.*;
import TaskManageMentTool_DB.DTO.AuthResponseDTO;
import TaskManageMentTool_DB.DTO.LoginRequestDTO;
import TaskManageMentTool_DB.DTO.RegisterRequestDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserAuthController {

    @Autowired
    private com.TaskManageMentTool_DB.Service.UserAuthService userAuthService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@RequestBody RegisterRequestDTO register) {
        return ResponseEntity.ok(userAuthService.register(register));
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequestDTO login) {
        String token = userAuthService.login(login);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/forgot_password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
        userAuthService.forgotPassword(email);
        return ResponseEntity.ok("Reset email sent to your email");
    }

    @PostMapping("/reset_password")
    public ResponseEntity<String> resetPassword(@RequestParam String token,
                                                 @RequestParam String newPassword) {
        userAuthService.resetPassword(token, newPassword);
        return ResponseEntity.ok("Password reset successful");
    }

    @PostMapping("/loggedOut")
    public ResponseEntity<String> loggedOut(HttpServletRequest request) {
        return ResponseEntity.ok(userAuthService.loogedOut(request));
    }
}