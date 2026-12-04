
package com.springspree.backend.repository;

import com.springspree.backend.entity.IdAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdAccessTokenRepository
        extends JpaRepository<IdAccessToken, Long> {

    Optional<IdAccessToken> findByToken(String token);

    void deleteByStudentId(Long studentId);
}
