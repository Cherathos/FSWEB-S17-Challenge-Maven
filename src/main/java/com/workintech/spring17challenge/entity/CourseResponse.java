package com.workintech.spring17challenge.entity;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CourseResponse {

    private Course course;
    private int totalGpa;
}