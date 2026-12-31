
package com.docexp.Document_exp_project;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendExpiryAlert(
            String recipient,
            String documentName,
            String expiryMessage) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipient);
        message.setSubject("Document Expiry Alert: " + documentName);

        message.setText(
                "Hello,\n\n"
                + "This is an automatic document expiry reminder.\n\n"
                + "Document: " + documentName + "\n"
                + "Status: " + expiryMessage + "\n\n"
                + "Please review your document and take any necessary action.\n\n"
                + "Document Expiry Management System"
        );

        mailSender.send(message);
    }
}
