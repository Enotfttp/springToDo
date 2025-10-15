package ru.kurs.springtodo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.kurs.springtodo.dto.SortRequest;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.enums.SortFieldEnum;
import ru.kurs.springtodo.model.Task;
import ru.kurs.springtodo.service.TodoService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/tasks")
public class TodoController {

    private final TodoService todoService;


    @GetMapping
    public List<TaskDTO> getTasks(
            @RequestParam(required = false) SortFieldEnum sortField,
            @RequestParam(required = false, defaultValue = "ASC") SortDirectionEnum sortDirection
    ) {
        return todoService.getTasks(sortField, sortDirection);
    }

    @GetMapping("{statusId}")
    public List<TaskDTO> getTaskByTitle(@PathVariable Long statusId) {
        return todoService.findAllTasksByStatus(statusId);
    }

    @GetMapping("task_by_name/{title}")
    public List<TaskDTO> getTaskByTitle(@PathVariable String title) {
        return todoService.findTaskByName(title);
    }

    @PutMapping("task_update")
    public TaskDTO updateTask(@RequestBody TaskDTO task) {
        return todoService.updateTask(task);
    }

    @DeleteMapping("task_delete/{id}")
    public void deleteTask(@PathVariable Long id) {
        todoService.deleteTask(id);
    }
}
