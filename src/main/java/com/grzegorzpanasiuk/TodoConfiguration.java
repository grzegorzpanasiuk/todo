package com.grzegorzpanasiuk;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;
import java.io.PrintStream;

@Configuration
public class TodoConfiguration {
    @Bean
    TaskRepository taskRepository() {
        return InMemoryTaskRepository.empty();
    }

    @Bean(destroyMethod = "")
    InputStream consoleInput() {
        return System.in;
    }

    @Bean(destroyMethod = "")
    PrintStream consoleOutput() {
        return System.out;
    }
}
