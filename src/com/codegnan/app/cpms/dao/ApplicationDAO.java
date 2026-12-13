package com.codegnan.app.cpms.dao;

import com.codegnan.app.cpms.util.DBConnection;
import java.sql.*;

public class ApplicationDAO {

    public boolean hasAlreadyApplied(int studentId, int jobId) throws SQLException {
        String sql = "SELECT application_id FROM job_applications WHERE student_id = ? AND job_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int applyForJob(int studentId, int jobId) throws SQLException {
        String sql = "INSERT INTO job_applications(student_id, job_id, application_status) VALUES (?, ?, 'PENDING')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public void printAllApplications() throws SQLException {
        String sql = "SELECT a.application_id, a.student_id, s.student_name, a.job_id, j.company_name, j.job_title, a.application_status " +
                "FROM job_applications a JOIN students s ON a.student_id = s.student_id JOIN jobs j ON a.job_id = j.job_id ORDER BY a.application_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            boolean found = false;
            System.out.println("\n===== ALL APPLICATIONS =====");
            while (rs.next()) {
                found = true;
                System.out.println("-------------------------");
                System.out.println("Application ID: " + rs.getInt("application_id"));
                System.out.println("Student ID: " + rs.getInt("student_id"));
                System.out.println("Student Name: " + rs.getString("student_name"));
                System.out.println("Job ID: " + rs.getInt("job_id"));
                System.out.println("Company: " + rs.getString("company_name"));
                System.out.println("Job Title: " + rs.getString("job_title"));
                System.out.println("Status: " + rs.getString("application_status"));
            }
            if (!found) System.out.println("No applications found.");
        }
    }

    public void printStudentApplications(int studentId) throws SQLException {
        String sql = "SELECT a.application_id, j.company_name, j.job_title, a.application_status " +
                "FROM job_applications a JOIN jobs j ON a.job_id = j.job_id WHERE a.student_id = ? ORDER BY a.application_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                System.out.println("\n===== MY APPLICATIONS =====");
                while (rs.next()) {
                    found = true;
                    System.out.println("-------------------------");
                    System.out.println("Application ID: " + rs.getInt("application_id"));
                    System.out.println("Company: " + rs.getString("company_name"));
                    System.out.println("Job Title: " + rs.getString("job_title"));
                    System.out.println("Status: " + rs.getString("application_status"));
                }
                if (!found) System.out.println("No applications found.");
            }
        }
    }

    public boolean updateStatus(int applicationId, String status) throws SQLException {
        String sql = "UPDATE job_applications SET application_status = ? WHERE application_id = ? AND application_status = 'PENDING'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, applicationId);
            return ps.executeUpdate() == 1;
        }
    }

    public void printReports() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            String totalSQL = "SELECT (SELECT COUNT(*) FROM students) AS total_students, " +
                    "(SELECT COUNT(*) FROM jobs) AS total_jobs, " +
                    "(SELECT COUNT(*) FROM job_applications) AS total_applications";
            try (PreparedStatement ps = con.prepareStatement(totalSQL);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("\n===== PLACEMENT REPORT =====");
                    System.out.println("Total Students: " + rs.getInt("total_students"));
                    System.out.println("Total Jobs: " + rs.getInt("total_jobs"));
                    System.out.println("Total Applications: " + rs.getInt("total_applications"));
                }
            }

            int pending = 0, selected = 0, rejected = 0;
            String statusSQL = "SELECT application_status, COUNT(*) AS application_count FROM job_applications GROUP BY application_status";
            try (PreparedStatement ps = con.prepareStatement(statusSQL);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("application_status");
                    int count = rs.getInt("application_count");
                    if ("PENDING".equals(status)) pending = count;
                    else if ("SELECTED".equals(status)) selected = count;
                    else if ("REJECTED".equals(status)) rejected = count;
                }
                System.out.println("\n===== APPLICATION STATUS REPORT =====");
                System.out.println("Pending: " + pending);
                System.out.println("Selected: " + selected);
                System.out.println("Rejected: " + rejected);
            }
        }
    }
}