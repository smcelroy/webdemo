package com.example.webdemo.batch;

import com.example.webdemo.model.Person;
import com.example.webdemo.repository.PersonRepository;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * A tiny Spring Batch job: persons.csv -> uppercase last names -> PERSON table (H2).
 *
 * Job "importPersonJob"
 *   step 1 "clearPeople"  : a Tasklet (one-shot piece of code) that empties the table so re-runs don't duplicate rows
 *   step 2 "importPeople" : a chunk step = reader -> processor -> writer, 5 items per transaction
 *
 * Note: no @EnableBatchProcessing. In Spring Boot 3 that annotation turns OFF Boot's batch
 * auto-configuration; leaving it out lets Boot create the JobRepository, JobLauncher and the
 * BATCH_* metadata tables for us.
 */
@Configuration
public class PersonImportJobConfig {

    // --- READER: one Person per CSV line (header skipped) ---
    @Bean
    public FlatFileItemReader<Person> personReader() {
        return new FlatFileItemReaderBuilder<Person>()
                .name("personReader")
                .resource(new ClassPathResource("persons.csv"))
                .linesToSkip(1)                               // skip the header row
                .delimited()
                .names("firstName", "lastName", "email")      // CSV columns -> Person setters
                .targetType(Person.class)
                .build();
    }

    // --- PROCESSOR: a small transformation so you can see that something happened ---
    @Bean
    public ItemProcessor<Person, Person> personProcessor() {
        return person -> {
            person.setLastName(person.getLastName().toUpperCase());
            return person;                                    // returning null would skip (filter) the item
        };
    }

    // --- WRITER: persist each chunk through JPA ---
    @Bean
    public JpaItemWriter<Person> personWriter(EntityManagerFactory emf) {
        return new JpaItemWriterBuilder<Person>()
                .entityManagerFactory(emf)
                .usePersist(true)                             // new rows: persist instead of merge
                .build();
    }

    @Bean
    public Step clearPeopleStep(JobRepository jobRepository, PlatformTransactionManager tx, PersonRepository people) {
        return new StepBuilder("clearPeople", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    people.deleteAllInBatch();
                    return RepeatStatus.FINISHED;
                }, tx)
                .build();
    }

    @Bean
    public Step importPeopleStep(JobRepository jobRepository, PlatformTransactionManager tx,
                                 FlatFileItemReader<Person> personReader,
                                 ItemProcessor<Person, Person> personProcessor,
                                 JpaItemWriter<Person> personWriter) {
        return new StepBuilder("importPeople", jobRepository)
                .<Person, Person>chunk(5, tx)                 // read/process 5 items, then write them in one transaction
                .reader(personReader)
                .processor(personProcessor)
                .writer(personWriter)
                .build();
    }

    @Bean
    public Job importPersonJob(JobRepository jobRepository, Step clearPeopleStep, Step importPeopleStep) {
        return new JobBuilder("importPersonJob", jobRepository)
                .start(clearPeopleStep)
                .next(importPeopleStep)
                .build();
    }
}
