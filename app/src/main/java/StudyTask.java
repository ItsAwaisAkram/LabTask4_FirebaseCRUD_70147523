package com.example.uoldeadlineplanner;

public class StudyTask {
    private String taskId;
    private String title;
    private String courseCode;
    private String dueDate;
    private String priority;
    private boolean completed;

    public StudyTask() {
    }

    public StudyTask(String taskId, String title, String courseCode, String dueDate, String priority, boolean completed) {
        this.taskId = taskId;
        this.title = title;
        this.courseCode = courseCode;
        this.dueDate = dueDate;
        this.priority = priority;
        this.completed = completed;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}