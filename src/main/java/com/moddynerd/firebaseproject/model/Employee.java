package com.moddynerd.firebaseproject.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Employee {
    private String documentId;

    private String firstName;
    private String lastName;
    private double salary;
}

