package com.workintech.spring17challenge.entity;

import lombok.Data;

@Data
public class Grade {

    private int coefficient;
    private String note;

    public Grade(int coefficient, String note) {
        this.coefficient = coefficient;
        this.note = note;
    }
}