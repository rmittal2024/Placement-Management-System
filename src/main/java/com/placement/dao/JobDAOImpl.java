package com.placement.dao;

import com.placement.model.Job;
import com.placement.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JobDAOImpl implements JobDAO {

    private static final String BASE =
        "SELECT j.*, c.company_name FROM jobs j JOIN companies c ON c.user_id = j.recruiter_id ";

    @Override
    public void save(Job j) throws SQLException {
        String sql = "INSERT INTO jobs(recruiter_id, title, description, location, package_lpa, min_cgpa, allowed_branches) " +
                     "VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, j.getRecruiterId());
            ps.setString(2, j.getTitle());
            ps.setString(3, j.getDescription());
            ps.setString(4, j.getLocation());
            ps.setDouble(5, j.getPackageLpa());
            ps.setDouble(6, j.getMinCgpa());
            ps.setString(7, j.getAllowedBranches());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) j.setId(keys.getInt(1));
            }
        }
    }

    @Override
    public Job findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(BASE + "WHERE j.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public List<Job> findOpenJobs() throws SQLException {
        return query(BASE + "WHERE j.status = 'OPEN' ORDER BY j.id DESC", -1);
    }

    @Override
    public List<Job> findByRecruiter(int recruiterId) throws SQLException {
        return query(BASE + "WHERE j.recruiter_id = ? ORDER BY j.id DESC", recruiterId);
    }

    @Override
    public void close(int jobId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE jobs SET status = 'CLOSED' WHERE id = ?")) {
            ps.setInt(1, jobId);
            ps.executeUpdate();
        }
    }

    private List<Job> query(String sql, int param) throws SQLException {
        List<Job> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param >= 0) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Job map(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setId(rs.getInt("id"));
        j.setRecruiterId(rs.getInt("recruiter_id"));
        j.setTitle(rs.getString("title"));
        j.setDescription(rs.getString("description"));
        j.setLocation(rs.getString("location"));
        j.setPackageLpa(rs.getDouble("package_lpa"));
        j.setMinCgpa(rs.getDouble("min_cgpa"));
        j.setAllowedBranches(rs.getString("allowed_branches"));
        j.setStatus(rs.getString("status"));
        j.setApplicantCount(rs.getInt("applicant_count"));
        j.setCompanyName(rs.getString("company_name"));
        return j;
    }
}
