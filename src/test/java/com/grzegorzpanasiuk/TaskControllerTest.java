package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TaskService taskService;

    @TestBean
    InputStream consoleInput;

    @TestBean
    PrintStream consoleOutput;

    static InputStream consoleInput() {
        return InputStream.nullInputStream();
    }

    static PrintStream consoleOutput() {
        return new PrintStream(OutputStream.nullOutputStream());
    }

    @Test
    void getTasks_noTasks_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void getTasks_oneTask_returnsTaskAsJson() throws Exception {
        int id = taskService.add("Learn Java").get();

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].description").value("Learn Java"))
                .andExpect(jsonPath("$[0].done").value(false))
                .andExpect(jsonPath("$[0].category").value(nullValue()));
    }

    @Test
    void getTasks_doneTaskWithCategory_returnsDoneAndCategory() throws Exception {
        int id = taskService.add("Learn Java").get();
        taskService.markAsDone(id);
        taskService.assignCategory(id, Category.WORK);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].done").value(true))
                .andExpect(jsonPath("$[0].category").value("WORK"));
    }
}
