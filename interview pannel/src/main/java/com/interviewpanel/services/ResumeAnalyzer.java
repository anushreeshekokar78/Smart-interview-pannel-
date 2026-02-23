package com.interviewpanel.services;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import com.interviewpanel.models.AnalysisResult;

public class ResumeAnalyzer {
    private static final Path STORAGE_DIR = Paths.get(System.getProperty("user.home"), "interview-panel-resumes");
    private static final Map<String, List<String>> KEYWORD_MAP = loadKeywords();

    static {
        try {
            Files.createDirectories(STORAGE_DIR);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create storage directory", e);
        }
    }

    public static void storeResume(File file) throws IOException {
        Path dest = STORAGE_DIR.resolve(file.getName());
        Files.copy(file.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
    }

    public static List<String> getAllResumes() {
        try {
            return Files.list(STORAGE_DIR)
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public static AnalysisResult analyzeResume(File file) throws IOException {
        String text = extractText(file).toLowerCase();
        Map<String, Integer> categoryCounts = new HashMap<>();
        Map<String, List<String>> matchedKeywords = new HashMap<>();

        for (Map.Entry<String, List<String>> entry : KEYWORD_MAP.entrySet()) {
            List<String> foundKeywords = entry.getValue().stream()
                    .filter(keyword -> text.contains(keyword.toLowerCase()))
                    .collect(Collectors.toList());
            
            categoryCounts.put(entry.getKey(), foundKeywords.size());
            matchedKeywords.put(entry.getKey(), foundKeywords);
        }

        return new AnalysisResult(
            file.getName(),
            Collections.unmodifiableMap(categoryCounts),
            Collections.unmodifiableMap(matchedKeywords)
        );
    }

    // Add this method to fix the error
    public static Map<String, List<String>> getCategories() {
        return Collections.unmodifiableMap(KEYWORD_MAP);
    }

    private static String extractText(File file) throws IOException {
        String fileName = file.getName().toLowerCase();
        
        if (fileName.endsWith(".pdf")) {
            try (PDDocument doc = PDDocument.load(file)) {
                if (doc.isEncrypted()) {
                    throw new IOException("Encrypted PDFs are not supported");
                }
                return new PDFTextStripper().getText(doc);
            }
        } else if (fileName.endsWith(".docx")) {
            try (FileInputStream fis = new FileInputStream(file);
                 XWPFDocument doc = new XWPFDocument(fis)) {
                return new XWPFWordExtractor(doc).getText();
            }
        } else if (fileName.endsWith(".txt")) {
            return new String(Files.readAllBytes(file.toPath()));
        }
        throw new IOException("Unsupported file format: " + file.getName());
    }

    private static Map<String, List<String>> loadKeywords() {
        Map<String, List<String>> map = new HashMap<>();
        String[] categories = {"ai_ml", "cybersecurity", "data_science", "software_dev"};

        for (String category : categories) {
            String resourcePath = "/keywords/" + category + ".txt";
            try (InputStream is = ResumeAnalyzer.class.getResourceAsStream(resourcePath)) {
                if (is == null) {
                    throw new FileNotFoundException("Keyword file not found: " + resourcePath);
                }
                
                List<String> keywords = new BufferedReader(new InputStreamReader(is))
                    .lines()
                    .filter(line -> !line.trim().isEmpty())
                    .collect(Collectors.toList());
                
                map.put(category.replace("_", " "), keywords);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load keywords: " + e.getMessage(), e);
            }
        }
        return map;
    }
}