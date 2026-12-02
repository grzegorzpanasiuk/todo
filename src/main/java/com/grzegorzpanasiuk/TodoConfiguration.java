package com.grzegorzpanasiuk;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;

@Configuration
public class TodoConfiguration {
    @Bean
    TaskRepository taskRepository() {
        return TaskRepository.empty();
    }

    @Bean
    InputStream consoleInput() {
        return System.in;
    }
}
