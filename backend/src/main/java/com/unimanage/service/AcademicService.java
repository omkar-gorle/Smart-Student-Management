package com.unimanage.service;

import com.unimanage.dto.CommonDtos.*;
import com.unimanage.entity.*;
import com.unimanage.exception.ApiException;
import com.unimanage.repository.*;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class AcademicService {
    private final DepartmentRepository departments; private final StudentRepository students;
    private final TeacherRepository teachers; private final CourseRepository courses;
    private final CourseAssignmentRepository assignments; private final EnrollmentRepository enrollments;
    private final AttendanceRepository attendance; private final ExaminationRepository examinations;
    private final ResultRepository results; private final AnnouncementRepository announcements;
    private final NotificationRepository notifications; private final UserAccountRepository users;
    private final PasswordEncoder passwords;

    public AcademicService(DepartmentRepository departments,StudentRepository students,TeacherRepository teachers,
        CourseRepository courses,CourseAssignmentRepository assignments,EnrollmentRepository enrollments,
        AttendanceRepository attendance,ExaminationRepository examinations,ResultRepository results,
        AnnouncementRepository announcements,NotificationRepository notifications,UserAccountRepository users,PasswordEncoder passwords){
        this.departments=departments;this.students=students;this.teachers=teachers;this.courses=courses;
        this.assignments=assignments;this.enrollments=enrollments;this.attendance=attendance;
        this.examinations=examinations;this.results=results;this.announcements=announcements;
        this.notifications=notifications;this.users=users;this.passwords=passwords;
    }

    public List<DepartmentResponse> departments(){return departments.findAll().stream().map(d->new DepartmentResponse(d.getId(),d.getCode(),d.getName(),d.getDescription(),d.getStatus().name())).toList();}
    public DepartmentResponse department(Long id){var d=departments.findById(id).orElseThrow(()->new ApiException(404,"Department not found"));return new DepartmentResponse(d.getId(),d.getCode(),d.getName(),d.getDescription(),d.getStatus().name());}
    @Transactional public DepartmentResponse createDepartment(DepartmentRequest r){
        var d=new Department();d.setCode(r.code());d.setName(r.name());d.setDescription(r.description());departments.save(d);
        return department(d.getId());
    }

    public Page<StudentResponse> studentPage(int page,int size,String search){
        var p=search==null||search.isBlank()?students.findAll(PageRequest.of(page,size)):students.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(search,search,PageRequest.of(page,size));
        return p.map(this::student);
    }
    private StudentResponse student(Student s){
        return new StudentResponse(s.getId(),s.getRegistrationNumber(),s.getFirstName(),s.getLastName(),s.getEmail(),s.getPhone(),
            s.getDateOfBirth(),s.getDepartment().getId(),s.getDepartment().getName(),s.getCurrentSemester(),s.getStatus().name(),
            s.getUserAccount()==null?null:s.getUserAccount().getId());
    }
    public StudentResponse student(Long id){return student(students.findById(id).orElseThrow(()->new ApiException(404,"Student not found"))); }
    @Transactional public StudentResponse createStudent(StudentRequest r){
        if(students.existsByEmail(r.email())||students.existsByRegistrationNumber(r.registrationNumber())) throw new ApiException(409,"Duplicate student");
        var d=departments.findById(r.departmentId()).orElseThrow(()->new ApiException(404,"Department not found"));
        var u=new UserAccount();u.setUsername(r.registrationNumber().toLowerCase());u.setEmail(r.email());
        u.setPasswordHash(passwords.encode(r.password()));u.setRole(Role.STUDENT);users.save(u);
        var s=new Student();s.setRegistrationNumber(r.registrationNumber());s.setFirstName(r.firstName());s.setLastName(r.lastName());s.setEmail(r.email());s.setPhone(r.phone());
        s.setDateOfBirth(r.dateOfBirth());s.setDepartment(d);s.setCurrentSemester(r.currentSemester()==null?1:r.currentSemester());s.setUserAccount(u);students.save(s);
        return student(s);
    }
    @Transactional public void deactivateStudent(Long id){var s=students.findById(id).orElseThrow();s.setStatus(Status.INACTIVE);if(s.getUserAccount()!=null)s.getUserAccount().setEnabled(false);students.save(s);}

    public Page<TeacherResponse> teacherPage(int page,int size,String search){
        var p=search==null||search.isBlank()?teachers.findAll(PageRequest.of(page,size)):teachers.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(search,search,PageRequest.of(page,size));
        return p.map(this::teacher);
    }
    private TeacherResponse teacher(Teacher t){return new TeacherResponse(t.getId(),t.getEmployeeId(),t.getFirstName(),t.getLastName(),t.getEmail(),t.getPhone(),
        t.getDepartment().getId(),t.getDepartment().getName(),t.getDesignation(),t.getStatus().name(),t.getUserAccount()==null?null:t.getUserAccount().getId());}
    public TeacherResponse teacher(Long id){return teacher(teachers.findById(id).orElseThrow(()->new ApiException(404,"Teacher not found"))); }
    @Transactional public TeacherResponse createTeacher(TeacherRequest r){
        if(teachers.existsByEmail(r.email())) throw new ApiException(409,"Duplicate teacher");
        var d=departments.findById(r.departmentId()).orElseThrow(()->new ApiException(404,"Department not found"));
        var u=new UserAccount();u.setUsername(r.employeeId().toLowerCase());u.setEmail(r.email());u.setPasswordHash(passwords.encode(r.password()));u.setRole(Role.TEACHER);users.save(u);
        var t=new Teacher();t.setEmployeeId(r.employeeId());t.setFirstName(r.firstName());t.setLastName(r.lastName());t.setEmail(r.email());t.setPhone(r.phone());t.setDepartment(d);t.setDesignation(r.designation());t.setUserAccount(u);teachers.save(t);
        return teacher(t);
    }
    @Transactional public void deactivateTeacher(Long id){var t=teachers.findById(id).orElseThrow();t.setStatus(Status.INACTIVE);if(t.getUserAccount()!=null)t.getUserAccount().setEnabled(false);teachers.save(t);}

    public List<CourseResponse> courseList(){return courses.findAll().stream().map(this::course).toList();}
    private CourseResponse course(Course c){return new CourseResponse(c.getId(),c.getCode(),c.getName(),c.getDescription(),c.getCredits(),c.getDepartment().getId(),c.getDepartment().getName(),c.getSemester(),c.getAcademicYear(),c.getStatus().name());}
    public CourseResponse course(Long id){return course(courses.findById(id).orElseThrow(()->new ApiException(404,"Course not found"))); }
    @Transactional public CourseResponse createCourse(CourseRequest r){var d=departments.findById(r.departmentId()).orElseThrow();var c=new Course();c.setCode(r.code());c.setName(r.name());c.setDescription(r.description());c.setCredits(r.credits());c.setDepartment(d);c.setSemester(r.semester());c.setAcademicYear(r.academicYear());courses.save(c);return course(c);}
    @Transactional public void assignTeacher(Long courseId,Long teacherId){var c=courses.findById(courseId).orElseThrow();var t=teachers.findById(teacherId).orElseThrow();if(assignments.findByCourseIdAndTeacherId(courseId,teacherId).isPresent())return;var a=new CourseAssignment();a.setCourse(c);a.setTeacher(t);assignments.save(a);}

    @Transactional public Long enroll(EnrollmentRequest r){
        var s=students.findById(r.studentId()).orElseThrow();var c=courses.findById(r.courseId()).orElseThrow();
        if(c.getStatus()!=Status.ACTIVE)throw new ApiException(422,"Course is inactive");
        if(enrollments.existsByStudentIdAndCourseIdAndAcademicYearAndSemesterAndStatus(r.studentId(),r.courseId(),r.academicYear(),r.semester(),Status.ACTIVE))throw new ApiException(409,"Already enrolled");
        var e=new Enrollment();e.setStudent(s);e.setCourse(c);e.setAcademicYear(r.academicYear());e.setSemester(r.semester());enrollments.save(e);return e.getId();
    }
    public List<Map<String,Object>> enrollments(){return enrollments.findAll().stream().<Map<String,Object>>map(e->Map.of("id",e.getId(),"studentId",e.getStudent().getId(),"courseId",e.getCourse().getId(),"status",e.getStatus().name())).toList();}

    @Transactional public Long attendance(AttendanceRequest r,String teacherUsername){
        var t=teachers.findByUserAccountId(users.findByUsername(teacherUsername).orElseThrow().getId()).orElseThrow();
        if(assignments.findByCourseIdAndTeacherId(r.courseId(),t.getId()).isEmpty())throw new ApiException(403,"Course is not assigned");
        var s=students.findById(r.studentId()).orElseThrow();var c=courses.findById(r.courseId()).orElseThrow();
        if(enrollments.findByCourseIdAndStatus(r.courseId(),Status.ACTIVE).stream().noneMatch(e->e.getStudent().getId().equals(r.studentId())))throw new ApiException(422,"Student is not enrolled");
        if(attendance.findByStudentIdAndCourseIdAndAttendanceDate(r.studentId(),r.courseId(),r.attendanceDate()).isPresent())throw new ApiException(409,"Attendance already marked");
        var a=new Attendance();a.setStudent(s);a.setCourse(c);a.setMarkedBy(t);a.setAttendanceDate(r.attendanceDate());try{a.setStatus(Attendance.AttendanceStatus.valueOf(r.status().toUpperCase()));}catch(Exception ex){throw new ApiException(400,"Invalid attendance status");}a.setRemarks(r.remarks());attendance.save(a);return a.getId();
    }
    @Transactional public void updateAttendance(Long id, AttendanceRequest r, String teacherUsername){
        var a=attendance.findById(id).orElseThrow(()->new ApiException(404,"Attendance not found"));
        if(teacherUsername != null){
            var u=users.findByUsername(teacherUsername).orElseThrow();
            var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
            if(!a.getMarkedBy().getId().equals(t.getId()) ||
               assignments.findByCourseIdAndTeacherId(a.getCourse().getId(),t.getId()).isEmpty()){
                throw new ApiException(403,"Attendance cannot be modified");
            }
        }
        try{a.setStatus(Attendance.AttendanceStatus.valueOf(r.status().toUpperCase()));}catch(Exception ex){throw new ApiException(400,"Invalid attendance status");}
        a.setRemarks(r.remarks());attendance.save(a);
    }
    @Transactional public void deleteAttendance(Long id, String teacherUsername){
        var a=attendance.findById(id).orElseThrow(()->new ApiException(404,"Attendance not found"));
        if(teacherUsername != null){
            var u=users.findByUsername(teacherUsername).orElseThrow();
            var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
            if(!a.getMarkedBy().getId().equals(t.getId())) throw new ApiException(403,"Attendance cannot be deleted");
        }
        attendance.delete(a);
    }
    public List<Map<String,Object>> attendance(){return attendance.findAll().stream().<Map<String,Object>>map(a->Map.of("id",a.getId(),"studentId",a.getStudent().getId(),"courseId",a.getCourse().getId(),"date",a.getAttendanceDate().toString(),"status",a.getStatus().name())).toList();}
    public List<Map<String,Object>> attendanceForStudent(Long studentId){
        return attendance.findByStudentId(studentId).stream().<Map<String,Object>>map(a->Map.of(
            "id",a.getId(),"courseId",a.getCourse().getId(),"date",a.getAttendanceDate().toString(),
            "status",a.getStatus().name(),"remarks",a.getRemarks()==null?"":a.getRemarks())).toList();
    }

    @Transactional public Long examination(ExaminationRequest r,String teacherUsername){
        var c=courses.findById(r.courseId()).orElseThrow();
        if(teacherUsername != null){
            var u=users.findByUsername(teacherUsername).orElseThrow();
            var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
            if(assignments.findByCourseIdAndTeacherId(r.courseId(),t.getId()).isEmpty()){
                throw new ApiException(403,"Course is not assigned");
            }
        }
        var e=new Examination();e.setCourse(c);e.setName(r.name());e.setType(r.type());e.setMaximumMarks(r.maximumMarks());e.setExaminationDate(r.examinationDate());e.setAcademicYear(r.academicYear());e.setSemester(r.semester());examinations.save(e);return e.getId();
    }
    @Transactional public void updateExamination(Long id, ExaminationRequest r, String username){
        var e=examinations.findById(id).orElseThrow(()->new ApiException(404,"Examination not found"));
        if(username != null){
            var u=users.findByUsername(username).orElseThrow();
            var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
            if(assignments.findByCourseIdAndTeacherId(e.getCourse().getId(),t.getId()).isEmpty()) throw new ApiException(403,"Examination cannot be modified");
        }
        if(r.maximumMarks()!=null && r.maximumMarks()<=0) throw new ApiException(422,"Maximum marks must be positive");
        e.setName(r.name());e.setType(r.type());e.setMaximumMarks(r.maximumMarks());e.setExaminationDate(r.examinationDate());e.setAcademicYear(r.academicYear());e.setSemester(r.semester());examinations.save(e);
    }
    @Transactional public void deleteExamination(Long id, String username){
        var e=examinations.findById(id).orElseThrow(()->new ApiException(404,"Examination not found"));
        if(username != null){
            var u=users.findByUsername(username).orElseThrow();
            var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
            if(assignments.findByCourseIdAndTeacherId(e.getCourse().getId(),t.getId()).isEmpty()) throw new ApiException(403,"Examination cannot be deleted");
        }
        if(!results.findByExaminationId(id).isEmpty()) throw new ApiException(409,"Examination has results");
        examinations.delete(e);
    }
    public List<Map<String,Object>> examinations(){return examinations.findAll().stream().<Map<String,Object>>map(e->Map.of("id",e.getId(),"courseId",e.getCourse().getId(),"name",e.getName(),"maximumMarks",e.getMaximumMarks())).toList();}
    @Transactional public Long result(ResultRequest r){
        var e=examinations.findById(r.examinationId()).orElseThrow();var s=students.findById(r.studentId()).orElseThrow();
        if(r.marksObtained().signum()<0||r.marksObtained().compareTo(BigDecimal.valueOf(e.getMaximumMarks()))>0)throw new ApiException(422,"Marks out of range");
        if(results.findByStudentIdAndExaminationId(r.studentId(),r.examinationId()).isPresent())throw new ApiException(409,"Result already exists");
        var result=new Result();result.setExamination(e);result.setStudent(s);result.setMarksObtained(r.marksObtained());
        double pct=r.marksObtained().doubleValue()/e.getMaximumMarks()*100;
        if(pct>=90){result.setGrade("A+");result.setGradePoints(BigDecimal.valueOf(10));}else if(pct>=80){result.setGrade("A");result.setGradePoints(BigDecimal.valueOf(9));}else if(pct>=70){result.setGrade("B");result.setGradePoints(BigDecimal.valueOf(8));}else if(pct>=60){result.setGrade("C");result.setGradePoints(BigDecimal.valueOf(7));}else if(pct>=50){result.setGrade("D");result.setGradePoints(BigDecimal.valueOf(6));}else{result.setGrade("F");result.setGradePoints(BigDecimal.ZERO);}
        results.save(result);return result.getId();
    }
    @Transactional public Long result(ResultRequest r,String teacherUsername){
        var e=examinations.findById(r.examinationId()).orElseThrow();
        var u=users.findByUsername(teacherUsername).orElseThrow();
        var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
        if(assignments.findByCourseIdAndTeacherId(e.getCourse().getId(),t.getId()).isEmpty()){
            throw new ApiException(403,"Course is not assigned");
        }
        return result(r);
    }
    @Transactional public void updateResult(Long id, ResultRequest r, String username){
        var existing=results.findById(id).orElseThrow(()->new ApiException(404,"Result not found"));
        if("PUBLISHED".equals(existing.getPublicationStatus())) throw new ApiException(409,"Published result cannot be changed");
        if(username != null){
            var u=users.findByUsername(username).orElseThrow();
            var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
            if(assignments.findByCourseIdAndTeacherId(existing.getExamination().getCourse().getId(),t.getId()).isEmpty()) throw new ApiException(403,"Result cannot be modified");
        }
        var exam=existing.getExamination();
        if(r.marksObtained().signum()<0||r.marksObtained().compareTo(BigDecimal.valueOf(exam.getMaximumMarks()))>0)throw new ApiException(422,"Marks out of range");
        existing.setMarksObtained(r.marksObtained());
        double pct=r.marksObtained().doubleValue()/exam.getMaximumMarks()*100;
        if(pct>=90){existing.setGrade("A+");existing.setGradePoints(BigDecimal.valueOf(10));}else if(pct>=80){existing.setGrade("A");existing.setGradePoints(BigDecimal.valueOf(9));}else if(pct>=70){existing.setGrade("B");existing.setGradePoints(BigDecimal.valueOf(8));}else if(pct>=60){existing.setGrade("C");existing.setGradePoints(BigDecimal.valueOf(7));}else if(pct>=50){existing.setGrade("D");existing.setGradePoints(BigDecimal.valueOf(6));}else{existing.setGrade("F");existing.setGradePoints(BigDecimal.ZERO);}
        results.save(existing);
    }
    @Transactional public void deleteResult(Long id, String username){
        var existing=results.findById(id).orElseThrow(()->new ApiException(404,"Result not found"));
        if("PUBLISHED".equals(existing.getPublicationStatus())) throw new ApiException(409,"Published result cannot be deleted");
        if(username != null){
            var u=users.findByUsername(username).orElseThrow();
            var t=teachers.findByUserAccountId(u.getId()).orElseThrow();
            if(assignments.findByCourseIdAndTeacherId(existing.getExamination().getCourse().getId(),t.getId()).isEmpty()) throw new ApiException(403,"Result cannot be deleted");
        }
        results.delete(existing);
    }
    @Transactional public void publishResult(Long id){var r=results.findById(id).orElseThrow();r.setPublicationStatus("PUBLISHED");r.setPublishedAt(Instant.now());results.save(r);}
    public List<Map<String,Object>> publishedResultsForStudent(Long studentId){return results.findByStudentId(studentId).stream().filter(r->"PUBLISHED".equals(r.getPublicationStatus())).<Map<String,Object>>map(r->Map.of("id",r.getId(),"examination",r.getExamination().getName(),"marks",r.getMarksObtained(),"grade",r.getGrade(),"gradePoints",r.getGradePoints())).toList();}

    @Transactional public Long announcement(AnnouncementRequest r){var a=new Announcement();a.setTitle(r.title());a.setContent(r.content());if(r.targetRole()!=null)a.setTargetRole(Role.valueOf(r.targetRole()));if(r.departmentId()!=null)a.setDepartment(departments.findById(r.departmentId()).orElseThrow());announcements.save(a);return a.getId();}
    public List<Announcement> announcements(){return announcements.findAll();}
    public Map<String,Object> dashboard(){return Map.of("students",students.count(),"teachers",teachers.count(),"departments",departments.count(),"courses",courses.count(),"activeEnrollments",enrollments.count(),"recentAnnouncements",announcements.findAll(Sort.by(Sort.Direction.DESC,"publishedAt")).stream().limit(5).map(a->a.getTitle()).toList());}
}
