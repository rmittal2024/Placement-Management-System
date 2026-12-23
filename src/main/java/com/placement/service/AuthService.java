package com.placement.service;

import com.placement.dao.UserDAO;
import com.placement.dao.UserDAOImpl;
import com.placement.exception.AppException;
import com.placement.exception.AuthException;
import com.placement.model.Recruiter;
import com.placement.model.Student;
import com.placement.model.User;
import com.placement.util.PasswordUtil;
import java.sql.SQLException;

public class AuthService {
    private final UserDAO userDAO = new UserDAOImpl();

    public void register(User user, String rawPassword) throws AppException {
        if (user.getName() == null || user.getName().trim().isEmpty())
            throw new AppException("Name is required.");
        if (user.getEmail() == null || !user.getEmail().contains("@"))
            throw new AppException("Enter a valid email.");
        if (rawPassword == null || rawPassword.length() < 6)
            throw new AppException("Password must be at least 6 characters.");
        if (user instanceof Student) {
            Student s = (Student) user;
            if (s.getCgpa() < 0 || s.getCgpa() > 10) throw new AppException("CGPA must be between 0 and 10.");
            if (s.getBranch() == null || s.getBranch().trim().isEmpty()) throw new AppException("Branch is required.");
        }
        if (user instanceof Recruiter) {
            String c = ((Recruiter) user).getCompanyName();
            if (c == null || c.trim().isEmpty()) throw new AppException("Company name is required.");
        }
        try {
            if (userDAO.findByEmail(user.getEmail()) != null)
                throw new AppException("This email is already registered.");
            user.setPasswordHash(PasswordUtil.hash(rawPassword));
            userDAO.save(user);
        } catch (SQLException e) {
            throw new AppException("Database error while registering.", e);
        }
    }

    public User login(String email, String rawPassword) throws AppException {
        try {
            User u = userDAO.findByEmail(email);
            if (u == null || !u.getPasswordHash().equals(PasswordUtil.hash(rawPassword)))
                throw new AuthException("Invalid email or password.");
            if (!u.isApproved())
                throw new AuthException("Your account is waiting for admin approval.");
            return u;
        } catch (SQLException e) {
            throw new AppException("Database error while logging in.", e);
        }
    }
}
