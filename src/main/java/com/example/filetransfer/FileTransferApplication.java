package com.example.filetransfer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FileTransferApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(FileTransferApplication.class, args);
        // In CLI mode we run one transfer and exit with its status code (0 = ok, non-zero = failed).
        if (context.getEnvironment().matchesProfiles("cli")) {
            System.exit(SpringApplication.exit(context));
        }
    }
}
