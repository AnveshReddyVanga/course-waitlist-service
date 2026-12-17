package com.example.waitlist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Bootstraps the Course Waitlist Spring Boot service. */
@SpringBootApplication
public class CourseWaitlistApplication {
    /**
     * Starts the embedded application using the supplied command-line arguments.
     *
     * @param args command-line arguments passed to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(CourseWaitlistApplication.class, args);
    }
}
