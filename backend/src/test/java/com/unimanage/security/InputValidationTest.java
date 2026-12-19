package com.unimanage.security;

import com.unimanage.dto.CommonDtos.StudentRequest;
import com.unimanage.dto.CommonDtos.TeacherRequest;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class InputValidationTest {
    @Test
    void rejectsMissingOrWeakAccountPasswords() {
        var validator = Validation.buildDefaultValidatorFactory().getValidator();

        var student = new StudentRequest(
            "S1", "Sam", "Student", "student@example.com", null, null, 1L, 1, "short");
        var teacher = new TeacherRequest(
            "T1", "T", "Teacher", "teacher@example.com", null, 1L, "Professor", "");

        assertFalse(validator.validate(student).isEmpty());
        assertFalse(validator.validate(teacher).isEmpty());
    }
}
