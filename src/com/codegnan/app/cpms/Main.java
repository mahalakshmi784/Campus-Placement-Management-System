
package com.codegnan.app.cpms;

import java.sql.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/campus_placement_db";
        String username = "root";
        String password = System.getenv("DB_PASSWORD");

        try (Connection con = DriverManager.getConnection(url, username, password)) {

            boolean running = true;

            while (running) {

                System.out.println("\n===== CAMPUS PLACEMENT MANAGEMENT SYSTEM =====");
                System.out.println("1. Register Student");
                System.out.println("2. Admin Menu");
                System.out.println("3. Student Menu");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");

                int choice = sc.nextInt();
                sc.nextLine();

                // 1. STUDENT REGISTRATION
                if (choice == 1) {

                    con.setAutoCommit(false);

                    try {
                        System.out.print("Enter student name: ");
                        String name = sc.nextLine().trim();

                        System.out.print("Enter department: ");
                        String department = sc.nextLine().trim();

                        if (name.isEmpty() || department.isEmpty()) {
                            throw new IllegalArgumentException(
                                    "Name and department cannot be blank.");
                        }

                        int[] marks = new int[6];
                        double total = 0;

                        for (int i = 0; i < 6; i++) {
                            System.out.print("Enter semester " + (i + 1) + " percentage: ");
                            marks[i] = sc.nextInt();

                            if (marks[i] < 0 || marks[i] > 100) {
                                throw new IllegalArgumentException(
                                        "Marks must be between 0 and 100.");
                            }

                            total += marks[i];
                        }

                        double average = total / 6;
                        sc.nextLine();

                        System.out.print("Enter skills separated by commas: ");
                        String skillInput = sc.nextLine();

                        Set<String> skills = new HashSet<>();

                        for (String skill : skillInput.split(",")) {
                            String cleanSkill = skill.trim().toUpperCase(Locale.ROOT);
                            if (!cleanSkill.isEmpty()) {
                                skills.add(cleanSkill);
                            }
                        }

                        String studentSQL =
                                "INSERT INTO students(student_name, department) VALUES (?, ?)";

                        int studentId;

                        try (PreparedStatement ps = con.prepareStatement(
                                studentSQL, Statement.RETURN_GENERATED_KEYS)) {

                            ps.setString(1, name);
                            ps.setString(2, department);
                            ps.executeUpdate();

                            try (ResultSet rs = ps.getGeneratedKeys()) {
                                if (!rs.next()) {
                                    throw new SQLException("Student ID not generated.");
                                }
                                studentId = rs.getInt(1);
                            }
                        }

                        String marksSQL =
                                "INSERT INTO student_semester_marks " +
                                        "(student_id, semester_no, percentage) VALUES (?, ?, ?)";

                        try (PreparedStatement ps = con.prepareStatement(marksSQL)) {
                            for (int i = 0; i < 6; i++) {
                                ps.setInt(1, studentId);
                                ps.setInt(2, i + 1);
                                ps.setInt(3, marks[i]);
                                ps.addBatch();
                            }
                            ps.executeBatch();
                        }

                        String skillsSQL =
                                "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";

                        try (PreparedStatement ps = con.prepareStatement(skillsSQL)) {
                            for (String skill : skills) {
                                ps.setInt(1, studentId);
                                ps.setString(2, skill);
                                ps.addBatch();
                            }
                            ps.executeBatch();
                        }

                        con.commit();

                        System.out.println("\nStudent Registered Successfully!");
                        System.out.println("Student ID: " + studentId);
                        System.out.printf("Average Percentage: %.2f%%%n", average);

                    } catch (Exception e) {
                        con.rollback();
                        System.out.println("Registration Failed: " + e.getMessage());
                        sc.nextLine();

                    } finally {
                        con.setAutoCommit(true);
                    }
                }

                // 2. ADMIN MENU
                else if (choice == 2) {

                    boolean adminRunning = true;

                    while (adminRunning) {

                        System.out.println("\n===== ADMIN MENU =====");
                        System.out.println("Admin ID: 0 - College Admin");
                        System.out.println("1. View All Students");
                        System.out.println("2. Add a Job");
                        System.out.println("3. View All Jobs");
                        System.out.println("4. View All Applications");
                        System.out.println("5. Update Application Status");
                        System.out.println("6. View Reports");
                        System.out.println("0. Back to Main Menu");
                        System.out.print("Enter admin choice: ");

                        int adminChoice = sc.nextInt();
                        sc.nextLine();

                        // VIEW STUDENTS
                        if (adminChoice == 1) {

                            String sql =
                                    "SELECT s.student_id, s.student_name, s.department, " +
                                            "AVG(m.percentage) AS average_percentage " +
                                            "FROM students s JOIN student_semester_marks m " +
                                            "ON s.student_id = m.student_id " +
                                            "GROUP BY s.student_id, s.student_name, s.department " +
                                            "ORDER BY s.student_id";

                            try (PreparedStatement ps = con.prepareStatement(sql);
                                 ResultSet rs = ps.executeQuery()) {

                                boolean found = false;

                                System.out.println("\n===== ALL STUDENTS =====");

                                while (rs.next()) {
                                    found = true;
                                    System.out.println("-------------------------");
                                    System.out.println("Student ID: " + rs.getInt("student_id"));
                                    System.out.println("Name: " + rs.getString("student_name"));
                                    System.out.println("Department: " + rs.getString("department"));
                                    System.out.printf("Average: %.2f%%%n",
                                            rs.getDouble("average_percentage"));
                                }

                                if (!found) {
                                    System.out.println("No records found.");
                                }

                            } catch (SQLException e) {
                                System.out.println("Error: " + e.getMessage());
                            }
                        }

                        // ADD JOB
                        else if (adminChoice == 2) {

                            System.out.println("\n===== ADD JOB =====");

                            System.out.print("Company Name: ");
                            String company = sc.nextLine().trim();

                            System.out.print("Job Title: ");
                            String title = sc.nextLine().trim();

                            System.out.print("Minimum Average Percentage: ");
                            double minimum = sc.nextDouble();
                            sc.nextLine();

                            if (company.isEmpty() || title.isEmpty()
                                    || minimum < 0 || minimum > 100) {
                                System.out.println("Invalid job details.");
                            } else {

                                String sql =
                                        "INSERT INTO jobs(company_name, job_title, min_percentage) " +
                                                "VALUES (?, ?, ?)";

                                try (PreparedStatement ps = con.prepareStatement(
                                        sql, Statement.RETURN_GENERATED_KEYS)) {

                                    ps.setString(1, company);
                                    ps.setString(2, title);
                                    ps.setDouble(3, minimum);
                                    ps.executeUpdate();

                                    try (ResultSet rs = ps.getGeneratedKeys()) {
                                        if (rs.next()) {
                                            System.out.println("Job Added Successfully!");
                                            System.out.println("Job ID: " + rs.getInt(1));
                                        }
                                    }

                                } catch (SQLException e) {
                                    System.out.println("Error: " + e.getMessage());
                                }
                            }
                        }

                        // VIEW JOBS
                        else if (adminChoice == 3) {

                            String sql = "SELECT * FROM jobs ORDER BY job_id";

                            try (PreparedStatement ps = con.prepareStatement(sql);
                                 ResultSet rs = ps.executeQuery()) {

                                boolean found = false;

                                System.out.println("\n===== AVAILABLE JOBS =====");

                                while (rs.next()) {
                                    found = true;
                                    System.out.println("-------------------------");
                                    System.out.println("Job ID: " + rs.getInt("job_id"));
                                    System.out.println("Company: " + rs.getString("company_name"));
                                    System.out.println("Title: " + rs.getString("job_title"));
                                    System.out.println("Minimum Percentage: " +
                                            rs.getDouble("min_percentage") + "%");
                                }

                                if (!found) {
                                    System.out.println("No jobs found.");
                                }

                            } catch (SQLException e) {
                                System.out.println("Error: " + e.getMessage());
                            }
                        }

                        // VIEW ALL APPLICATIONS
                        else if (adminChoice == 4) {

                            String sql =
                                    "SELECT a.application_id, a.student_id, s.student_name, " +
                                            "a.job_id, j.company_name, j.job_title, a.application_status " +
                                            "FROM job_applications a " +
                                            "JOIN students s ON a.student_id = s.student_id " +
                                            "JOIN jobs j ON a.job_id = j.job_id " +
                                            "ORDER BY a.application_id";

                            try (PreparedStatement ps = con.prepareStatement(sql);
                                 ResultSet rs = ps.executeQuery()) {

                                boolean found = false;

                                System.out.println("\n===== ALL APPLICATIONS =====");

                                while (rs.next()) {
                                    found = true;
                                    System.out.println("-------------------------");
                                    System.out.println("Application ID: " +
                                            rs.getInt("application_id"));
                                    System.out.println("Student ID: " + rs.getInt("student_id"));
                                    System.out.println("Student Name: " +
                                            rs.getString("student_name"));
                                    System.out.println("Job ID: " + rs.getInt("job_id"));
                                    System.out.println("Company: " +
                                            rs.getString("company_name"));
                                    System.out.println("Job Title: " +
                                            rs.getString("job_title"));
                                    System.out.println("Status: " +
                                            rs.getString("application_status"));
                                }

                                if (!found) {
                                    System.out.println("No applications found.");
                                }

                            } catch (SQLException e) {
                                System.out.println("Error: " + e.getMessage());
                            }
                        }

                        // UPDATE APPLICATION STATUS
                        else if (adminChoice == 5) {

                            System.out.print("Enter Application ID: ");
                            int applicationId = sc.nextInt();

                            System.out.println("1. SELECTED");
                            System.out.println("2. REJECTED");
                            System.out.print("Choose status: ");

                            int statusChoice = sc.nextInt();
                            sc.nextLine();

                            String status = "";

                            if (statusChoice == 1) {
                                status = "SELECTED";
                            } else if (statusChoice == 2) {
                                status = "REJECTED";
                            } else {
                                System.out.println("Invalid status choice.");
                            }

                            if (!status.isEmpty()) {

                                String sql =
                                        "UPDATE job_applications SET application_status = ? " +
                                                "WHERE application_id = ? " +
                                                "AND application_status = 'PENDING'";

                                try (PreparedStatement ps = con.prepareStatement(sql)) {
                                    ps.setString(1, status);
                                    ps.setInt(2, applicationId);

                                    int rows = ps.executeUpdate();

                                    if (rows == 1) {
                                        System.out.println("Status Updated Successfully!");
                                        System.out.println("New Status: " + status);
                                    } else {
                                        System.out.println(
                                                "Application not found or already decided.");
                                    }

                                } catch (SQLException e) {
                                    System.out.println("Error: " + e.getMessage());
                                }
                            }
                        }

                        // REPORTS
                        else if (adminChoice == 6) {

                            String totalSQL =
                                    "SELECT " +
                                            "(SELECT COUNT(*) FROM students) AS total_students, " +
                                            "(SELECT COUNT(*) FROM jobs) AS total_jobs, " +
                                            "(SELECT COUNT(*) FROM job_applications) AS total_applications";

                            try (PreparedStatement ps = con.prepareStatement(totalSQL);
                                 ResultSet rs = ps.executeQuery()) {

                                if (rs.next()) {
                                    System.out.println("\n===== PLACEMENT REPORT =====");
                                    System.out.println("Total Students: " +
                                            rs.getInt("total_students"));
                                    System.out.println("Total Jobs: " +
                                            rs.getInt("total_jobs"));
                                    System.out.println("Total Applications: " +
                                            rs.getInt("total_applications"));
                                }

                            } catch (SQLException e) {
                                System.out.println("Report Error: " + e.getMessage());
                            }

                            int pending = 0;
                            int selected = 0;
                            int rejected = 0;

                            String statusSQL =
                                    "SELECT application_status, COUNT(*) AS application_count " +
                                            "FROM job_applications GROUP BY application_status";

                            try (PreparedStatement ps = con.prepareStatement(statusSQL);
                                 ResultSet rs = ps.executeQuery()) {

                                while (rs.next()) {
                                    String status = rs.getString("application_status");
                                    int count = rs.getInt("application_count");

                                    if ("PENDING".equals(status)) {
                                        pending = count;
                                    } else if ("SELECTED".equals(status)) {
                                        selected = count;
                                    } else if ("REJECTED".equals(status)) {
                                        rejected = count;
                                    }
                                }

                                System.out.println("\n===== APPLICATION STATUS REPORT =====");
                                System.out.println("Pending: " + pending);
                                System.out.println("Selected: " + selected);
                                System.out.println("Rejected: " + rejected);

                            } catch (SQLException e) {
                                System.out.println("Status Report Error: " + e.getMessage());
                            }
                        }

                        else if (adminChoice == 0) {
                            adminRunning = false;
                        }

                        else {
                            System.out.println("Invalid admin choice.");
                        }
                    }
                }

                // 3. STUDENT MENU
                else if (choice == 3) {

                    System.out.print("Enter your Student ID: ");
                    int studentId = sc.nextInt();
                    sc.nextLine();

                    String checkSQL = "SELECT student_id FROM students WHERE student_id = ?";
                    boolean studentExists = false;

                    try (PreparedStatement ps = con.prepareStatement(checkSQL)) {
                        ps.setInt(1, studentId);

                        try (ResultSet rs = ps.executeQuery()) {
                            studentExists = rs.next();
                        }
                    }

                    if (!studentExists) {
                        System.out.println("Student not found!");
                        continue;
                    }

                    boolean studentRunning = true;

                    while (studentRunning) {

                        System.out.println("\n===== STUDENT MENU =====");
                        System.out.println("1. View My Profile");
                        System.out.println("2. View Jobs");
                        System.out.println("3. Apply for a Job");
                        System.out.println("4. View My Applications");
                        System.out.println("0. Back to Main Menu");
                        System.out.print("Enter student choice: ");

                        int studentChoice = sc.nextInt();
                        sc.nextLine();

                        // VIEW PROFILE
                        if (studentChoice == 1) {

                            String sql =
                                    "SELECT student_name, department FROM students " +
                                            "WHERE student_id = ?";

                            try (PreparedStatement ps = con.prepareStatement(sql)) {
                                ps.setInt(1, studentId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    if (rs.next()) {
                                        System.out.println("\n===== MY PROFILE =====");
                                        System.out.println("Student ID: " + studentId);
                                        System.out.println("Name: " +
                                                rs.getString("student_name"));
                                        System.out.println("Department: " +
                                                rs.getString("department"));
                                    }
                                }
                            }

                            String marksSQL =
                                    "SELECT semester_no, percentage FROM student_semester_marks " +
                                            "WHERE student_id = ? ORDER BY semester_no";

                            try (PreparedStatement ps = con.prepareStatement(marksSQL)) {
                                ps.setInt(1, studentId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    double total = 0;
                                    int count = 0;

                                    System.out.println("\nSemester Marks:");

                                    while (rs.next()) {
                                        System.out.println("Semester " +
                                                rs.getInt("semester_no") + ": " +
                                                rs.getInt("percentage") + "%");

                                        total += rs.getDouble("percentage");
                                        count++;
                                    }

                                    if (count == 6) {
                                        System.out.printf("Average: %.2f%%%n",
                                                total / count);
                                    }
                                }
                            }

                            String skillsSQL =
                                    "SELECT skill_name FROM student_skills WHERE student_id = ?";

                            try (PreparedStatement ps = con.prepareStatement(skillsSQL)) {
                                ps.setInt(1, studentId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    System.out.println("\nMy Skills:");

                                    boolean found = false;

                                    while (rs.next()) {
                                        found = true;
                                        System.out.println("- " +
                                                rs.getString("skill_name"));
                                    }

                                    if (!found) {
                                        System.out.println("No skills found.");
                                    }
                                }
                            }
                        }

                        // VIEW JOBS
                        else if (studentChoice == 2) {

                            String sql =
                                    "SELECT job_id, company_name, job_title, min_percentage " +
                                            "FROM jobs ORDER BY job_id";

                            try (PreparedStatement ps = con.prepareStatement(sql);
                                 ResultSet rs = ps.executeQuery()) {

                                boolean found = false;

                                System.out.println("\n===== AVAILABLE JOBS =====");

                                while (rs.next()) {
                                    found = true;
                                    System.out.println("-------------------------");
                                    System.out.println("Job ID: " + rs.getInt("job_id"));
                                    System.out.println("Company: " +
                                            rs.getString("company_name"));
                                    System.out.println("Job Title: " +
                                            rs.getString("job_title"));
                                    System.out.println("Minimum Average: " +
                                            rs.getDouble("min_percentage") + "%");
                                }

                                if (!found) {
                                    System.out.println("No jobs available.");
                                }
                            }
                        }

                        // APPLY FOR JOB
                        else if (studentChoice == 3) {

                            System.out.print("Enter Job ID: ");
                            int jobId = sc.nextInt();
                            sc.nextLine();

                            double average;
                            int markCount;

                            String averageSQL =
                                    "SELECT AVG(percentage) AS avg_marks, COUNT(*) AS mark_count " +
                                            "FROM student_semester_marks WHERE student_id = ?";

                            try (PreparedStatement ps = con.prepareStatement(averageSQL)) {
                                ps.setInt(1, studentId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    rs.next();
                                    average = rs.getDouble("avg_marks");
                                    markCount = rs.getInt("mark_count");
                                }
                            }

                            if (markCount != 6) {
                                System.out.println("Six semester marks are required.");
                                continue;
                            }

                            double minimum;
                            boolean jobExists = false;

                            String jobSQL =
                                    "SELECT min_percentage FROM jobs WHERE job_id = ?";

                            try (PreparedStatement ps = con.prepareStatement(jobSQL)) {
                                ps.setInt(1, jobId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    if (rs.next()) {
                                        jobExists = true;
                                        minimum = rs.getDouble("min_percentage");
                                    } else {
                                        minimum = 0;
                                    }
                                }
                            }

                            if (!jobExists) {
                                System.out.println("Job not found!");
                                continue;
                            }

                            System.out.printf("Your Average: %.2f%%%n", average);
                            System.out.println("Required Average: " + minimum + "%");

                            if (average < minimum) {
                                System.out.println("Not Eligible for this Job!");
                                continue;
                            }

                            String duplicateSQL =
                                    "SELECT application_id FROM job_applications " +
                                            "WHERE student_id = ? AND job_id = ?";

                            boolean alreadyApplied = false;

                            try (PreparedStatement ps = con.prepareStatement(duplicateSQL)) {
                                ps.setInt(1, studentId);
                                ps.setInt(2, jobId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    alreadyApplied = rs.next();
                                }
                            }

                            if (alreadyApplied) {
                                System.out.println("Already applied for this job!");
                                continue;
                            }

                            String insertSQL =
                                    "INSERT INTO job_applications " +
                                            "(student_id, job_id, application_status) " +
                                            "VALUES (?, ?, 'PENDING')";

                            try (PreparedStatement ps = con.prepareStatement(
                                    insertSQL, Statement.RETURN_GENERATED_KEYS)) {

                                ps.setInt(1, studentId);
                                ps.setInt(2, jobId);
                                ps.executeUpdate();

                                try (ResultSet rs = ps.getGeneratedKeys()) {
                                    if (rs.next()) {
                                        System.out.println("Application Submitted Successfully!");
                                        System.out.println("Application ID: " + rs.getInt(1));
                                        System.out.println("Status: PENDING");
                                    }
                                }

                            } catch (SQLIntegrityConstraintViolationException e) {
                                System.out.println("Duplicate application is not allowed!");
                            }
                        }

                        // VIEW MY APPLICATIONS
                        else if (studentChoice == 4) {

                            String sql =
                                    "SELECT a.application_id, j.company_name, j.job_title, " +
                                            "a.application_status FROM job_applications a " +
                                            "JOIN jobs j ON a.job_id = j.job_id " +
                                            "WHERE a.student_id = ? ORDER BY a.application_id";

                            try (PreparedStatement ps = con.prepareStatement(sql)) {
                                ps.setInt(1, studentId);

                                try (ResultSet rs = ps.executeQuery()) {
                                    boolean found = false;

                                    System.out.println("\n===== MY APPLICATIONS =====");

                                    while (rs.next()) {
                                        found = true;
                                        System.out.println("-------------------------");
                                        System.out.println("Application ID: " +
                                                rs.getInt("application_id"));
                                        System.out.println("Company: " +
                                                rs.getString("company_name"));
                                        System.out.println("Job Title: " +
                                                rs.getString("job_title"));
                                        System.out.println("Status: " +
                                                rs.getString("application_status"));
                                    }

                                    if (!found) {
                                        System.out.println("No applications found.");
                                    }
                                }
                            }
                        }

                        else if (studentChoice == 0) {
                            studentRunning = false;
                        }

                        else {
                            System.out.println("Invalid student choice.");
                        }
                    }
                }

                else if (choice == 0) {
                    System.out.println("Thank you for using CPMS!");
                    running = false;
                }

                else {
                    System.out.println("Invalid choice!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
        }

        sc.close();
    }
}
