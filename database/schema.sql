CREATE DATABASE campus_placement_db;
USE campus_placement_db;

SHOW DATABASES;



-- 1. STUDENTS TABLE
CREATE TABLE students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL
);

-- 2. SEMESTER MARKS TABLE
CREATE TABLE student_semester_marks (
    student_id INT NOT NULL,
    semester_no INT NOT NULL,
    percentage DECIMAL(5,2) NOT NULL,
    PRIMARY KEY (student_id, semester_no),
    CHECK (semester_no BETWEEN 1 AND 6),
    CHECK (percentage BETWEEN 0 AND 100),
    FOREIGN KEY (student_id)
    REFERENCES students(student_id)
);

-- 3. STUDENT SKILLS TABLE
CREATE TABLE student_skills (
    student_id INT NOT NULL,
    skill_name VARCHAR(50) NOT NULL,
    PRIMARY KEY (student_id, skill_name),
    FOREIGN KEY (student_id)
    REFERENCES students(student_id)
);

-- 4. JOBS TABLE
CREATE TABLE jobs (
    job_id INT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(100) NOT NULL,
    job_title VARCHAR(100) NOT NULL,
    min_percentage DECIMAL(5,2) NOT NULL,
    CHECK (min_percentage BETWEEN 0 AND 100)
);

-- 5. JOB APPLICATIONS TABLE
CREATE TABLE job_applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    job_id INT NOT NULL,
    application_status ENUM(
        'PENDING',
        'SELECTED',
        'REJECTED'
    ) DEFAULT 'PENDING',
    UNIQUE (student_id, job_id),
    FOREIGN KEY (student_id)
    REFERENCES students(student_id),
    FOREIGN KEY (job_id)
    REFERENCES jobs(job_id)
);

-- Student details
ALTER TABLE students
    MODIFY student_name VARCHAR(100) NOT NULL,
    MODIFY department VARCHAR(50) NOT NULL;

-- Semester marks
ALTER TABLE student_semester_marks
    MODIFY percentage DECIMAL(5,2) NOT NULL,
    ADD CONSTRAINT chk_semester_no
    CHECK (semester_no BETWEEN 1 AND 6),
    ADD CONSTRAINT chk_percentage
    CHECK (percentage BETWEEN 0 AND 100);

-- Student skills
ALTER TABLE student_skills
    MODIFY skill_name VARCHAR(100) NOT NULL,
    ADD CONSTRAINT uq_student_skill
    UNIQUE (student_id, skill_name);

-- Jobs
ALTER TABLE jobs
    MODIFY company_name VARCHAR(100) NOT NULL,
    MODIFY job_title VARCHAR(100) NOT NULL,
    MODIFY min_percentage DECIMAL(5,2) NOT NULL,
    ADD CONSTRAINT chk_job_percentage
    CHECK (min_percentage BETWEEN 0 AND 100);

-- Applications
ALTER TABLE job_applications
    MODIFY application_status VARCHAR(20)
    NOT NULL DEFAULT 'PENDING',
    ADD CONSTRAINT chk_application_status
    CHECK (application_status IN ('PENDING', 'SELECTED', 'REJECTED'));

-- Display Tables
SHOW TABLES;


