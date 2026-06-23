package com.TaskmanageMent_DB.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.TaskManageMentTool_DB.Security.EmailService;
import com.TaskManageMentTool_DB.Entity.EmailLog;

@RestController
public class EmailLogController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/emailsend")
    public ResponseEntity<String> sendEmail(@RequestBody EmailLog emailLog) {
        String result = emailService.sendEmail(emailLog);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/resetPasswordLink")
    public ResponseEntity<String> sendResetPasswordEmail(@RequestParam String to,
                                                          @RequestParam String token) {
        emailService.sendResetPasswordEmail(to, token);
        return ResponseEntity.ok("Reset link sent to your email");
    }
}