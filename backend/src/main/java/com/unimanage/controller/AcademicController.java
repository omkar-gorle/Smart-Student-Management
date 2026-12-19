package com.unimanage.controller;

import com.unimanage.dto.CommonDtos.*;
import com.unimanage.entity.Role;
import com.unimanage.exception.ApiException;
import com.unimanage.repository.*;
import com.unimanage.service.AcademicService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AcademicController {
    private final AcademicService service;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final UserAccountRepository users;
    public AcademicController(AcademicService service,StudentRepository students,TeacherRepository teachers,UserAccountRepository users){this.service=service;this.students=students;this.teachers=teachers;this.users=users;}

    @GetMapping("/courses") public Object courses(){return service.courseList();}
    @GetMapping("/announcements") public Object announcements(){return service.announcements().stream().map(a->Map.of("id",a.getId(),"title",a.getTitle(),"content",a.getContent(),"status",a.getStatus().name())).toList();}

    @GetMapping("/students/me")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentResponse me(Authentication auth){var u=users.findByUsername(auth.getName()).orElseThrow();var s=students.findByUserAccountId(u.getId()).orElseThrow();return service.student(s.getId());}
    @GetMapping("/students/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT')")
    public StudentResponse student(@PathVariable Long id,Authentication auth){if(auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_STUDENT"))){var u=users.findByUsername(auth.getName()).orElseThrow();var s=students.findByUserAccountId(u.getId()).orElseThrow();if(!s.getId().equals(id))throw new ApiException(403,"Forbidden");}return service.student(id);}

    @GetMapping("/teachers/me")
    @PreAuthorize("hasRole('TEACHER')")
    public TeacherResponse meTeacher(Authentication auth){var u=users.findByUsername(auth.getName()).orElseThrow();var t=teachers.findByUserAccountId(u.getId()).orElseThrow();return service.teacher(t.getId());}
    @PostMapping("/attendance")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Map<String,Object> attendance(@Valid @RequestBody AttendanceRequest r,Authentication auth){return Map.of("id",service.attendance(r,auth.getName()),"status","MARKED");}
    @PutMapping("/attendance/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Map<String,String> updateAttendance(@PathVariable Long id,@Valid @RequestBody AttendanceRequest r,Authentication auth){service.updateAttendance(id,r,auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_TEACHER"))?auth.getName():null);return Map.of("status","UPDATED");}
    @DeleteMapping("/attendance/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Map<String,String> deleteAttendance(@PathVariable Long id,Authentication auth){service.deleteAttendance(id,auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_TEACHER"))?auth.getName():null);return Map.of("status","DELETED");}
    @GetMapping("/attendance/student/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT')")
    public Object studentAttendance(@PathVariable Long id,Authentication auth){
        if(auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_STUDENT"))){
            var u=users.findByUsername(auth.getName()).orElseThrow();
            var s=students.findByUserAccountId(u.getId()).orElseThrow();
            if(!s.getId().equals(id))throw new ApiException(403,"Forbidden");
        }
        return service.attendanceForStudent(id);
    }
    @PostMapping("/examinations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public Map<String,Object> examination(@Valid @RequestBody ExaminationRequest r,Authentication auth){return Map.of("id",service.examination(r,auth.getName()),"status","ACTIVE");}
    @PutMapping("/examinations/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public Map<String,String> updateExamination(@PathVariable Long id,@Valid @RequestBody ExaminationRequest r,Authentication auth){service.updateExamination(id,r,auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_TEACHER"))?auth.getName():null);return Map.of("status","UPDATED");}
    @DeleteMapping("/examinations/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public Map<String,String> deleteExamination(@PathVariable Long id,Authentication auth){service.deleteExamination(id,auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_TEACHER"))?auth.getName():null);return Map.of("status","DELETED");}
    @PostMapping("/results")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public Map<String,Object> result(@Valid @RequestBody ResultRequest r,Authentication auth){
        Long id=auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_TEACHER"))
            ?service.result(r,auth.getName())
            :service.result(r);
        return Map.of("id",id,"publicationStatus","DRAFT");
    }
    @PostMapping("/results/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String,String> publish(@PathVariable Long id){service.publishResult(id);return Map.of("publicationStatus","PUBLISHED");}
    @PutMapping("/results/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public Map<String,String> updateResult(@PathVariable Long id,@Valid @RequestBody ResultRequest r,Authentication auth){service.updateResult(id,r,auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_TEACHER"))?auth.getName():null);return Map.of("status","UPDATED");}
    @DeleteMapping("/results/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public Map<String,String> deleteResult(@PathVariable Long id,Authentication auth){service.deleteResult(id,auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_TEACHER"))?auth.getName():null);return Map.of("status","DELETED");}
    @GetMapping("/results/student/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT')")
    public Object studentResults(@PathVariable Long id,Authentication auth){if(auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_STUDENT"))){var u=users.findByUsername(auth.getName()).orElseThrow();var s=students.findByUserAccountId(u.getId()).orElseThrow();if(!s.getId().equals(id))throw new ApiException(403,"Forbidden");}return service.publishedResultsForStudent(id);}
}
