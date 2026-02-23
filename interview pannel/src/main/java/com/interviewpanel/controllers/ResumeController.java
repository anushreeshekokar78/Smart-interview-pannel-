package com.interviewpanel.controllers;

import com.interviewpanel.models.AnalysisResult;
import com.interviewpanel.services.ResumeAnalyzer;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ResumeController {
    public static void uploadResume(File file) throws IOException {
        ResumeAnalyzer.storeResume(file);
    }

    public static List<String> getAllResumes() {
        return ResumeAnalyzer.getAllResumes();
    }

    public static AnalysisResult analyzeResume(String fileName) throws IOException {
        File file = new File("resumes/" + fileName);
        return ResumeAnalyzer.analyzeResume(file);
    }

    // Add this missing method
    public static Map<String, List<String>> getCategories() {
        return ResumeAnalyzer.getCategories();
    }
}