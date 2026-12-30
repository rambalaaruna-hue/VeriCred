package com.vericred.repository;

import com.vericred.entity.EmailOtp;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {

    Optional<EmailOtp> findTopByEmailAndUsedFalseOrderByCreatedAtDesc(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM EmailOtp e WHERE e.email = :email ORDER BY e.createdAt DESC")
    Optional<EmailOtp> findLatestOtpForRegistration(@Param("email") String email);

    Optional<EmailOtp> findTopByEmailOrderByCreatedAtDesc(String email);

    void deleteByEmail(String email);
}