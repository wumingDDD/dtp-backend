package com.dtp.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan({"com.dtp.backend", "com.dtp.starter"})
public class DtyBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(DtyBackendApplication.class, args);
    }

}
