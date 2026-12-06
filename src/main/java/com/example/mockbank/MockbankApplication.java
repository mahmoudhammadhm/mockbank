package com.example.mockbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MockbankApplication {

    public static void main(String[] args) {
        SpringApplication.run(MockbankApplication.class, args);
    }
}
