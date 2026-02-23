package com.interviewpanel.views;

import com.interviewpanel.controllers.ResumeController;
import com.interviewpanel.models.AnalysisResult;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class DashboardUI extends JFrame {
    private DefaultListModel<String> resumeListModel;
    private JList<String> resumeList;
    private JTextArea resultArea;
    private JLabel statusLabel;

    public DashboardUI() {
        initializeUI();
        setupComponents();
        initializeResumeStorage();
    }

    private void initializeUI() {
        setupLookAndFeel();
        setTitle("Interview Panel - Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException e) {
            JOptionPane.showMessageDialog(this, "Failed to initialize FlatLaf", "UI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupComponents() {
        createMenuBar();
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File Menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem addResumeItem = new JMenuItem("Add Resumes");
        JMenuItem exitItem = new JMenuItem("Exit");
        addResumeItem.addActionListener(this::handleFileAdd);
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(addResumeItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Analysis Menu
        JMenu analysisMenu = new JMenu("Analysis");
        JMenuItem analyzeOneItem = new JMenuItem("Analyze Selected");
        JMenuItem analyzeAllItem = new JMenuItem("Analyze All");
        JMenuItem viewCategoriesItem = new JMenuItem("View Categories");
        analyzeOneItem.addActionListener(this::handleAnalysisSelected);
        analyzeAllItem.addActionListener(this::handleAnalysisAll);
        viewCategoriesItem.addActionListener(this::handleViewCategories);
        analysisMenu.add(analyzeOneItem);
        analysisMenu.add(analyzeAllItem);
        analysisMenu.addSeparator();
        analysisMenu.add(viewCategoriesItem);

        menuBar.add(fileMenu);
        menuBar.add(analysisMenu);
        setJMenuBar(menuBar);
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Resume List Panel
        JPanel listPanel = createListPanel();
        mainPanel.add(listPanel, BorderLayout.WEST);

        // Result Display Panel
        mainPanel.add(createResultPanel(), BorderLayout.CENTER);

        // Status Bar and Buttons
        mainPanel.add(createButtonPanel(), BorderLayout.NORTH);
        mainPanel.add(createStatusBar(), BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createListPanel() {
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("Stored Resumes"));
        
        resumeListModel = new DefaultListModel<>();
        resumeList = new JList<>(resumeListModel);
        resumeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane listScrollPane = new JScrollPane(resumeList);
        listPanel.add(listScrollPane, BorderLayout.CENTER);
        return listPanel;
    }

    private JPanel createResultPanel() {
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Analysis Results"));
        
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        return resultPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.add(createStyledButton("Add Resumes", this::handleFileAdd));
        buttonPanel.add(createStyledButton("Analyze Selected", this::handleAnalysisSelected));
        buttonPanel.add(createStyledButton("Analyze All", this::handleAnalysisAll));
        buttonPanel.add(createStyledButton("View Categories", this::handleViewCategories));
        return buttonPanel;
    }

    private JLabel createStatusBar() {
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        return statusLabel;
    }

    private JButton createStyledButton(String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 30));
        return button;
    }

    private void initializeResumeStorage() {
        try {
            Path storagePath = Paths.get(System.getProperty("user.home"), "interview-panel-resumes");
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
            }
            updateResumeList();
        } catch (IOException e) {
            showError("Storage initialization failed: " + e.getMessage());
        }
    }

    private void updateResumeList() {
        SwingUtilities.invokeLater(() -> {
            resumeListModel.clear();
            List<String> resumes = ResumeController.getAllResumes();
            resumes.forEach(resumeListModel::addElement);
            statusLabel.setText("Loaded " + resumes.size() + " resumes");
        });
    }

    private void handleFileAdd(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Resume Files", "pdf", "docx", "txt"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            processSelectedFiles(fileChooser.getSelectedFiles());
        }
    }

    private void processSelectedFiles(File[] files) {
        int[] successCount = {0};
        for (File file : files) {
            try {
                ResumeController.uploadResume(file);
                successCount[0]++;
            } catch (IOException ex) {
                showError("Upload failed: " + file.getName() + " - " + ex.getMessage());
            }
        }
        updateResumeList();
        statusLabel.setText("Added " + successCount[0] + "/" + files.length + " files");
    }

    private void handleAnalysisSelected(ActionEvent e) {
        String selected = resumeList.getSelectedValue();
        if (selected == null) {
            showWarning("No resume selected");
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                setUIEnabled(false);
                try {
                    AnalysisResult result = ResumeController.analyzeResume(selected);
                    displayAnalysisResult(result);
                } catch (IOException ex) {
                    showError("Analysis failed: " + ex.getMessage());
                }
                return null;
            }

            @Override
            protected void done() {
                setUIEnabled(true);
            }
        }.execute();
    }

    private void handleAnalysisAll(ActionEvent e) {
        if (resumeListModel.isEmpty()) {
            showWarning("No resumes to analyze");
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                setUIEnabled(false);
                statusLabel.setText("Analyzing " + resumeListModel.size() + " resumes...");
                
                StringBuilder batchResults = new StringBuilder();
                Map<String, Integer> categoryCounts = new HashMap<>();
                
                for (int i = 0; i < resumeListModel.size(); i++) {
                    final int progress = i;
                    SwingUtilities.invokeLater(() -> 
                        statusLabel.setText("Processing " + (progress + 1) + "/" + resumeListModel.size()));
                    
                    String resumeName = resumeListModel.get(i);
                    try {
                        AnalysisResult result = ResumeController.analyzeResume(resumeName);
                        appendResult(batchResults, result);
                        categoryCounts.merge(result.dominantCategory, 1, Integer::sum);
                    } catch (IOException ex) {
                        batchResults.append("Error: ").append(resumeName).append(" - ").append(ex.getMessage()).append("\n");
                    }
                }
                
                appendSummary(batchResults, categoryCounts);
                SwingUtilities.invokeLater(() -> {
                    resultArea.setText(batchResults.toString());
                    statusLabel.setText("Analysis completed");
                });
                return null;
            }

            @Override
            protected void done() {
                setUIEnabled(true);
            }
        }.execute();
    }

    private void appendResult(StringBuilder builder, AnalysisResult result) {
        builder.append(result.fileName).append("\n")
               .append("Dominant Category: ").append(result.dominantCategory).append("\n")
               .append("Total Matches: ").append(result.categoryCounts.values().stream().mapToInt(Integer::intValue).sum()).append("\n");
        
        result.categoryCounts.forEach((cat, count) -> 
            builder.append(String.format("  %-15s: %d\n", cat, count)));
        
        builder.append("\n");
    }

    private void appendSummary(StringBuilder builder, Map<String, Integer> categories) {
        builder.append("\nSummary:\n").append("-".repeat(50)).append("\n");
        categories.forEach((cat, count) -> 
            builder.append(String.format("%-20s: %d resumes\n", cat, count)));
    }

    private void handleViewCategories(ActionEvent e) {
        Map<String, List<String>> categories = ResumeController.getCategories();
        StringBuilder sb = new StringBuilder("Available Categories\n").append("=".repeat(50)).append("\n\n");
        
        categories.forEach((category, keywords) -> {
            sb.append(category).append(":\n").append("-".repeat(category.length())).append("\n");
            int col = 0;
            for (String keyword : keywords) {
                sb.append(String.format("%-20s", keyword));
                if (++col % 4 == 0) sb.append("\n");
            }
            sb.append("\n\n");
        });
        
        resultArea.setText(sb.toString());
        statusLabel.setText("Displaying categories");
    }

    private void displayAnalysisResult(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analysis Report: ").append(result.fileName).append("\n")
          .append("=".repeat(50)).append("\n\n")
          .append("Dominant Category: ").append(result.dominantCategory).append("\n")
          .append("Total Matches: ").append(result.categoryCounts.values().stream().mapToInt(Integer::intValue).sum()).append("\n\n")
          .append("Detailed Breakdown:\n");
        
        result.categoryCounts.forEach((category, count) -> {
            sb.append("\n").append(category).append(" (").append(count).append(" matches):\n");
            List<String> keywords = result.matchedKeywords.get(category);
            sb.append(keywords.isEmpty() ? "No matches" : String.join(", ", keywords)).append("\n");
        });
        
        resultArea.setText(sb.toString());
        statusLabel.setText("Analysis complete");
    }

    private void setUIEnabled(boolean enabled) {
        SwingUtilities.invokeLater(() -> {
            getJMenuBar().setEnabled(enabled);
            resumeList.setEnabled(enabled);
            for (Component comp : getContentPane().getComponents()) {
                comp.setEnabled(enabled);
            }
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Error: " + message);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
        statusLabel.setText("Warning: " + message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new DashboardUI().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Failed to initialize application: " + e.getMessage(), 
                    "Fatal Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}