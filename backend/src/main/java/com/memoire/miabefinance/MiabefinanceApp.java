package com.memoire.miabefinance;

import com.memoire.miabefinance.config.ApplicationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ApplicationProperties.class)
public class MiabefinanceApp {

    public static void main(String[] args) {
        SpringApplication.run(MiabefinanceApp.class, args);
    }
}
