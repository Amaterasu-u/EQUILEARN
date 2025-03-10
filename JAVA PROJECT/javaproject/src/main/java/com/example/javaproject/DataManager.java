package com.example.javaproject;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataManager {
    private static DataManager instance;

    private Map<String, String> assignments = new HashMap<>();
    private Map<String, List<File>> examFiles = new HashMap<>();
    private Map<String, LocalDate> assignmentDeadlines = new HashMap<>();

    // New: Store schedule information keyed by grade
    private Map<String, String> schedules = new HashMap<>();

    private DataManager() {}

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    // Assignment methods
    public void setAssignment(String grade, String assignment, List<File> files, LocalDate deadline) {
        assignments.put(grade, assignment);
        examFiles.put(grade, new ArrayList<>(files));
        assignmentDeadlines.put(grade, deadline);
    }

    // Overloaded for backwards compatibility (without deadline)
    public void setAssignment(String grade, String assignment, List<File> files) {
        assignments.put(grade, assignment);
        examFiles.put(grade, new ArrayList<>(files));
    }

    public String getAssignment(String grade) {
        return assignments.getOrDefault(grade, null);
    }

    public List<File> getExamFiles(String grade) {
        return examFiles.getOrDefault(grade, new ArrayList<>());
    }

    public boolean hasAssignment(String grade) {
        return assignments.containsKey(grade);
    }

    public LocalDate getAssignmentDeadline(String grade) {
        return assignmentDeadlines.get(grade);
    }

    public void removeFile(String grade, File file) {
        if (examFiles.containsKey(grade)) {
            examFiles.get(grade).remove(file);
        }
    }

    // New: Schedule methods
    public void setSchedule(String grade, String scheduleData) {
        schedules.put(grade, scheduleData);
    }

    public String getSchedule(String grade) {
        return schedules.getOrDefault(grade, null);
    }

    public boolean hasSchedule(String grade) {
        return schedules.containsKey(grade);
    }
}
