package com.vericred.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subject_marks")
@Getter
@Setter
@NoArgsConstructor
public class SubjectMark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_record_id", nullable = false)
    private AcademicRecord academicRecord;

    @Column(nullable = false)
    private String subjectCode;

    @Column(nullable = false)
    private String subjectName;

    private Double credits;

    @Column(nullable = false)
    private Double marksObtained;

    @Column(nullable = false)
    private Double maximumMarks;

    private String grade;

    private String result;
}
