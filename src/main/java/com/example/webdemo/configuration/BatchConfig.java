package com.example.webdemo.configuration;
//
//import org.springframework.batch.core.Job;
//import org.springframework.batch.core.Step;
//import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
//import org.springframework.batch.core.job.builder.JobBuilder;
//import org.springframework.batch.core.repository.JobRepository;
//import org.springframework.batch.core.step.builder.StepBuilder;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.transaction.PlatformTransactionManager;
//
//@Configuration
//@EnableBatchProcessing
//public class BatchConfig {
//
//    @Autowired
//    private JobRepository jobRepository;
//    @Autowired private PlatformTransactionManager transactionManager;
//    @Autowired private PersonItemProcessor processor;
//    @Autowired private DataSource dataSource;
//
//    // --- READER: reads from CSV ---
//    @Bean
//    public FlatFileItemReader<Person> reader() {
//        return new FlatFileItemReaderBuilder<Person>()
//                .name("personReader")
//                .resource(new ClassPathResource("persons.csv"))
//                .delimited()
//                .names("firstName", "lastName", "email")
//                .targetType(Person.class)
//                .build();
//    }
//
//    // --- WRITER: writes to database ---
//    @Bean
//    public JdbcBatchItemWriter<Person> writer() {
//        return new JdbcBatchItemWriterBuilder<Person>()
//                .sql("INSERT INTO person (first_name, last_name, email) VALUES (:firstName, :lastName, :email)")
//                .dataSource(dataSource)
//                .beanMapped()
//                .build();
//    }
//
//    // --- STEP: ties reader → processor → writer ---
//    @Bean
//    public Step step1() {
//        return new StepBuilder("step1", jobRepository)
//                .<Person, Person>chunk(10, transactionManager) // process 10 records at a time
//                .reader(reader())
//                .processor(processor)
//                .writer(writer())
//                .build();
//    }
//
//    // --- JOB: contains the step(s) ---
//    @Bean
//    public Job importPersonJob(JobCompletionListener listener) {
//        return new JobBuilder("importPersonJob", jobRepository)
//                .listener(listener)
//                .start(step1())
//                .build();
//    }
//}