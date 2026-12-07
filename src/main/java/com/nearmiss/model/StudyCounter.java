package com.nearmiss.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Single row (id 1) counting how many cards have been answered; "due" values are measured against it. */
@Entity
@Table(name = "study_counter")
public class StudyCounter {
    @Id
    private Long id = 1L;
    private int n;

    public Long getId() { return id; }
    public int getN() { return n; }
    public void setN(int n) { this.n = n; }
}
