package com.workintech.spring17challenge.controller;

import com.workintech.spring17challenge.entity.*;
import com.workintech.spring17challenge.exceptions.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class CourseController {

    private List<Course> courses;

    private final LowCourseGpa lowCourseGpa;
    private final MediumCourseGpa mediumCourseGpa;
    private final HighCourseGpa highCourseGpa;
    private final CourseValidator courseValidator;

    public CourseController(
            LowCourseGpa lowCourseGpa,
            MediumCourseGpa mediumCourseGpa,
            HighCourseGpa highCourseGpa,
            CourseValidator courseValidator
    ) {
        this.lowCourseGpa = lowCourseGpa;
        this.mediumCourseGpa = mediumCourseGpa;
        this.highCourseGpa = highCourseGpa;
        this.courseValidator = courseValidator;
        this.courses = new ArrayList<>();
    }

    private int calculateTotalGpa(Course course) {

        int gpa;

        if (course.getCredit() <= 2) {
            gpa = lowCourseGpa.getGpa();
        } else if (course.getCredit() == 3) {
            gpa = mediumCourseGpa.getGpa();
        } else {
            gpa = highCourseGpa.getGpa();
        }

        return course.getGrade().getCoefficient()
                * course.getCredit()
                * gpa;
    }

    @GetMapping("/courses")
    public List<Course> getAllCourses() {
        return courses;
    }

    @GetMapping("/courses/{name}")
    public Course getCourseByName(@PathVariable String name) {

        return courses.stream()
                .filter(course -> course.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() ->
                        new ApiException("Course not found", HttpStatus.NOT_FOUND));
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse addCourse(@RequestBody Course course) {

        courseValidator.validate(course);

        // Aynı ID'ye sahip kayıt var mı?
        int existingIndex = -1;

        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(course.getId())) {
                existingIndex = i;
                break;
            }
        }

        // Aynı ID varsa mevcut kaydı yenisiyle değiştir.
        if (existingIndex != -1) {
            courseValidator.validateDuplicateForUpdate(
                    courses, course, course.getId()
            );

            courses.set(existingIndex, course);
        } else {
            // Farklı ID ile aynı isimde ders eklenmesini engelle.
            courseValidator.validateDuplicate(courses, course);
            courses.add(course);
        }

        return new CourseResponse(course, calculateTotalGpa(course));
    }

    @PutMapping("/courses/{id}")
    public CourseResponse updateCourse(
            @PathVariable int id,
            @RequestBody Course newCourse
    ) {

        courseValidator.validate(newCourse);

        Course oldCourse = courses.stream()
                .filter(course -> course.getId() == id)
                .findFirst()
                .orElseThrow(() ->
                        new ApiException("Course not found", HttpStatus.NOT_FOUND)
                );

        courseValidator.validateDuplicateForUpdate(courses, newCourse, id);

        oldCourse.setName(newCourse.getName());
        oldCourse.setCredit(newCourse.getCredit());
        oldCourse.setGrade(newCourse.getGrade());

        int totalGpa = calculateTotalGpa(oldCourse);

        return new CourseResponse(oldCourse, totalGpa);
    }

    @DeleteMapping("/courses/{id}")
    public Course deleteCourse(@PathVariable int id) {

        Course course = courses.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElseThrow(() ->
                        new ApiException("Course not found", HttpStatus.NOT_FOUND)
                );

        courses.remove(course);

        return course;
    }

}