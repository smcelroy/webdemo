package com.nearmiss.repo;

import com.nearmiss.model.StudyCounter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyCounterRepository extends JpaRepository<StudyCounter, Long> {}
