package com.nearmiss.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Study state for one word: box 0-3 (3 = solid), the card number it is due at, and whether it was missed last time. */
@Entity
@Table(name = "word_progress")
public class WordProgress {
    @Id
    private String word;
    private int box;
    private int due;
    private boolean miss;

    protected WordProgress() {}

    public WordProgress(String word) { this.word = word; }

    public String getWord() { return word; }
    public int getBox() { return box; }
    public void setBox(int box) { this.box = box; }
    public int getDue() { return due; }
    public void setDue(int due) { this.due = due; }
    public boolean isMiss() { return miss; }
    public void setMiss(boolean miss) { this.miss = miss; }
}
