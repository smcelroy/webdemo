package com.example.webdemo.repository;

import com.example.webdemo.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data gives us findAll(), count(), deleteAllInBatch() etc. for free. */
public interface PersonRepository extends JpaRepository<Person, Long> {}
