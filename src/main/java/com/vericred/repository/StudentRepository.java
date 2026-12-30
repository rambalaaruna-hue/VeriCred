
package com.vericred.repository;

import com.vericred.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByRollNumber(String rollNumber);

    Optional<Student> findByApaarId(String apaarId);

    Optional<Student> findByUserEmail(String email);

    List<Student> findByCollege_Admin_Email(String email);

    boolean existsByRollNumber(String rollNumber);

    boolean existsByApaarId(String apaarId);
}
