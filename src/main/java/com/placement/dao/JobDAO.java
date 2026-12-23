package com.placement.dao;

import com.placement.model.Job;
import java.sql.SQLException;
import java.util.List;

public interface JobDAO {
    void save(Job job) throws SQLException;
    Job findById(int id) throws SQLException;
    List<Job> findOpenJobs() throws SQLException;
    List<Job> findByRecruiter(int recruiterId) throws SQLException;
    void close(int jobId) throws SQLException;
}
