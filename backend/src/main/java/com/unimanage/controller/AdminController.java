package com.unimanage.controller;

import com.unimanage.dto.CommonDtos.*;
import com.unimanage.service.AcademicService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AcademicService service;
    public AdminController(AcademicService service){this.service=service;}

    @GetMapping("/dashboard") public Map<String,Object> dashboard(){return service.dashboard();}
    @GetMapping("/departments") public Object departments(){return service.departments();}
    @PostMapping("/departments") public DepartmentResponse department(@Valid @RequestBody DepartmentRequest r){return service.createDepartment(r);}
    @GetMapping("/students") public Object students(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(required=false) String search){return service.studentPage(page,size,search);}
    @GetMapping("/students/{id}") public StudentResponse student(@PathVariable Long id){return service.student(id);}
    @PostMapping("/students") public StudentResponse student(@Valid @RequestBody StudentRequest r){return service.createStudent(r);}
    @PatchMapping("/students/{id}/status") public Map<String,String> deactivateStudent(@PathVariable Long id){service.deactivateStudent(id);return Map.of("status","INACTIVE");}
    @GetMapping("/teachers") public Object teachers(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(required=false) String search){return service.teacherPage(page,size,search);}
    @GetMapping("/teachers/{id}") public TeacherResponse teacher(@PathVariable Long id){return service.teacher(id);}
    @PostMapping("/teachers") public TeacherResponse teacher(@Valid @RequestBody TeacherRequest r){return service.createTeacher(r);}
    @PatchMapping("/teachers/{id}/status") public Map<String,String> deactivateTeacher(@PathVariable Long id){service.deactivateTeacher(id);return Map.of("status","INACTIVE");}
    @GetMapping("/courses") public Object courses(){return service.courseList();}
    @PostMapping("/courses") public CourseResponse course(@Valid @RequestBody CourseRequest r){return service.createCourse(r);}
    @PostMapping("/courses/{id}/teachers") public Map<String,String> assign(@PathVariable Long id,@Valid @RequestBody IdRequest r){service.assignTeacher(id,r.id());return Map.of("status","ASSIGNED");}
    @GetMapping("/enrollments") public Object enrollments(){return service.enrollments();}
    @PostMapping("/enrollments") public Map<String,Object> enroll(@Valid @RequestBody EnrollmentRequest r){return Map.of("id",service.enroll(r),"status","ACTIVE");}
    @GetMapping("/attendance") public Object attendance(){return service.attendance();}
    @GetMapping("/examinations") public Object examinations(){return service.examinations();}
    @PostMapping("/examinations") public Map<String,Object> examination(@Valid @RequestBody ExaminationRequest r){return Map.of("id",service.examination(r,null),"status","ACTIVE");}
    @PostMapping("/results") public Map<String,Object> result(@Valid @RequestBody ResultRequest r){return Map.of("id",service.result(r),"publicationStatus","DRAFT");}
    @PostMapping("/results/{id}/publish") public Map<String,String> publish(@PathVariable Long id){service.publishResult(id);return Map.of("publicationStatus","PUBLISHED");}
    @PostMapping("/announcements") public Map<String,Object> announcement(@Valid @RequestBody AnnouncementRequest r){return Map.of("id",service.announcement(r),"status","ACTIVE");}
}
