package com.unimanage.repository;
import com.unimanage.entity.CourseAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface CourseAssignmentRepository extends JpaRepository<CourseAssignment, Long> {
    List<CourseAssignment> findByTeacherId(Long teacherId);
    Optional<CourseAssignment> findByCourseIdAndTeacherId(Long courseId, Long teacherId);
    List<CourseAssignment> findByCourseId(Long courseId);
}
