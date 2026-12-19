package com.unimanage.repository;
import com.unimanage.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
public interface StudentRepository extends JpaRepository<Student, Long> {
    Page<Student> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String first, String last, Pageable pageable);
    Optional<Student> findByUserAccountId(Long id);
    boolean existsByEmail(String email);
    boolean existsByRegistrationNumber(String registrationNumber);
}
