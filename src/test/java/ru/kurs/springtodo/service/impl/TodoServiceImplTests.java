package ru.kurs.springtodo.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.enums.StatusEnum;
import ru.kurs.springtodo.model.Status;
import ru.kurs.springtodo.model.Task;
import ru.kurs.springtodo.repository.StatusRepository;
import ru.kurs.springtodo.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class TodoServiceImplTests {
    @Mock
    private TaskRepository taskRepository;

    @Mock
    private StatusRepository statusRepository;

    @InjectMocks
    private TodoServiceImpl todoService;

    private List<Task> tasks;


    @BeforeEach
    public void init() {
        Task task1 = createTask(1L, 1L, "Task 1", "Description 1", StatusEnum.TODO,
                LocalDateTime.of(2025, 10, 10, 10, 0));
        Task task2 = createTask(2L, 2L, "Task 2", "Description 2", StatusEnum.IN_PROGRESS,
                LocalDateTime.of(2025, 10, 9, 9, 0));
        Task task3 = createTask(3L, 3L, "Task 3", "Description 3", StatusEnum.DONE,
                LocalDateTime.of(2025, 10, 11, 11, 0));
        this.tasks = Arrays.asList(task1, task2, task3);
    }

    @Test
    @DisplayName("Должен возвращать задачи по статусу ID")
    void findAllTasksByStatus_ShouldReturnTasksByStatusId() {
        when(taskRepository.findAll()).thenReturn(tasks);

        testStatus(1L, 1, "TODO");
        testStatus(2L, 1, "IN_PROGRESS");
        testStatus(3L, 1, "DONE");

        // findAll() вызывается 3 раза (по одному для каждого вызова testStatus)
        verify(taskRepository, times(3)).findAll();
    }



    @Test
    @DisplayName("Должен сортировать задачи по статусу DESC")
    void sortTasksByStatus_ShouldSortByStatusDESC() {
        when(taskRepository.findAll()).thenReturn(tasks);

        List<TaskDTO> result = todoService.sortTasksByStatus(SortDirectionEnum.DESC);

        assertEquals(3, result.size());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Должен возвращать все задачи")
    void findAllTasks_ShouldReturnAllTasks() {
        when(taskRepository.findAll()).thenReturn(tasks);

        List<TaskDTO> result = todoService.findAllTasks();

        assertEquals(3, result.size());
        verify(taskRepository, times(1)).findAll();
    }


    @Test
    @DisplayName("Должен возвращать список всех задач")
    void findAllTasks_ShouldReturnAllTasksDTO() throws Exception {
    }

    @Test
    @DisplayName("Должен обновлять задачу")
    void updateTask_ShouldUpdateTask() {
        Task taskToUpdate = createTask(1L, 1L, "Updated Task", "Updated Desc", StatusEnum.TODO,
                LocalDateTime.now());
        when(taskRepository.save(taskToUpdate)).thenReturn(taskToUpdate);

        TaskDTO result = todoService.updateTask(taskToUpdate);

        assertEquals("Updated Task", result.getTitle());
        verify(taskRepository, times(1)).save(taskToUpdate);
    }


    @Test
    @DisplayName("Должен возвращать список всех задач с добавением новой")
    void saveTask_ShouldReturnAllTasks() throws Exception {
        Task taskWithoutStatus = createTask(4L, null, "New Task", "New Desc", null,
                LocalDateTime.now());
        taskWithoutStatus.setStatus(null);

        Status todoStatus = new Status();
        todoStatus.setId(1L);
        todoStatus.setStatus(StatusEnum.TODO);

        when(statusRepository.findByStatus(StatusEnum.TODO)).thenReturn(Optional.of(todoStatus));
        when(taskRepository.save(any(Task.class))).thenReturn(taskWithoutStatus);

        TaskDTO result = todoService.saveTask(taskWithoutStatus);

        assertNotNull(result);
        verify(statusRepository, times(1)).findByStatus(StatusEnum.TODO);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Должен возвращать список задач, которые подходят по поиску")
    void findTaskByName_ShouldReturnAllTasks() throws Exception {
        String searchTitle = "Task";
        when(taskRepository.findByTitleContainingIgnoreCase(searchTitle)).thenReturn(tasks);

        List<TaskDTO> result = todoService.findTaskByName(searchTitle);

        assertEquals(3, result.size());
        verify(taskRepository, times(1)).findByTitleContainingIgnoreCase(searchTitle);
    }

    @Test
    @DisplayName("Должен удалять задачу по ID")
    void deleteTask_ShouldDeleteTaskById() {
        Long taskId = 1L;

        doNothing().when(taskRepository).deleteById(taskId);
        todoService.deleteTask(taskId);
        verify(taskRepository, times(1)).deleteById(taskId);
    }

    private void testStatus(Long statusId, int expectedSize, String statusName) {
        List<TaskDTO> result = todoService.findAllTasksByStatus(statusId);

        assertEquals(expectedSize, result.size(),
                "Должен вернуть " + expectedSize + " задачи для статуса " + statusName);

        // Проверяем, что у всех задач правильный статус ID
        result.forEach(taskDTO ->
                assertEquals(statusId, taskDTO.getStatusId(),
                        "У всех задач должен быть статус ID: " + statusId)
        );
    }

    private Task createTask(Long taskId, Long statusId, String title, String description,
                            StatusEnum status, LocalDateTime deadline) {
        Status statusEntity = new Status();
        statusEntity.setId(statusId);
        statusEntity.setStatus(status);

        Task task = new Task();
        task.setId(taskId);
        task.setTitle(title);
        task.setDescription(description);
        task.setDeadline(deadline);
        task.setStatus(statusEntity);

        return task;
    }
}
