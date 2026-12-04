package com.springspree.backend.entity;

import jakarta.persistence.*;
import jakarta.persistence.Lob;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "roll_number", unique = true, nullable = false)
    private String rollNumber;
    @Column(name = "photo", columnDefinition = "LONGBLOB")
    private byte[] photo;

    public Student() {
    }

    public Student(String name, String email, String rollNumber) {
        this.name = name;
        this.email = email;
        this.rollNumber = rollNumber;
    }

    public Student(String name, String email, String rollNumber, byte[] photo) {
        this.name = name;
        this.email = email;
        this.rollNumber = rollNumber;
        this.photo = photo;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public byte[] getPhoto() {
        return photo;
    }

    public void setPhoto(byte[] photo) {
        this.photo = photo;
    }
}
