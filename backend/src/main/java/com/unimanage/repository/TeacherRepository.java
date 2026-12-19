package com.unimanage.repository;
import com.unimanage.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Page<Teacher> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String first, String last, Pageable pageable);
    Optional<Teacher> findByUserAccountId(Long id);
    boolean existsByEmail(String email);
}
