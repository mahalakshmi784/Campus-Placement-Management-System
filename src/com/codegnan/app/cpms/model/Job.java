package com.codegnan.app.cpms.model;

public class Job {
    private int jobId;
    private String companyName;
    private String jobTitle;
    private double minPercentage;

    public Job(String companyName, String jobTitle, double minPercentage) {
        this.companyName = companyName;
        this.jobTitle = jobTitle;
        this.minPercentage = minPercentage;
    }

    public Job(int jobId, String companyName, String jobTitle, double minPercentage) {
        this.jobId = jobId;
        this.companyName = companyName;
        this.jobTitle = jobTitle;
        this.minPercentage = minPercentage;
    }

    public int getJobId() { return jobId; }
    public String getCompanyName() { return companyName; }
    public String getJobTitle() { return jobTitle; }
    public double getMinPercentage() { return minPercentage; }
}