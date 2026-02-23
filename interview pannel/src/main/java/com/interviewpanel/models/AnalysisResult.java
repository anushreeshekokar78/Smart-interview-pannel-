package com.interviewpanel.models;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalysisResult {
    public final String fileName;
    public final Map<String, Integer> categoryCounts;
    public final Map<String, List<String>> matchedKeywords;
    public final String dominantCategory;
    public final String grade;
    public final int totalMatches;

    public AnalysisResult(String fileName,
                         Map<String, Integer> categoryCounts,
                         Map<String, List<String>> matchedKeywords) {
        this.fileName = fileName;
        this.categoryCounts = Map.copyOf(categoryCounts);
        this.matchedKeywords = Map.copyOf(matchedKeywords);
        this.dominantCategory = determineDominantCategory(categoryCounts);
        this.totalMatches = calculateTotalMatches();
        this.grade = calculateGrade();
    }

    private String determineDominantCategory(Map<String, Integer> matches) {
        return matches.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("uncategorized");
    }

    private int calculateTotalMatches() {
        return categoryCounts.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private String calculateGrade() {
        if (totalMatches >= 15) return "A+";
        if (totalMatches >= 12) return "A";
        if (totalMatches >= 9) return "B+";
        if (totalMatches >= 6) return "B";
        if (totalMatches >= 3) return "C+";
        return "C";
    }

    // Helper method for formatted output
    public String getFormattedResults() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n══════════════════════════════════════════════════\n");
        sb.append("               RESUME ANALYSIS REPORT\n");
        sb.append("══════════════════════════════════════════════════\n");
        sb.append(String.format("▐ %-46s ▐\n", fileName));
        sb.append(String.format("▐ %-20s: %-4s %19s ▐\n", "Dominant Category", dominantCategory.toUpperCase(), ""));
        sb.append(String.format("▐ %-20s: %-4s %19s ▐\n", "Overall Grade", grade, ""));
        sb.append(String.format("▐ %-20s: %2d %23s ▐\n", "Total Matches", totalMatches, ""));
        sb.append("══════════════════════════════════════════════════\n");
        
        categoryCounts.forEach((category, count) -> {
            String formattedCategory = category.toUpperCase();
            sb.append(String.format("\n█ %-20s: %2d match%s", formattedCategory, count, count != 1 ? "es" : ""));
            sb.append("\n   ──────────────────────────────────────────");
            
            List<String> keywords = matchedKeywords.get(category);
            if (!keywords.isEmpty()) {
                sb.append("\n   ");
                sb.append(keywords.stream()
                        .collect(Collectors.joining("\n   ")));
            } else {
                sb.append("\n   No matching keywords found");
            }
            sb.append("\n");
        });
        
        sb.append("\n══════════════════════════════════════════════════\n");
        return sb.toString();
    }

    // Getters
    public String getFileName() { return fileName; }
    public Map<String, Integer> getCategoryCounts() { return categoryCounts; }
    public Map<String, List<String>> getMatchedKeywords() { return matchedKeywords; }
    public String getDominantCategory() { return dominantCategory; }
    public String getGrade() { return grade; }
    public int getTotalMatches() { return totalMatches; }
}
