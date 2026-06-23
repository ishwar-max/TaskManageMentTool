package com.TaskManageMentTool_DB.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.TaskManageMentTool_DB.Entity.EmailLog;
import com.TaskManageMentTool_DB.Repository.EmailAuthRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private EmailAuthRepository emailLogRepo;

    public void sendResetPasswordEmail(String to, String token) {
        String resetLink = "http://localhost:7676/auth/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Reset Your Password");
        message.setText("Click the link to reset your password:\n" + resetLink);

        mailSender.send(message);
    }

    public String sendEmail(EmailLog emailLog) {
        boolean sentStatus = false;
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(emailLog.getRecepientEmail());
            helper.setSubject(emailLog.getSubject());
            helper.setText(emailLog.getBody(), true);
            mailSender.send(message);
            sentStatus = true;
        } catch (MessagingException e) {
            sentStatus = false;
        }

        EmailLog email = new EmailLog(emailLog.getRecepientEmail(),
                emailLog.getSubject(), emailLog.getBody(), sentStatus);
        emailLogRepo.save(email);

        return sentStatus ? "Email sent successfully" : "Email sending failed";
    }
}