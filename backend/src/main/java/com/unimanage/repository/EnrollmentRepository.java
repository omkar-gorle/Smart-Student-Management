package com.unimanage.repository;
import com.unimanage.entity.Enrollment;
import com.unimanage.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudentId(Long studentId);
    List<Enrollment> findByCourseIdAndStatus(Long courseId, Status status);
    boolean existsByStudentIdAndCourseIdAndAcademicYearAndSemesterAndStatus(Long studentId, Long courseId, String year, Integer semester, Status status);
}
