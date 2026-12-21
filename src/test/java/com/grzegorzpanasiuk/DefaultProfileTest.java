package com.grzegorzpanasiuk;

import com.grzegorzpanasiuk.console.TaskConsole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DefaultProfileTest {
    @Autowired
    ApplicationContext context;

    @Test
    void application_defaultProfile_hasNoConsole() {
        assertTrue(context.getBeansOfType(TaskConsole.class).isEmpty());
    }
}
