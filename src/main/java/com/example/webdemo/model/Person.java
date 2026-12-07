package com.example.webdemo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * One row loaded by the Spring Batch job from persons.csv.
 * JPA (ddl-auto=update) creates the PERSON table for us.
 */
@Entity
public class Person {
    @Id // must be jakarta.persistence.Id (org.springframework.data.annotation.Id is not a JPA id)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private String email;

    public Person() {}  // needed by JPA and by the CSV reader (it creates the object, then sets fields)

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
