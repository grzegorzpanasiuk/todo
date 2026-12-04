package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.convention.TestBean;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;

@SpringBootTest
public class TodoApplicationTest {

    @TestBean
    InputStream consoleInput;

    @TestBean
    PrintStream consoleOutput;

    static InputStream consoleInput() {
        return new ByteArrayInputStream("""
                ADD
                Learn Spring
                LIST
                EXIT
                """.getBytes());
    }

    static PrintStream consoleOutput() {
        return new PrintStream(OutputStream.nullOutputStream());
    }

    @Test
    void application_addAndListScenario_runsWithoutErrors() {
    }
}
