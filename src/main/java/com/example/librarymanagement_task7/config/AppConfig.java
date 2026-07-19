package com.example.librarymanagement_task7.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
@EnableConfigurationProperties(LibraryProperties.class)
public class AppConfig {

    @Bean
    public LocalDateTime startupTime() {
        return LocalDateTime.now();
    }
}