package com.mark.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author mk
 * @data 2025/11/10 23:14
 * @description
 */
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
//        new AnnotationConfigApplicationContext(DemoApplication.class);
        SpringApplication.run(DemoApplication.class, args);
    }
}
