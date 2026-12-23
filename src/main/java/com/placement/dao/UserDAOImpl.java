package com.placement.dao;

import com.placement.model.*;
import com.placement.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO {

    private static final String BASE =
        "SELECT u.id, u.name, u.email, u.password_hash, u.role, u.approved, " +
        "s.branch, s.cgpa, s.skills, c.company_name, c.description " +
        "FROM users u " +
        "LEFT JOIN students s ON s.user_id = u.id " +
        "LEFT JOIN companies c ON c.user_id = u.id ";

    @Override
    public void save(User user) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String sql = "INSERT INTO users(name, email, password_hash, role, approved) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, user.getName());
                    ps.setString(2, user.getEmail());
                    ps.setString(3, user.getPasswordHash());
                    ps.setString(4, user.getRole());
                    ps.setBoolean(5, user.isApproved());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        user.setId(keys.getInt(1));
                    }
                }
                if (user instanceof Student) {
                    Student s = (Student) user;
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO students(user_id, branch, cgpa, skills) VALUES (?,?,?,?)")) {
                        ps.setInt(1, s.getId());
                        ps.setString(2, s.getBranch());
                        ps.setDouble(3, s.getCgpa());
                        ps.setString(4, s.getSkills());
                        ps.executeUpdate();
                    }
                } else if (user instanceof Recruiter) {
                    Recruiter r = (Recruiter) user;
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO companies(user_id, company_name, description) VALUES (?,?,?)")) {
                        ps.setInt(1, r.getId());
                        ps.setString(2, r.getCompanyName());
                        ps.setString(3, r.getDescription());
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public User findByEmail(String email) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(BASE + "WHERE u.email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(BASE + "ORDER BY u.id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public void setApproved(int userId, boolean approved) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET approved = ? WHERE id = ?")) {
            ps.setBoolean(1, approved);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u;
        switch (rs.getString("role")) {
            case "STUDENT":
                Student s = new Student();
                s.setBranch(rs.getString("branch"));
                s.setCgpa(rs.getDouble("cgpa"));
                s.setSkills(rs.getString("skills"));
                u = s;
                break;
            case "RECRUITER":
                Recruiter r = new Recruiter();
                r.setCompanyName(rs.getString("company_name"));
                r.setDescription(rs.getString("description"));
                u = r;
                break;
            default:
                u = new Admin();
        }
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setApproved(rs.getBoolean("approved"));
        return u;
    }
}
