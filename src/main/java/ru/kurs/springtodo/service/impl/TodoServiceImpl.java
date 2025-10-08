package ru.kurs.springtodo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.enums.StatusEnum;
import ru.kurs.springtodo.model.Status;
import ru.kurs.springtodo.model.Task;
import ru.kurs.springtodo.repository.StatusRepository;
import ru.kurs.springtodo.repository.TaskRepository;
import ru.kurs.springtodo.service.TodoService;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {
    private final TaskRepository taskRepository;
    private final StatusRepository statusRepository;

    @Override
    public List<TaskDTO> findAllTasksByStatus(Long statusId) {
        return taskRepository.findAll()
                .stream()
                .filter(task->task.getStatus().getId().equals(statusId))
                .map(TaskDTO::new)
                .toList();
    }

    @Override
    public List<TaskDTO> sortTasksByDeadline(SortDirectionEnum sortParam) {
        if(sortParam.equals(SortDirectionEnum.ASC)){
            return taskRepository.findAll()
                    .stream()
                    .sorted(Comparator.comparing(Task::getDeadline))
                    .map(TaskDTO::new)
                    .toList();
        }
        return taskRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Task::getDeadline).reversed())
                .map(TaskDTO::new)
                .toList();

    }

    @Override
    public List<TaskDTO> sortTasksByStatus(SortDirectionEnum sortParam) {
        Comparator<Task> statusComparator = Comparator.comparing(
                task -> task.getStatus().getStatus()
        );

        if(sortParam.equals(SortDirectionEnum.ASC)){
            return taskRepository.findAll()
                    .stream()
                    .sorted(statusComparator)
                    .map(TaskDTO::new)
                    .toList();
        }
        return taskRepository.findAll()
                .stream()
                .sorted(statusComparator.reversed())
                .map(TaskDTO::new)
                .toList();

    }

    @Override
    public List<TaskDTO> findAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(TaskDTO::new)
                .toList();
    }

    @Override
    public TaskDTO updateTask(Task task) {
        Task updatedTask = taskRepository.save(task);
        return new TaskDTO(updatedTask);
    }

    @Override
    public TaskDTO saveTask(Task task) {
        if(task.getStatus() == null){
            Status todoStatus = (Status) statusRepository
                    .findByStatus(StatusEnum.TODO)
                    .orElseThrow(() -> new RuntimeException("Статус TODO не найден"));
            task.setStatus(todoStatus);
        }
        Task savedTask = taskRepository.save(task);

        return new TaskDTO(savedTask);
    }

    @Override
    public List<TaskDTO> findTaskByName(String title) {
        return taskRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(TaskDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}
