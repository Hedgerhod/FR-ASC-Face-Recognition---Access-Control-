package com.fracs.user_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.fpt.model.entities.User;
import vn.edu.fpt.model.entities.VerificationToken;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface IVerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);

    Optional<VerificationToken> findByUser(User user);

    @Transactional
    void deleteByExpiryDateBefore(Instant date);
}
