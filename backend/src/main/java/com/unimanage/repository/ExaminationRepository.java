package com.unimanage.repository;
import com.unimanage.entity.Examination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ExaminationRepository extends JpaRepository<Examination, Long> { List<Examination> findByCourseId(Long courseId); }
