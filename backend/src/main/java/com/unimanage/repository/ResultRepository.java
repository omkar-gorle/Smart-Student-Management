package com.unimanage.repository;
import com.unimanage.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByStudentId(Long studentId);
    List<Result> findByExaminationId(Long examinationId);
    Optional<Result> findByStudentIdAndExaminationId(Long studentId, Long examinationId);
}
