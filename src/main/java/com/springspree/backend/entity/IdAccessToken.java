
package com.springspree.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "id_access_tokens")
public class IdAccessToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private LocalDateTime expiryTime;

    public IdAccessToken() {
    }

    public IdAccessToken(String token, Long studentId,
                         LocalDateTime expiryTime) {
        this.token = token;
        this.studentId = studentId;
        this.expiryTime = expiryTime;
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public Long getStudentId() {
        return studentId;
    }

    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }
}
