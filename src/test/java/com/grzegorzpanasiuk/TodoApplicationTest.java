package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.convention.TestBean;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("console")
public class TodoApplicationTest {
    private static final ByteArrayOutputStream SCREEN = new ByteArrayOutputStream();

    @TestBean
    InputStream consoleInput;

    @TestBean
    PrintStream consoleOutput;

    static InputStream consoleInput() {
        return new ByteArrayInputStream("""
                ADD
                Learn Spring
                EXIT
                """.getBytes());
    }

    static PrintStream consoleOutput() {
        return new PrintStream(SCREEN);
    }

    @Test
    void application_addTask_printsAddedTask() {
        assertTrue(SCREEN.toString().contains("Learn Spring"), () -> "Console output:\n" + SCREEN);
    }
}
