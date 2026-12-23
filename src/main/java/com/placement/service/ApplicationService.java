package com.placement.service;

import com.placement.dao.ApplicationDAO;
import com.placement.dao.ApplicationDAOImpl;
import com.placement.dao.JobDAO;
import com.placement.dao.JobDAOImpl;
import com.placement.exception.AppException;
import com.placement.exception.DuplicateApplicationException;
import com.placement.exception.NotEligibleException;
import com.placement.model.Application;
import com.placement.model.ApplicationStatus;
import com.placement.model.Job;
import com.placement.model.Student;
import java.sql.SQLException;
import java.util.List;

public class ApplicationService {
    private final ApplicationDAO appDAO = new ApplicationDAOImpl();
    private final JobDAO jobDAO = new JobDAOImpl();
    private final JobService jobService = new JobService();


    public void apply(Student student, int jobId) throws AppException {
        try {
            Job job = jobDAO.findById(jobId);
            if (job == null || !job.isOpen())
                throw new AppException("This job is not available.");
            if (appDAO.exists(student.getId(), jobId))
                throw new DuplicateApplicationException("You have already applied to this job.");
            if (student.getCgpa() < job.getMinCgpa())
                throw new NotEligibleException("Your CGPA (" + student.getCgpa() +
                        ") is below the required " + job.getMinCgpa() + ".");
            if (!job.isBranchAllowed(student.getBranch()))
                throw new NotEligibleException("Your branch (" + student.getBranch() +
                        ") is not eligible. Allowed: " + job.getAllowedBranches());
            Application a = new Application();
            a.setStudentId(student.getId());
            a.setJobId(jobId);
            appDAO.apply(a);
        } catch (SQLException e) {
            throw new AppException("Could not submit application.", e);
        }
    }

    public List<Application> getByStudent(int studentId) throws AppException {
        try { return appDAO.findByStudent(studentId); }
        catch (SQLException e) { throw new AppException("Could not load applications.", e); }
    }

    public List<Application> getApplicants(int jobId) throws AppException {
        try { return appDAO.findByJob(jobId); }
        catch (SQLException e) { throw new AppException("Could not load applicants.", e); }
    }

    public void updateStatus(int appId, int jobId, ApplicationStatus status, int recruiterId) throws AppException {
        jobService.getOwnedJob(jobId, recruiterId); 
        try { appDAO.updateStatus(appId, jobId, status); }
        catch (SQLException e) { throw new AppException("Could not update status.", e); }
    }
}
