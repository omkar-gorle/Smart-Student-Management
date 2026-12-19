CREATE TABLE courses (
 id BIGSERIAL PRIMARY KEY, course_code VARCHAR(20) NOT NULL UNIQUE, course_name VARCHAR(150) NOT NULL,
 description VARCHAR(1000), credits INTEGER NOT NULL DEFAULT 3, department_id BIGINT NOT NULL REFERENCES departments(id),
 semester INTEGER, academic_year VARCHAR(20), status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE course_teacher_assignments (
 id BIGSERIAL PRIMARY KEY, course_id BIGINT NOT NULL REFERENCES courses(id),
 teacher_id BIGINT NOT NULL REFERENCES teachers(id), assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uk_course_teacher UNIQUE(course_id, teacher_id)
);

CREATE TABLE enrollments (
 id BIGSERIAL PRIMARY KEY, student_id BIGINT NOT NULL REFERENCES students(id),
 course_id BIGINT NOT NULL REFERENCES courses(id), academic_year VARCHAR(20) NOT NULL,
 semester INTEGER NOT NULL, enrollment_date DATE NOT NULL DEFAULT CURRENT_DATE,
 status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
 CONSTRAINT uk_active_enrollment UNIQUE(student_id, course_id, academic_year, semester)
);

CREATE TABLE attendance (
 id BIGSERIAL PRIMARY KEY, student_id BIGINT NOT NULL REFERENCES students(id),
 course_id BIGINT NOT NULL REFERENCES courses(id), marked_by_teacher_id BIGINT NOT NULL REFERENCES teachers(id),
 attendance_date DATE NOT NULL, status VARCHAR(20) NOT NULL,
 remarks VARCHAR(500), CONSTRAINT uk_attendance_session UNIQUE(student_id, course_id, attendance_date)
);

CREATE TABLE examinations (
 id BIGSERIAL PRIMARY KEY, course_id BIGINT NOT NULL REFERENCES courses(id),
 examination_name VARCHAR(150) NOT NULL, examination_type VARCHAR(50),
 maximum_marks INTEGER NOT NULL CHECK(maximum_marks > 0),
 examination_date DATE, academic_year VARCHAR(20), semester INTEGER,
 status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE results (
 id BIGSERIAL PRIMARY KEY, examination_id BIGINT NOT NULL REFERENCES examinations(id),
 student_id BIGINT NOT NULL REFERENCES students(id),
 marks_obtained NUMERIC(8,2) NOT NULL CHECK(marks_obtained >= 0),
 grade VARCHAR(10), grade_points NUMERIC(4,2),
 publication_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
 entered_by_teacher_id BIGINT REFERENCES teachers(id), published_at TIMESTAMP,
 CONSTRAINT uk_student_examination UNIQUE(student_id, examination_id)
);

CREATE TABLE announcements (
 id BIGSERIAL PRIMARY KEY, title VARCHAR(200) NOT NULL, content VARCHAR(4000) NOT NULL,
 target_role VARCHAR(20), department_id BIGINT REFERENCES departments(id),
 published_at TIMESTAMP, status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE notifications (
 id BIGSERIAL PRIMARY KEY, user_account_id BIGINT NOT NULL REFERENCES user_accounts(id),
 title VARCHAR(200) NOT NULL, message VARCHAR(2000) NOT NULL,
 notification_type VARCHAR(30), is_read BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_students_department ON students(department_id);
CREATE INDEX idx_teachers_department ON teachers(department_id);
CREATE INDEX idx_courses_department ON courses(department_id);
CREATE INDEX idx_enrollments_student ON enrollments(student_id);
CREATE INDEX idx_enrollments_course ON enrollments(course_id);
CREATE INDEX idx_attendance_student_course ON attendance(student_id, course_id);
CREATE INDEX idx_results_student ON results(student_id);
