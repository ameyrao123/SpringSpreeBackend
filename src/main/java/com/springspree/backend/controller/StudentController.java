
package com.springspree.backend.controller;

import com.springspree.backend.dto.RegistrationResponse;
import com.springspree.backend.dto.StudentResponse;
import com.springspree.backend.entity.Student;
import com.springspree.backend.service.StudentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import com.springspree.backend.service.IdAccessService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import java.io.IOException;
import org.springframework.web.bind.annotation.CrossOrigin;


@CrossOrigin(origins = "http://localhost:5500")
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    private final IdAccessService idAccessService;

    public StudentController(StudentService studentService,
                             IdAccessService idAccessService) {
        this.studentService = studentService;
        this.idAccessService = idAccessService;
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RegistrationResponse registerStudent(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String rollNumber,
            @RequestPart(value = "photo", required = false) MultipartFile photo
    ) throws IOException {

        Student student = new Student(
                name,
                email,
                rollNumber,
                photo != null ? photo.getBytes() : null
        );

        return studentService.registerStudent(student);
    }


    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getStudentPhoto(
            @PathVariable Long id,
            @RequestHeader(value = "X-ID-Token", required = false) String token) {

        // Check whether OTP verification granted access
        if (!idAccessService.isValidToken(token, id)) {
            return ResponseEntity.status(403).build();
        }

        Student student = studentService.getStudentById(id);

        if (student.getPhoto() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_JPEG_VALUE)
                .body(student.getPhoto());
    }


    @GetMapping("/verify")
    public ResponseEntity<StudentResponse> verifyStudent(
            @RequestParam String email,
            @RequestParam String rollNumber) {

        StudentResponse student = studentService.verifyStudent(email, rollNumber);

        return ResponseEntity.ok(student);
    }
}
