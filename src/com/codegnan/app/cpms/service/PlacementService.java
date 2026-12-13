package com.codegnan.app.cpms.service;

import com.codegnan.app.cpms.dao.*;
import com.codegnan.app.cpms.model.*;
import java.sql.*;
import java.util.*;

public class PlacementService {
    private final StudentDAO studentDAO = new StudentDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final ApplicationDAO applicationDAO = new ApplicationDAO();

    public void registerStudent(String name, String dept, int[] marks, String skillInput) {
        try {
            if (name.isEmpty() || dept.isEmpty()) {
                throw new IllegalArgumentException("Name and department cannot be blank.");
            }
            double total = 0;
            for (int m : marks) {
                if (m < 0 || m > 100) throw new IllegalArgumentException("Marks must be between 0 and 100.");
                total += m;
            }
            Set<String> skills = new HashSet<>();
            for (String s : skillInput.split(",")) {
                String clean = s.trim().toUpperCase(Locale.ROOT);
                if (!clean.isEmpty()) skills.add(clean);
            }

            Student student = new Student(name, dept, marks, skills);
            int studentId = studentDAO.registerStudent(student);
            System.out.println("\nStudent Registered Successfully!");
            System.out.println("Student ID: " + studentId);
            System.out.printf("Average Percentage: %.2f%%%n", total / 6);
        } catch (Exception e) {
            System.out.println("Registration Failed: " + e.getMessage());
        }
    }

    public void viewAllStudents() {
        try {
            List<Student> students = studentDAO.getAllStudents();
            System.out.println("\n===== ALL STUDENTS =====");
            if (students.isEmpty()) {
                System.out.println("No records found.");
                return;
            }
            for (Student s : students) {
                System.out.println("-------------------------");
                System.out.println("Student ID: " + s.getStudentId());
                System.out.println("Name: " + s.getName());
                System.out.println("Department: " + s.getDepartment());
                System.out.printf("Average: %.2f%%%n", s.getAverage());
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void addJob(String company, String title, double minimum) {
        if (company.isEmpty() || title.isEmpty() || minimum < 0 || minimum > 100) {
            System.out.println("Invalid job details.");
            return;
        }
        try {
            int jobId = jobDAO.addJob(new Job(company, title, minimum));
            if (jobId != -1) {
                System.out.println("Job Added Successfully!");
                System.out.println("Job ID: " + jobId);
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewJobs(boolean isAdmin) {
        try {
            List<Job> jobs = jobDAO.getAllJobs();
            System.out.println("\n===== AVAILABLE JOBS =====");
            if (jobs.isEmpty()) {
                System.out.println(isAdmin ? "No jobs found." : "No jobs available.");
                return;
            }
            for (Job j : jobs) {
                System.out.println("-------------------------");
                System.out.println("Job ID: " + j.getJobId());
                System.out.println("Company: " + j.getCompanyName());
                System.out.println("Title: " + j.getJobTitle());
                System.out.println((isAdmin ? "Minimum Percentage: " : "Minimum Average: ") + j.getMinPercentage() + "%");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void applyForJob(int studentId, int jobId) {
        try {
            double[] stats = studentDAO.getStudentAverageAndCount(studentId);
            if ((int) stats[1] != 6) {
                System.out.println("Six semester marks are required.");
                return;
            }
            Double minPct = jobDAO.getJobMinPercentage(jobId);
            if (minPct == null) {
                System.out.println("Job not found!");
                return;
            }
            System.out.printf("Your Average: %.2f%%%n", stats[0]);
            System.out.println("Required Average: " + minPct + "%");
            if (stats[0] < minPct) {
                System.out.println("Not Eligible for this Job!");
                return;
            }
            if (applicationDAO.hasAlreadyApplied(studentId, jobId)) {
                System.out.println("Already applied for this job!");
                return;
            }
            int appId = applicationDAO.applyForJob(studentId, jobId);
            if (appId != -1) {
                System.out.println("Application Submitted Successfully!");
                System.out.println("Application ID: " + appId);
                System.out.println("Status: PENDING");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Duplicate application is not allowed!");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void updateApplicationStatus(int appId, int statusChoice) {
        String status = (statusChoice == 1) ? "SELECTED" : (statusChoice == 2) ? "REJECTED" : "";
        if (status.isEmpty()) {
            System.out.println("Invalid status choice.");
            return;
        }
        try {
            if (applicationDAO.updateStatus(appId, status)) {
                System.out.println("Status Updated Successfully!");
                System.out.println("New Status: " + status);
            } else {
                System.out.println("Application not found or already decided.");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public boolean checkStudentExists(int studentId) {
        try {
            return studentDAO.studentExists(studentId);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public void viewProfile(int studentId) {
        try { studentDAO.printStudentProfile(studentId); } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    public void viewAllApplications() {
        try { applicationDAO.printAllApplications(); } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    public void viewStudentApplications(int studentId) {
        try { applicationDAO.printStudentApplications(studentId); } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    public void viewReports() {
        try { applicationDAO.printReports(); } catch (SQLException e) { System.out.println("Report Error: " + e.getMessage()); }
    }
}