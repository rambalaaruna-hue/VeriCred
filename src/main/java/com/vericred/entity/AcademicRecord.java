package com.vericred.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "academic_records",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"student_id", "academic_year", "semester"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class AcademicRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "academic_year", nullable = false)
    private String academicYear;

    @Column(nullable = false)
    private Integer semester;

    private Double totalMarks;

    private Double maximumMarks;

    private Double sgpa;

    private LocalDateTime createdAt;

    @OneToMany(
            mappedBy = "academicRecord",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<SubjectMark> subjectMarks = new ArrayList<>();

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
