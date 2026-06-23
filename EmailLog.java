package com.TaskManageMentTool_DB.Entity;

import jakarta.mail.internet.InternetAddress;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "email_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String recepientEmail;
    private String subject;
    private String body;
    private boolean sentStatus = false;

    public EmailLog(String recepientEmail, String subject, String body, boolean sentStatus) {
        this.recepientEmail = recepientEmail;
        this.subject = subject;
        this.body = body;
        this.sentStatus = sentStatus;
    }

	public String getRecepientEmail() {
		// TODO Auto-generated method stub
		return null;
	}

	public String getSubject() {
		// TODO Auto-generated method stub
		return null;
	}

	public String getBody() {
		// TODO Auto-generated method stub
		return null;
	}
}