package com.grzegorzpanasiuk.web;

import com.grzegorzpanasiuk.core.Category;
import com.grzegorzpanasiuk.core.TaskRepository;
import com.grzegorzpanasiuk.core.TaskService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TaskService taskService;

    @TestBean
    TaskRepository taskRepository;

    static TaskRepository taskRepository() {
        return new TestTaskRepository();
    }

    @BeforeEach
    void deleteAllTasks() {
        ((TestTaskRepository) taskRepository).deleteAll();
    }

    @Test
    void getTasks_noTasks_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().string("[]"));
    }

    @Test
    void getTasks_oneTask_returnsTaskAsJson() throws Exception {
        int id = addTask("Learn Java");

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
        int id = addTask("Learn Java");
        taskService.markAsDone(id);
        taskService.assignCategory(id, Category.WORK);

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].done").value(true))
                .andExpect(jsonPath("$[0].category").value("WORK"));
    }

    @Test
    void addTask_validDescription_returnsCreatedTask() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "Learn Java"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.description").value("Learn Java"))
                .andExpect(jsonPath("$.done").value(false))
                .andExpect(jsonPath("$.category").value(nullValue()));
    }

    @Test
    void addTask_validDescription_storesTaskWithReturnedId() throws Exception {
        int id = addTask("Learn Java");

        mockMvc.perform(get("/tasks"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].description").value("Learn Java"));
    }

    @Test
    void addTask_emptyDescription_returnsBadRequestWithErrors() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isString())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[0].field").value("description"))
                .andExpect(jsonPath("$.errors[0].code").value("BLANK"))
                .andExpect(jsonPath("$.errors[1].field").value("description"))
                .andExpect(jsonPath("$.errors[1].code").value("TOO_SHORT"));
    }

    @Test
    void addTask_descriptionWithSurroundingSpaces_returnsTrimmedDescription() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "  Learn Java   "}
                                """))
                .andExpect(jsonPath("$.description").value("Learn Java"));
    }

    @Test
    void addTask_missingDescription_returnsBadRequestWithErrors() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[0].code").value("BLANK"))
                .andExpect(jsonPath("$.errors[1].code").value("TOO_SHORT"));
    }

    private int addTask(String description) throws Exception {
        String responseBody = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "%s"}
                                """.formatted(description)))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(responseBody, "$.id");
    }
}
