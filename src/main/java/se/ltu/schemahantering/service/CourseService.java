/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package se.ltu.schemahantering.service;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import se.ltu.schemahantering.model.Course;

import java.util.List;

@Service
public class CourseService {

    private final List<Course> courses = List.of(

        new Course(
            "D0031N",
            "Enterprise Architecture och SOA",
            "https://cloud.timeedit.net/ltu/web/schedule1/ri607Q6QY55ZQ7Q582863Zn6y1Z6.ics",
            ""
        ),

        new Course(
            "D0023E",
            "Vetenskaplig metod",
            "https://cloud.timeedit.net/ltu/web/schedule1/ri607Q6QY54ZQ7Q563863Zn6y1Z6.ics",
            ""
        )
    );

    public List<Course> getAllCourses() {
        return courses;
    }

    public Course getCourseByCode(String courseCode) {

        for (Course course : courses) {

            if (course.getCourseCode().equalsIgnoreCase(courseCode)) {
                return course;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Kursen hittades inte"
        );
    }
}