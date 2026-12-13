package com.workintech.spring17challenge.entity;

import com.workintech.spring17challenge.exceptions.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CourseValidator {

    public void validate(Course course) {

        if (course == null) {
            throw new ApiException("Course cannot be null", HttpStatus.BAD_REQUEST);
        }

        if (course.getName() == null || course.getName().isBlank()) {
            throw new ApiException("Course name cannot be empty", HttpStatus.BAD_REQUEST);
        }

        if (course.getGrade() == null) {
            throw new ApiException("Grade cannot be null", HttpStatus.BAD_REQUEST);
        }

        if (course == null ||
                course.getName() == null ||
                course.getGrade() == null ||
                course.getCredit() < 1 ||
                course.getCredit() > 4) {

            throw new ApiException(
                    "Invalid course data",
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    public void validateDuplicate(List<Course> courses, Course newCourse) {

        boolean exists = courses.stream()
                .anyMatch(course ->
                        course.getName().equalsIgnoreCase(newCourse.getName()));

        if (exists) {
            throw new ApiException("Course already exists", HttpStatus.CONFLICT);
        }
    }

    public void validateDuplicateForUpdate(
            List<Course> courses,
            Course updatedCourse,
            int id
    ) {
        boolean exists = courses.stream()
                .anyMatch(course ->
                        course.getId() != id &&
                                course.getName().equalsIgnoreCase(updatedCourse.getName())
                );

        if (exists) {
            throw new ApiException(
                    "Course name already exists",
                    HttpStatus.CONFLICT
            );
        }
    }

}