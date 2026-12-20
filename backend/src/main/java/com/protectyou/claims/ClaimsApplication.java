package com.protectyou.claims;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ClaimsApplication {

    public static void main(String[] args) {
        createLocalDataDirectories();
        SpringApplication.run(ClaimsApplication.class, args);
    }

    static void createLocalDataDirectories() {
        try {
            Files.createDirectories(Path.of("data", "uploads"));
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not create the local data directory", ex);
        }
    }
}
