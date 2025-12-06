package com.edtech.edtechplatform;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EducationalPlatformApplication {

	public static void main(String[] args) {

        // Load .env file and set system properties
        try {
            Dotenv dotenv = Dotenv.configure()
                    .ignoreIfMissing()
                    .load();

            // Set environment variables as system properties
            dotenv.entries().forEach(entry -> {
                System.setProperty(entry.getKey(), entry.getValue());
            });
        } catch (Exception e) {
            System.out.println("No .env file found or error loading it. Using default values.");
        }

        SpringApplication.run(EducationalPlatformApplication.class, args);
	}

}
