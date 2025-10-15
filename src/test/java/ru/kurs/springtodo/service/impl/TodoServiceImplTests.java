package ru.kurs.springtodo.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.dto.TaskMapper;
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

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TodoServiceImpl todoService;

    private List<Task> tasks;

    private List<TaskDTO> tasksDTO;


    @BeforeEach
    public void init() {
        TaskDTO task1 = createTaskDTO(1L, 1L, "Task 1", "Description 1", StatusEnum.TODO,
                LocalDateTime.of(2025, 10, 10, 10, 0));
        TaskDTO task2 = createTaskDTO(2L, 2L, "Task 2", "Description 2", StatusEnum.IN_PROGRESS,
                LocalDateTime.of(2025, 10, 9, 9, 0));
        TaskDTO task3 = createTaskDTO(3L, 3L, "Task 3", "Description 3", StatusEnum.DONE,
                LocalDateTime.of(2025, 10, 11, 11, 0));
        this.tasksDTO = Arrays.asList(task1, task2, task3);

        Task task4 = createTask(1L, 1L, "Task 1", "Description 1", StatusEnum.TODO,
                LocalDateTime.of(2025, 10, 10, 10, 0));
        Task task5 = createTask(2L, 2L, "Task 2", "Description 2", StatusEnum.IN_PROGRESS,
                LocalDateTime.of(2025, 10, 9, 9, 0));
        Task task6 = createTask(3L, 3L, "Task 3", "Description 3", StatusEnum.DONE,
                LocalDateTime.of(2025, 10, 11, 11, 0));
        this.tasks = Arrays.asList(task4, task5, task6);
    }

    @Test
    @DisplayName("Должен возвращать задачи по статусу ID")
    void findAllTasksByStatus_ShouldReturnTasksByStatusId() {
        // given - НАСТРОЙКА МОКА ДО вызова
        when(taskRepository.findAll()).thenReturn(tasks);

        when(taskMapper.toDTO(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            TaskDTO dto = new TaskDTO();
            dto.setId(task.getId());
            dto.setTitle(task.getTitle());
            dto.setDescription(task.getDescription());
            dto.setDeadline(task.getDeadline());
            if (task.getStatus() != null) {
                dto.setStatus(task.getStatus().getStatus());
                dto.setStatusId(task.getStatus().getId());
            }
            return dto;
        });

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
        Task existingTask = tasks.get(1);

        when(taskRepository.findById(2L)).thenReturn(Optional.of(tasks.get(1)));

        TaskDTO taskToUpdateDTO = tasksDTO.get(1);
        taskToUpdateDTO.setTitle("Updated Task");
        Task taskToUpdate = tasks.get(1);
        taskToUpdate.setTitle("Updated Task");

        when(taskMapper.updateTask(existingTask, taskToUpdateDTO)).thenReturn(taskToUpdate);
        when(taskMapper.toDTO(taskToUpdate)).thenReturn(taskToUpdateDTO);
        when(taskRepository.save(taskToUpdate)).thenReturn(taskToUpdate);

        TaskDTO result = todoService.updateTask(taskToUpdateDTO);

        assertEquals("Updated Task", result.getTitle());
        verify(taskRepository, times(1)).save(taskToUpdate);
    }


    @Test
    @DisplayName("Должен возвращать список всех задач с добавением новой")
    void saveTask_ShouldReturnAllTasks() throws Exception {
        TaskDTO taskDTOWithoutStatus = tasksDTO.get(0);
        taskDTOWithoutStatus.setStatus(null);

        Task taskWithoutStatus = tasks.get(0);
        taskWithoutStatus.setStatus(null);

        Status todoStatus = new Status();
        todoStatus.setId(1L);
        todoStatus.setStatus(StatusEnum.TODO);
        when(taskMapper.toTask(taskDTOWithoutStatus)).thenReturn(taskWithoutStatus);

        when(statusRepository.findByStatus(StatusEnum.TODO)).thenReturn(Optional.of(todoStatus));
        when(taskMapper.toDTO(taskWithoutStatus)).thenReturn(taskDTOWithoutStatus);
        when(taskRepository.save(any(Task.class))).thenReturn(taskWithoutStatus);


        TaskDTO result = todoService.saveTask(taskDTOWithoutStatus);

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
        System.out.println("Before calling service, statusId: " + statusId);

        List<TaskDTO> result = todoService.findAllTasksByStatus(statusId);
        System.out.println("After calling service, statusId: " + result);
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

    private TaskDTO createTaskDTO(Long taskId, Long statusId, String title, String description,
        StatusEnum status, LocalDateTime deadline) {
        Status statusEntity = new Status();
        statusEntity.setId(statusId);
        statusEntity.setStatus(status);

        TaskDTO task = new TaskDTO();
        task.setId(taskId);
        task.setTitle(title);
        task.setDescription(description);
        task.setDeadline(deadline);
        task.setStatusId(statusEntity.getId());
        task.setStatus(statusEntity.getStatus());

        return task;
    }
}
