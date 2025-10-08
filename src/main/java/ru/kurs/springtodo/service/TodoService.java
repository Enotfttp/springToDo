package ru.kurs.springtodo.service;

import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.model.Task;

import java.util.List;

public interface TodoService {
    List<TaskDTO> findAllTasks();
    List<TaskDTO> findAllTasksByStatus(Long statusId);
    List<TaskDTO> sortTasksByDeadline(SortDirectionEnum sortParam);
    List<TaskDTO> sortTasksByStatus(SortDirectionEnum sortParam);
    TaskDTO updateTask(Task task);
    TaskDTO saveTask(Task task);
    List<TaskDTO> findTaskByName(String title);
    void deleteTask(Long id);
}
