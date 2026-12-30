package com.vericred.service;

import com.vericred.entity.ConsentRequest;
import com.vericred.enums.ConsentStatus;
import com.vericred.repository.ConsentRequestRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class ConsentExpiryScheduler {

    private final ConsentRequestRepository consentRequestRepository;

    public ConsentExpiryScheduler(ConsentRequestRepository consentRequestRepository) {
        this.consentRequestRepository = consentRequestRepository;
    }

    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void expireApprovedRequests() {

        LocalDateTime now = LocalDateTime.now();

        for (ConsentRequest request :
                consentRequestRepository.findByStatus(ConsentStatus.APPROVED)) {

            if (request.getExpiresAt() != null &&
                    !request.getExpiresAt().isAfter(now)) {

                request.setStatus(ConsentStatus.EXPIRED);
            }
        }
    }
}
