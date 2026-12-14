/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package se.ltu.schemahantering.model;

public class Course {

    private String courseCode;
    private String courseName;
    private String timeEditUrl;
    private String canvasCourseId;

    public Course() {
    }

    public Course(String courseCode, String courseName,
                  String timeEditUrl, String canvasCourseId) {

        this.courseCode = courseCode;
        this.courseName = courseName;
        this.timeEditUrl = timeEditUrl;
        this.canvasCourseId = canvasCourseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTimeEditUrl() {
        return timeEditUrl;
    }

    public void setTimeEditUrl(String timeEditUrl) {
        this.timeEditUrl = timeEditUrl;
    }

    public String getCanvasCourseId() {
        return canvasCourseId;
    }

    public void setCanvasCourseId(String canvasCourseId) {
        this.canvasCourseId = canvasCourseId;
    }
}