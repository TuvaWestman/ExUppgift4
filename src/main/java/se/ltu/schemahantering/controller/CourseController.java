/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package se.ltu.schemahantering.controller;

import org.springframework.web.bind.annotation.*;
import se.ltu.schemahantering.model.Course;
import se.ltu.schemahantering.service.CourseService;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{courseCode}")
    public Course getCourseByCode(
            @PathVariable("courseCode") String courseCode) {

        return courseService.getCourseByCode(courseCode);
    }
}