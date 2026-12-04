
package com.springspree.backend.controller;

import com.springspree.backend.dto.StudentResponse;
import com.springspree.backend.service.OtpService;
import com.springspree.backend.service.StudentService;

import com.springspree.backend.service.IdAccessService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/otp")
@CrossOrigin(origins = "http://localhost:5500")
public class OtpController {

    private final OtpService otpService;
    private final StudentService studentService;

    private final IdAccessService idAccessService;

    public OtpController(OtpService otpService,
                         StudentService studentService,
                         IdAccessService idAccessService) {

        this.otpService = otpService;
        this.studentService = studentService;
        this.idAccessService = idAccessService;
    }

    // Send OTP to a registered student's email
    @PostMapping("/send")
    public ResponseEntity<String> sendOtp(
            @RequestParam String email,
            @RequestParam String rollNumber) {

        // First check whether the student is registered
        StudentResponse student =
                studentService.verifyStudent(email, rollNumber);

        // Send OTP only after successful identity check
        otpService.sendOtp(student.getEmail());

        return ResponseEntity.ok("OTP_SENT");
    }

    // Verify the OTP entered by the student

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(
            @RequestParam String email,
            @RequestParam String otp) {

        String result = otpService.verifyOtp(email, otp);

        if (!result.equals("VERIFIED")) {
            return ResponseEntity.badRequest().body(result);
        }

        // Find the registered student
        StudentResponse student = studentService.getStudentResponseByEmail(email);

        // Generate access token
        String token = idAccessService.createToken(student.getId());

        return ResponseEntity.ok(
                java.util.Map.of(
                        "status", "VERIFIED",
                        "studentId", student.getId(),
                        "accessToken", token
                )
        );
    }

}
