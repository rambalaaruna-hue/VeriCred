package com.vericred.entity;

import com.vericred.enums.HRStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "hr_companies")
@Getter
@Setter
@NoArgsConstructor
public class HRCompany {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false, unique = true)
    private String companyEmail;

    private String website;

    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HRStatus status = HRStatus.PENDING_APPROVAL;

    @Column(nullable = false, updatable = false)
    private LocalDateTime registeredAt;

    @PrePersist
    protected void onCreate() {
        registeredAt = LocalDateTime.now();
    }
}
