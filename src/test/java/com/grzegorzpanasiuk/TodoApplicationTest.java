package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.convention.TestBean;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@SpringBootTest
public class TodoApplicationTest {

    @TestBean
    InputStream consoleInput;

    static InputStream consoleInput() {
        return new ByteArrayInputStream("""
                ADD
                Learn Spring
                LIST
                EXIT
                """.getBytes());
    }

    @Test
    void applicationRunsConsoleScenarioWithoutErrors() {
    }
}
