package com.grzegorzpanasiuk.console;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.io.InputStream;
import java.io.PrintStream;

@Configuration
@Profile("console")
class ConsoleConfiguration {
    @Bean(destroyMethod = "")
    InputStream consoleInput() {
        return System.in;
    }

    @Bean(destroyMethod = "")
    PrintStream consoleOutput() {
        return System.out;
    }
}
