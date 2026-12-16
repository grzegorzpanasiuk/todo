package com.grzegorzpanasiuk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import({TaskService.class, TodoConfiguration.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TaskService taskService;

    @Test
    void getTasks_noTasks_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void getTasks_oneTask_returnsTaskAsJson() throws Exception {
        taskService.add("Learn Java");

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].description").value("Learn Java"))
                .andExpect(jsonPath("$[0].done").value(false))
                .andExpect(jsonPath("$[0].category").value(nullValue()));
    }

    @Test
    void getTasks_doneTaskWithCategory_returnsDoneAndCategory() throws Exception {
        taskService.add("Learn Java");
        taskService.markAsDone(1);
        taskService.assignCategory(1, Category.WORK);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].done").value(true))
                .andExpect(jsonPath("$[0].category").value("WORK"));
    }
}
