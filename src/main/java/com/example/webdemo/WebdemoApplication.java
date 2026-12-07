package com.example.webdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

// Scan both packages so the Near Miss API (com.nearmiss) loads alongside the demo code.
@SpringBootApplication(scanBasePackages = {"com.example.webdemo", "com.nearmiss"})
@EntityScan(basePackages = {"com.example.webdemo", "com.nearmiss"})
@EnableJpaRepositories(basePackages = {"com.example.webdemo", "com.nearmiss"})
public class WebdemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebdemoApplication.class, args);
	}

}
