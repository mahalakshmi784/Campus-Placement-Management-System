package com.codegnan.app.cpms.dao;

import com.codegnan.app.cpms.model.Job;
import com.codegnan.app.cpms.util.DBConnection;
import java.sql.*;
import java.util.*;

public class JobDAO {

    public int addJob(Job job) throws SQLException {
        String sql = "INSERT INTO jobs(company_name, job_title, min_percentage) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, job.getCompanyName());
            ps.setString(2, job.getJobTitle());
            ps.setDouble(3, job.getMinPercentage());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public List<Job> getAllJobs() throws SQLException {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs ORDER BY job_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jobs.add(new Job(
                        rs.getInt("job_id"),
                        rs.getString("company_name"),
                        rs.getString("job_title"),
                        rs.getDouble("min_percentage")
                ));
            }
        }
        return jobs;
    }

    public Double getJobMinPercentage(int jobId) throws SQLException {
        String sql = "SELECT min_percentage FROM jobs WHERE job_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("min_percentage");
            }
        }
        return null;
    }
}