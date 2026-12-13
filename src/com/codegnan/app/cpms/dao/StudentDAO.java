package com.codegnan.app.cpms.dao;

import com.codegnan.app.cpms.model.Student;
import com.codegnan.app.cpms.util.DBConnection;
import java.sql.*;
import java.util.*;

public class StudentDAO {

    public int registerStudent(Student student) throws SQLException {
        String studentSQL = "INSERT INTO students(student_name, department) VALUES (?, ?)";
        String marksSQL = "INSERT INTO student_semester_marks(student_id, semester_no, percentage) VALUES (?, ?, ?)";
        String skillsSQL = "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int studentId;
                try (PreparedStatement ps = con.prepareStatement(studentSQL, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, student.getName());
                    ps.setString(2, student.getDepartment());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Student ID not generated.");
                        studentId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(marksSQL)) {
                    int[] marks = student.getMarks();
                    for (int i = 0; i < 6; i++) {
                        ps.setInt(1, studentId);
                        ps.setInt(2, i + 1);
                        ps.setInt(3, marks[i]);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                try (PreparedStatement ps = con.prepareStatement(skillsSQL)) {
                    for (String skill : student.getSkills()) {
                        ps.setInt(1, studentId);
                        ps.setString(2, skill);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                con.commit();
                return studentId;
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean studentExists(int studentId) throws SQLException {
        String sql = "SELECT student_id FROM students WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.student_name, s.department, AVG(m.percentage) AS average_percentage " +
                "FROM students s JOIN student_semester_marks m ON s.student_id = m.student_id " +
                "GROUP BY s.student_id, s.student_name, s.department ORDER BY s.student_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("department"),
                        rs.getDouble("average_percentage")
                ));
            }
        }
        return list;
    }

    public void printStudentProfile(int studentId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT student_name, department FROM students WHERE student_id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("\n===== MY PROFILE =====");
                        System.out.println("Student ID: " + studentId);
                        System.out.println("Name: " + rs.getString("student_name"));
                        System.out.println("Department: " + rs.getString("department"));
                    }
                }
            }

            String marksSQL = "SELECT semester_no, percentage FROM student_semester_marks WHERE student_id = ? ORDER BY semester_no";
            try (PreparedStatement ps = con.prepareStatement(marksSQL)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    double total = 0;
                    int count = 0;
                    System.out.println("\nSemester Marks:");
                    while (rs.next()) {
                        System.out.println("Semester " + rs.getInt("semester_no") + ": " + rs.getInt("percentage") + "%");
                        total += rs.getDouble("percentage");
                        count++;
                    }
                    if (count == 6) {
                        System.out.printf("Average: %.2f%%%n", total / count);
                    }
                }
            }

            String skillsSQL = "SELECT skill_name FROM student_skills WHERE student_id = ?";
            try (PreparedStatement ps = con.prepareStatement(skillsSQL)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("\nMy Skills:");
                    boolean found = false;
                    while (rs.next()) {
                        found = true;
                        System.out.println("- " + rs.getString("skill_name"));
                    }
                    if (!found) System.out.println("No skills found.");
                }
            }
        }
    }

    public double[] getStudentAverageAndCount(int studentId) throws SQLException {
        String sql = "SELECT AVG(percentage) AS avg_marks, COUNT(*) AS mark_count FROM student_semester_marks WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new double[]{rs.getDouble("avg_marks"), rs.getInt("mark_count")};
                }
            }
        }
        return new double[]{0, 0};
    }
}