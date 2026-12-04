
package com.springspree.backend.service;

import com.springspree.backend.dto.RegistrationResponse;
import com.springspree.backend.entity.Student;
import com.springspree.backend.repository.StudentRepository;
import org.springframework.stereotype.Service;
import com.springspree.backend.dto.StudentResponse;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found with ID: " + id)
                );
    }


    public StudentResponse getStudentResponseByEmail(String email) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found.")
                );

        return convertToResponse(student);
    }

    public StudentResponse verifyStudent(String email, String rollNumber) {

        Student student = studentRepository
                .findByEmailAndRollNumber(email, rollNumber)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No student found with the given email and roll number."
                        )
                );

        return convertToResponse(student);
    }

    private StudentResponse convertToResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getRollNumber()
        );
    }

    public RegistrationResponse registerStudent(Student student) {

        var existingStudent = studentRepository
                .findByEmailAndRollNumber(
                        student.getEmail(),
                        student.getRollNumber()
                );

        if (existingStudent.isPresent()) {
            return new RegistrationResponse(
                    "ALREADY_REGISTERED",
                    "You have already registered!",
                    convertToResponse(existingStudent.get())
            );
        }

        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            throw new RuntimeException(
                    "This email is already registered with another roll number."
            );
        }

        if (studentRepository.findByRollNumber(student.getRollNumber()).isPresent()) {
            throw new RuntimeException(
                    "This roll number is already registered with another email."
            );
        }

        Student savedStudent = studentRepository.save(student);

        return new RegistrationResponse(
                "REGISTERED",
                "Registration successful!",
                convertToResponse(savedStudent)
        );
    }
}
