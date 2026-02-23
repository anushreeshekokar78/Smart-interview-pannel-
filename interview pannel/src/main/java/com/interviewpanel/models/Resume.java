package com.interviewpanel.models;

public class Resume {
    private String fileName;
    private String filePath;
    private String analysisResult;

    public Resume(String fileName, String filePath) {
        this.fileName = fileName;
        this.filePath = filePath;
    }

    // Getters and setters
    public String getFileName() { return fileName; }
    public String getFilePath() { return filePath; }
    public String getAnalysisResult() { return analysisResult; }
    public void setAnalysisResult(String result) { this.analysisResult = result; }
}