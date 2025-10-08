package ru.kurs.springtodo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.kurs.springtodo.dto.SortRequest;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.enums.SortFieldEnum;
import ru.kurs.springtodo.model.Task;
import ru.kurs.springtodo.service.TodoService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/tasks")
public class TodoController {

    private final TodoService todoService;

    @PostMapping
    public List<TaskDTO> getTasks(@RequestBody(required = false) SortRequest sortRequest) {
        if(sortRequest == null || sortRequest.getSortField() == null)  return todoService.findAllTasks();
        if(sortRequest.getSortField().equals(SortFieldEnum.STATUS)){
            return todoService.sortTasksByStatus(sortRequest.getSortDirection());
        }
        return todoService.sortTasksByDeadline(sortRequest.getSortDirection());
    }

    @GetMapping("task_by_status/{status_id}")
    public List<TaskDTO> getTaskByTitle(@PathVariable Long status_id) {
        return todoService.findAllTasksByStatus(status_id);
    }

    @GetMapping("task_by_name/{title}")
    public List<TaskDTO> getTaskByTitle(@PathVariable String title) {
        return todoService.findTaskByName(title);
    }

    @PutMapping("task_update")
    public TaskDTO updateTask(@RequestBody Task task) {
        return todoService.updateTask(task);
    }

    @DeleteMapping("task_delete/{id}")
    public void deleteTask(@PathVariable Long id) {
        todoService.deleteTask(id);
    }
}
