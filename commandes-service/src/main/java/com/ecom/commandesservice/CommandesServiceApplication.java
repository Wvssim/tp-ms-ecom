package com.ecom.commandesservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CommandesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommandesServiceApplication.class, args);
    }
}
