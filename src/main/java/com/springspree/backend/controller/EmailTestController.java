
package com.springspree.backend.controller;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
public class EmailTestController {

    private final JavaMailSender mailSender;

    public EmailTestController(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @GetMapping("/test")
    public String sendTestEmail(@RequestParam String to) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject("Spring Spree 2027 - Email Test");
        message.setText("Hello! Your Spring Spree email configuration is working successfully.");

        mailSender.send(message);

        return "Test email sent successfully!";
    }
}
