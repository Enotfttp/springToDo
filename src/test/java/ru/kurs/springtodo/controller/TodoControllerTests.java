package ru.kurs.springtodo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kurs.springtodo.dto.SortRequest;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.enums.SortFieldEnum;
import ru.kurs.springtodo.enums.StatusEnum;
import ru.kurs.springtodo.model.Status;
import ru.kurs.springtodo.model.Task;
import ru.kurs.springtodo.service.TodoService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
@DisplayName("Todo Controller Tests")
class TodoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodoService todoService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("POST /api/v1/tasks без body - должен возвращать все задачи")
    void getTasks_WithoutBody_ShouldReturnAllTasks() throws Exception {
        // Given
        TaskDTO task1 = createTaskDTO(1L, "Task 1", "Description 1", StatusEnum.TODO);
        TaskDTO task2 = createTaskDTO(2L, "Task 2", "Description 2", StatusEnum.IN_PROGRESS);
        List<TaskDTO> tasks = Arrays.asList(task1, task2);

        when(todoService.findAllTasks()).thenReturn(tasks);

        // When & Then
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].title", is("Task 1")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].title", is("Task 2")));

        verify(todoService, times(1)).findAllTasks();
    }

    @Test
    @DisplayName("POST /api/v1/tasks с пустым body - должен возвращать все задачи")
    void getTasks_WithEmptyBody_ShouldReturnAllTasks() throws Exception {
        // Given
        TaskDTO task1 = createTaskDTO(1L, "Task 1", "Description 1", StatusEnum.TODO);
        List<TaskDTO> tasks = Arrays.asList(task1);

        when(todoService.findAllTasks()).thenReturn(tasks);

        // When & Then
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(todoService, times(1)).findAllTasks();
    }

    @Test
    @DisplayName("POST /api/v1/tasks с сортировкой по статусу - должен вызывать сортировку по статусу")
    void getTasks_WithStatusSort_ShouldSortByStatus() throws Exception {
        // Given
        SortRequest sortRequest = new SortRequest();
        sortRequest.setSortField(SortFieldEnum.STATUS);
        sortRequest.setSortDirection(SortDirectionEnum.ASC);

        TaskDTO task1 = createTaskDTO(1L, "Task 1", "Description 1", StatusEnum.TODO);
        TaskDTO task2 = createTaskDTO(2L, "Task 2", "Description 2", StatusEnum.DONE);
        List<TaskDTO> tasks = Arrays.asList(task1, task2);

        when(todoService.sortTasksByStatus(SortDirectionEnum.ASC)).thenReturn(tasks);

        // When & Then
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sortRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[1].id", is(2)));

        verify(todoService, times(1)).sortTasksByStatus(SortDirectionEnum.ASC);
        verify(todoService, never()).findAllTasks();
        verify(todoService, never()).sortTasksByDeadline(any());
    }

    @Test
    @DisplayName("POST /api/v1/tasks с сортировкой по дедлайну - должен вызывать сортировку по дедлайну")
    void getTasks_WithDeadlineSort_ShouldSortByDeadline() throws Exception {
        // Given
        SortRequest sortRequest = new SortRequest();
        sortRequest.setSortField(SortFieldEnum.DATE_TIME);
        sortRequest.setSortDirection(SortDirectionEnum.DESC);

        TaskDTO task1 = createTaskDTO(1L, "Task 1", "Description 1", StatusEnum.TODO);
        TaskDTO task2 = createTaskDTO(2L, "Task 2", "Description 2", StatusEnum.IN_PROGRESS);
        List<TaskDTO> tasks = Arrays.asList(task1, task2);

        when(todoService.sortTasksByDeadline(SortDirectionEnum.DESC)).thenReturn(tasks);

        // When & Then
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sortRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[1].id", is(2)));

        verify(todoService, times(1)).sortTasksByDeadline(SortDirectionEnum.DESC);
        verify(todoService, never()).findAllTasks();
        verify(todoService, never()).sortTasksByStatus(any());
    }

    @Test
    @DisplayName("GET /api/v1/tasks/task_by_status/{status_id} - должен возвращать задачи по статусу")
    void getTaskByStatus_ShouldReturnTasksByStatus() throws Exception {
        // Given
        Long statusId = 1L;
        TaskDTO task1 = createTaskDTO(1L, "Task 1", "Description 1", StatusEnum.TODO);
        TaskDTO task2 = createTaskDTO(2L, "Task 2", "Description 2", StatusEnum.TODO);
        List<TaskDTO> tasks = Arrays.asList(task1, task2);

        when(todoService.findAllTasksByStatus(statusId)).thenReturn(tasks);

        // When & Then
        mockMvc.perform(get("/api/v1/tasks/task_by_status/{status_id}", statusId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].title", is("Task 1")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].title", is("Task 2")));

        verify(todoService, times(1)).findAllTasksByStatus(statusId);
    }

    @Test
    @DisplayName("GET /api/v1/tasks/task_by_name/{title} - должен возвращать задачи по названию")
    void getTaskByTitle_ShouldReturnTasksByTitle() throws Exception {
        // Given
        String searchTitle = "Important";
        TaskDTO task1 = createTaskDTO(1L, "Important Task 1", "Description", StatusEnum.TODO);
        TaskDTO task2 = createTaskDTO(2L, "Important Task 2", "Another desc", StatusEnum.DONE);
        List<TaskDTO> foundTasks = Arrays.asList(task1, task2);

        when(todoService.findTaskByName(searchTitle)).thenReturn(foundTasks);

        // When & Then
        mockMvc.perform(get("/api/v1/tasks/task_by_name/{title}", searchTitle))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", containsString("Important")))
                .andExpect(jsonPath("$[1].title", containsString("Important")));

        verify(todoService, times(1)).findTaskByName(searchTitle);
    }

    @Test
    @DisplayName("PUT /api/v1/tasks/task_update - должен обновлять задачу")
    void updateTask_ShouldUpdateExistingTask() throws Exception {
        // Given
        Task updatedTask = createTask(1L, "Updated Task", "Updated Description", StatusEnum.IN_PROGRESS);

        // Создаем полноценный TaskDTO с всеми полями
        TaskDTO updatedTaskDTO = new TaskDTO(updatedTask);

        when(todoService.updateTask(any(Task.class))).thenReturn(updatedTaskDTO);

        // When & Then
        mockMvc.perform(put("/api/v1/tasks/task_update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedTask)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("Updated Task")));

        verify(todoService, times(1)).updateTask(any(Task.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/tasks/task_delete/{id} - должен удалять задачу по ID")
    void deleteTask_ShouldDeleteTaskById() throws Exception {
        // Given
        Long taskId = 1L;
        doNothing().when(todoService).deleteTask(taskId);

        // When & Then
        mockMvc.perform(delete("/api/v1/tasks/task_delete/{id}", taskId))
                .andExpect(status().isOk());

        verify(todoService, times(1)).deleteTask(taskId);
    }

    @Test
    @DisplayName("POST /api/v1/tasks - должен возвращать пустой список, если задач нет")
    void getTasks_ShouldReturnEmptyList_WhenNoTasksExist() throws Exception {
        // Given
        when(todoService.findAllTasks()).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));

        verify(todoService, times(1)).findAllTasks();
    }

    // Вспомогательные методы
    private TaskDTO createTaskDTO(Long id, String title, String description, StatusEnum status) {
        Status statusEntity = new Status();
        statusEntity.setId(id);
        statusEntity.setStatus(status);

        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setDeadline(LocalDateTime.of(2025, 9, 20, 12, 0));
        task.setStatus(statusEntity);

        return new TaskDTO(task);
    }

    private Task createTask(Long id, String title, String description, StatusEnum status) {
        Status statusEntity = new Status();
        statusEntity.setId(id);
        statusEntity.setStatus(status);

        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setDeadline(LocalDateTime.of(2025, 9, 20, 12, 0));
        task.setStatus(statusEntity);

        return task;
    }
}