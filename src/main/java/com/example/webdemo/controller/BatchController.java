package com.example.webdemo.controller;

import com.example.webdemo.model.Person;
import com.example.webdemo.repository.PersonRepository;
import java.util.List;
import java.util.Map;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public endpoints for the batch demo. */
@RestController
@RequestMapping("/api")
public class BatchController {

    private final JobLauncher jobLauncher;
    private final Job importPersonJob;
    private final PersonRepository people;

    public BatchController(JobLauncher jobLauncher, Job importPersonJob, PersonRepository people) {
        this.jobLauncher = jobLauncher;
        this.importPersonJob = importPersonJob;
        this.people = people;
    }

    /** POST /api/batch/import-people : runs the job now (synchronously) and reports the result. */
    @PostMapping("/batch/import-people")
    public Map<String, Object> runImport() throws Exception {
        // A JobInstance is identified by its parameters. A fresh timestamp makes every run a new
        // instance; otherwise Spring Batch refuses to re-run a job that already COMPLETED.
        JobParameters params = new JobParametersBuilder()
                .addLong("startedAt", System.currentTimeMillis())
                .toJobParameters();
        JobExecution run = jobLauncher.run(importPersonJob, params);
        return Map.of(
                "jobExecutionId", run.getId(),
                "status", run.getStatus().toString(),
                "peopleInDb", people.count());
    }

    /** GET /api/people : what the job loaded. */
    @GetMapping("/people")
    public List<Person> people() {
        return people.findAll();
    }
}
