CREATE DATABASE IF NOT EXISTS placement_db;
USE placement_db;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(64) NOT NULL,
  role ENUM('STUDENT','RECRUITER','ADMIN') NOT NULL,
  approved BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE students (
  user_id INT PRIMARY KEY,
  branch VARCHAR(20) NOT NULL,
  cgpa DECIMAL(4,2) NOT NULL,
  skills VARCHAR(255),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE companies (
  user_id INT PRIMARY KEY,
  company_name VARCHAR(100) NOT NULL,
  description VARCHAR(255),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE jobs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  recruiter_id INT NOT NULL,
  title VARCHAR(120) NOT NULL,
  description TEXT,
  location VARCHAR(100),
  package_lpa DECIMAL(5,2) DEFAULT 0,
  min_cgpa DECIMAL(4,2) DEFAULT 0,
  allowed_branches VARCHAR(100) DEFAULT 'ALL',
  status ENUM('OPEN','CLOSED') DEFAULT 'OPEN',
  applicant_count INT DEFAULT 0,
  FOREIGN KEY (recruiter_id) REFERENCES companies(user_id) ON DELETE CASCADE
);

CREATE TABLE applications (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  job_id INT NOT NULL,
  status ENUM('APPLIED','SHORTLISTED','SELECTED','REJECTED') DEFAULT 'APPLIED',
  applied_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_student_job (student_id, job_id),
  FOREIGN KEY (student_id) REFERENCES students(user_id) ON DELETE CASCADE,
  FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);


INSERT INTO users (name, email, password_hash, role, approved)
VALUES ('Placement Officer', 'admin@placement.com',
        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', TRUE);
