package com.smart.url;

/**
 * Hello world!
 *
 */

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 🚀 Main entry point for the Short URL Service application.
 *
 * Author: Suraj Kumar Singh
 * Description: Bootstraps the Spring Boot context and launches the embedded Tomcat server.
 */
@SpringBootApplication
public class ShortUrlServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShortUrlServiceApplication.class, args);
        System.out.println("\n🚀 Short URL Service is up and running at: http://localhost:8080\n");
    }
}


