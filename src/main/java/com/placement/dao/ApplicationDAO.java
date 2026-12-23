package com.placement.dao;

import com.placement.model.Application;
import com.placement.model.ApplicationStatus;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ApplicationDAO {
    void apply(Application application) throws SQLException;
    boolean exists(int studentId, int jobId) throws SQLException;
    List<Application> findByStudent(int studentId) throws SQLException;
    List<Application> findByJob(int jobId) throws SQLException;
    void updateStatus(int applicationId, int jobId, ApplicationStatus status) throws SQLException;
    Map<String, Integer> countByStatus() throws SQLException;
    Map<String, Integer> placedByBranch() throws SQLException;
    int countPlacedStudents() throws SQLException;
}
