package com.lms;

import com.lms.dao.DatabaseHelper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LMSApplication {

    public static void main(String[] args) {
        DatabaseHelper.initializeDatabase();
        SpringApplication.run(LMSApplication.class, args);
    }
}
