package com.placement.service;

import com.placement.dao.JobDAO;
import com.placement.dao.JobDAOImpl;
import com.placement.exception.AppException;
import com.placement.model.Job;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class JobService {
    private final JobDAO jobDAO = new JobDAOImpl();

    public void post(Job job) throws AppException {
        if (job.getTitle() == null || job.getTitle().trim().isEmpty())
            throw new AppException("Job title is required.");
        if (job.getMinCgpa() < 0 || job.getMinCgpa() > 10)
            throw new AppException("Minimum CGPA must be between 0 and 10.");
        if (job.getAllowedBranches() == null || job.getAllowedBranches().trim().isEmpty())
            job.setAllowedBranches("ALL");
        try {
            jobDAO.save(job);
        } catch (SQLException e) {
            throw new AppException("Could not save job.", e);
        }
    }

    public List<Job> search(String keyword, String sortBy) throws AppException {
        try {
            List<Job> jobs = jobDAO.findOpenJobs();
            if (keyword != null && !keyword.trim().isEmpty()) {
                String k = keyword.trim().toLowerCase();
                Iterator<Job> it = jobs.iterator();
                while (it.hasNext()) {
                    Job j = it.next();
                    boolean match = j.getTitle().toLowerCase().contains(k)
                            || j.getCompanyName().toLowerCase().contains(k)
                            || (j.getLocation() != null && j.getLocation().toLowerCase().contains(k));
                    if (!match) it.remove();
                }
            }
            Comparator<Job> cmp;
            if ("salary".equals(sortBy)) cmp = Comparator.comparingDouble(Job::getPackageLpa).reversed();
            else if ("company".equals(sortBy)) cmp = Comparator.comparing(Job::getCompanyName, String.CASE_INSENSITIVE_ORDER);
            else cmp = Comparator.comparingInt(Job::getId).reversed();
            jobs.sort(cmp);
            return jobs;
        } catch (SQLException e) {
            throw new AppException("Could not load jobs.", e);
        }
    }

    public List<Job> getByRecruiter(int recruiterId) throws AppException {
        try { return jobDAO.findByRecruiter(recruiterId); }
        catch (SQLException e) { throw new AppException("Could not load jobs.", e); }
    }

    public Job getOwnedJob(int jobId, int recruiterId) throws AppException {
        try {
            Job j = jobDAO.findById(jobId);
            if (j == null || j.getRecruiterId() != recruiterId) throw new AppException("Job not found.");
            return j;
        } catch (SQLException e) { throw new AppException("Could not load job.", e); }
    }

    public void close(int jobId, int recruiterId) throws AppException {
        getOwnedJob(jobId, recruiterId);
        try { jobDAO.close(jobId); }
        catch (SQLException e) { throw new AppException("Could not close job.", e); }
    }

    public int countOpenJobs() throws AppException {
        try { return jobDAO.findOpenJobs().size(); }
        catch (SQLException e) { throw new AppException("Could not count jobs.", e); }
    }
}
