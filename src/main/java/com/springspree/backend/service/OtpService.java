
package com.springspree.backend.service;

import com.springspree.backend.entity.OtpVerification;
import com.springspree.backend.repository.OtpVerificationRepository;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class OtpService {

    private final OtpVerificationRepository otpRepository;
    private final JavaMailSender mailSender;

    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpVerificationRepository otpRepository,
                      JavaMailSender mailSender) {
        this.otpRepository = otpRepository;
        this.mailSender = mailSender;
    }

    // Generate and send a new OTP
    public void sendOtp(String email) {

        otpRepository.deleteByEmail(email);

        String otp = String.format("%06d", random.nextInt(1000000));

        OtpVerification verification = new OtpVerification(
                email,
                otp,
                LocalDateTime.now().plusMinutes(5),
                0
        );

        otpRepository.save(verification);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Spring Spree 2027 - Your OTP");
            message.setText(
                    "Your Spring Spree Digital ID verification OTP is: "
                            + otp
                            + "\n\nThis OTP is valid for 5 minutes."
                            + "\nDo not share this OTP with anyone."
            );

            mailSender.send(message);

        } catch (RuntimeException e) {
            otpRepository.deleteByEmail(email);
            throw e;
        }
    }

    // Verify the OTP entered by the student
    public String verifyOtp(String email, String enteredOtp) {

        OtpVerification verification = otpRepository.findByEmail(email)
                .orElse(null);

        if (verification == null) {
            return "OTP_NOT_FOUND";
        }

        if (LocalDateTime.now().isAfter(verification.getExpiryTime())) {
            otpRepository.deleteByEmail(email);
            return "OTP_EXPIRED";
        }

        if (!verification.getOtp().equals(enteredOtp)) {

            verification.setAttempts(verification.getAttempts() + 1);

            if (verification.getAttempts() >= 3) {
                otpRepository.deleteByEmail(email);
                return "MAX_ATTEMPTS";
            }

            otpRepository.save(verification);
            return "INVALID_OTP";
        }

        // Delete OTP after successful verification
        otpRepository.deleteByEmail(email);

        return "VERIFIED";
    }
}
