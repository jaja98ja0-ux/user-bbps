package com.rupiksha.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class BackendJavaApplication {
    public static void main(String[] args) {
        // Normalize JVM timezone explicitly so PostgreSQL JDBC startup never uses legacy aliases
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(BackendJavaApplication.class, args);
    }
}
