package ru.kurs.springtodo.service;

import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.enums.SortFieldEnum;

import java.util.List;

public interface TodoService {
    List<TaskDTO> findAllTasksByStatus(Long statusId);
    List<TaskDTO> getTasks(SortFieldEnum sortField, SortDirectionEnum sortDirection);
    TaskDTO updateTask(TaskDTO task);
    TaskDTO saveTask(TaskDTO task);
    List<TaskDTO> findTaskByName(String title);
    void deleteTask(Long id);
}
