package com.triage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BugBalanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BugBalanceApplication.class, args);
    }
}
