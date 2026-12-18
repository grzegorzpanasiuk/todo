package com.grzegorzpanasiuk.core;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TodoConfiguration {
    @Bean
    TaskRepository taskRepository() {
        return InMemoryTaskRepository.empty();
    }
}
