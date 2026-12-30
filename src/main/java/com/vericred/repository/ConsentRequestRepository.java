package com.vericred.repository;

import com.vericred.entity.ConsentRequest;
import com.vericred.enums.ConsentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsentRequestRepository
        extends JpaRepository<ConsentRequest, Long> {

    List<ConsentRequest> findByStudentId(Long studentId);

    List<ConsentRequest> findByHrCompanyId(Long hrCompanyId);

    List<ConsentRequest> findByStatus(ConsentStatus status);

    List<ConsentRequest> findByStudentIdAndStatus(
            Long studentId, ConsentStatus status);

    boolean existsByStudentIdAndHrCompanyIdAndCertificateIdAndStatus(
            Long studentId,
            Long hrCompanyId,
            Long certificateId,
            ConsentStatus status
    );

    Optional<ConsentRequest>
    findFirstByStudentIdAndHrCompanyIdAndCertificateIdAndStatusOrderByApprovedAtDesc(
            Long studentId,
            Long hrCompanyId,
            Long certificateId,
            ConsentStatus status
    );
}