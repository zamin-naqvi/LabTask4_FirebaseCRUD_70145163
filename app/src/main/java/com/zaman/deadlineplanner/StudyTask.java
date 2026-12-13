package com.zaman.deadlineplanner;

public class StudyTask {

    private String id;
    private String title;
    private String course;
    private String type;
    private String dueDate;
    private String status;

    public StudyTask() {
    }

    public StudyTask(String id, String title, String course, String type, String dueDate, String status) {
        this.id = id;
        this.title = title;
        this.course = course;
        this.type = type;
        this.dueDate = dueDate;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
