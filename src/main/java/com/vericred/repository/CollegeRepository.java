
package com.vericred.repository;

import com.vericred.entity.College;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CollegeRepository extends JpaRepository<College, Long> {

    Optional<College> findByCollegeCode(String collegeCode);

    Optional<College> findByAdmin_Email(String email);

    boolean existsByCollegeCode(String collegeCode);
}
