package com.example.librarymanagement_task7.config;

import com.example.librarymanagement_task7.LibraryManagementTask7Application;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(classes = LibraryManagementTask7Application.class)
public class CucumberConfig {
}
