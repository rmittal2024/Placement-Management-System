package com.placement.dao;

import com.placement.model.Application;
import com.placement.model.ApplicationStatus;
import com.placement.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ApplicationDAOImpl implements ApplicationDAO {

    @Override
    public void apply(Application a) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO applications(student_id, job_id) VALUES (?,?)")) {
                    ps.setInt(1, a.getStudentId());
                    ps.setInt(2, a.getJobId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE jobs SET applicant_count = applicant_count + 1 WHERE id = ?")) {
                    ps.setInt(1, a.getJobId());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean exists(int studentId, int jobId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT 1 FROM applications WHERE student_id = ? AND job_id = ?")) {
            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public List<Application> findByStudent(int studentId) throws SQLException {
        String sql = "SELECT a.id, a.student_id, a.job_id, a.status, a.applied_on, j.title, c.company_name " +
                     "FROM applications a JOIN jobs j ON j.id = a.job_id " +
                     "JOIN companies c ON c.user_id = j.recruiter_id " +
                     "WHERE a.student_id = ? ORDER BY a.applied_on DESC";
        List<Application> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application a = base(rs);
                    a.setJobTitle(rs.getString("title"));
                    a.setCompanyName(rs.getString("company_name"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    @Override
    public List<Application> findByJob(int jobId) throws SQLException {
        String sql = "SELECT a.id, a.student_id, a.job_id, a.status, a.applied_on, u.name, s.branch, s.cgpa " +
                     "FROM applications a JOIN students s ON s.user_id = a.student_id " +
                     "JOIN users u ON u.id = s.user_id " +
                     "WHERE a.job_id = ? ORDER BY s.cgpa DESC";
        List<Application> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Application a = base(rs);
                    a.setStudentName(rs.getString("name"));
                    a.setStudentBranch(rs.getString("branch"));
                    a.setStudentCgpa(rs.getDouble("cgpa"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    @Override
    public void updateStatus(int applicationId, int jobId, ApplicationStatus status) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE applications SET status = ? WHERE id = ? AND job_id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, applicationId);
            ps.setInt(3, jobId);
            ps.executeUpdate();
        }
    }

    @Override
    public Map<String, Integer> countByStatus() throws SQLException {
        return groupCount("SELECT status, COUNT(*) FROM applications GROUP BY status");
    }

    @Override
    public Map<String, Integer> placedByBranch() throws SQLException {
        return groupCount("SELECT s.branch, COUNT(DISTINCT a.student_id) FROM applications a " +
                          "JOIN students s ON s.user_id = a.student_id " +
                          "WHERE a.status = 'SELECTED' GROUP BY s.branch");
    }

    @Override
    public int countPlacedStudents() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(DISTINCT student_id) FROM applications WHERE status = 'SELECTED'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Map<String, Integer> groupCount(String sql) throws SQLException {
        Map<String, Integer> map = new TreeMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
        }
        return map;
    }

    private Application base(ResultSet rs) throws SQLException {
        Application a = new Application();
        a.setId(rs.getInt("id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setJobId(rs.getInt("job_id"));
        a.setStatus(ApplicationStatus.valueOf(rs.getString("status")));
        a.setAppliedOn(rs.getTimestamp("applied_on"));
        return a;
    }
}
