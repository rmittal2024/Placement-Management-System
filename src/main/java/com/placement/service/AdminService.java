package com.placement.service;

import com.placement.dao.ApplicationDAO;
import com.placement.dao.ApplicationDAOImpl;
import com.placement.dao.UserDAO;
import com.placement.dao.UserDAOImpl;
import com.placement.exception.AppException;
import com.placement.model.Recruiter;
import com.placement.model.Student;
import com.placement.model.User;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminService {
    private final UserDAO userDAO = new UserDAOImpl();
    private final ApplicationDAO appDAO = new ApplicationDAOImpl();
    private final JobService jobService = new JobService();

    public List<User> getAllUsers() throws AppException {
        try { return userDAO.findAll(); }
        catch (SQLException e) { throw new AppException("Could not load users.", e); }
    }

    public void setApproval(int userId, boolean approved) throws AppException {
        try { userDAO.setApproved(userId, approved); }
        catch (SQLException e) { throw new AppException("Could not update user.", e); }
    }


    public Map<String, Integer> getSummary(List<User> users) throws AppException {
        int students = 0, recruiters = 0;
        for (User u : users) {
            if (u instanceof Student) students++;
            else if (u instanceof Recruiter) recruiters++;
        }
        try {
            int applications = 0;
            for (int n : appDAO.countByStatus().values()) applications += n;
            Map<String, Integer> m = new LinkedHashMap<>();
            m.put("Students", students);
            m.put("Companies", recruiters);
            m.put("Open Jobs", jobService.countOpenJobs());
            m.put("Applications", applications);
            m.put("Students Placed", appDAO.countPlacedStudents());
            return m;
        } catch (SQLException e) { throw new AppException("Could not load statistics.", e); }
    }

    public double placementPercentage(Map<String, Integer> summary) {
        int total = summary.get("Students");
        return total == 0 ? 0 : summary.get("Students Placed") * 100.0 / total;
    }

    public Map<String, Integer> statusStats() throws AppException {
        try { return appDAO.countByStatus(); }
        catch (SQLException e) { throw new AppException("Could not load statistics.", e); }
    }

    public Map<String, Integer> branchPlacements() throws AppException {
        try { return appDAO.placedByBranch(); }
        catch (SQLException e) { throw new AppException("Could not load statistics.", e); }
    }
}
