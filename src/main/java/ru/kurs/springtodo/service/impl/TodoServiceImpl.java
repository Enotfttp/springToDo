package ru.kurs.springtodo.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.dto.TaskMapper;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.enums.SortFieldEnum;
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
    private final TaskMapper taskMapper;

@Override
    public List<TaskDTO> getTasks(SortFieldEnum sortField, SortDirectionEnum sortDirection) {
        if(sortField.equals(SortFieldEnum.STATUS)) return this.sortTasksByStatus(sortDirection);
        if(sortField.equals(SortFieldEnum.DATE_TIME)) return this.sortTasksByDeadline(sortDirection);
        return this.findAllTasks();
    }

    @Override
    public List<TaskDTO> findAllTasksByStatus(Long statusId) {
        return taskRepository.findAll()
                .stream()
                .filter(task->task.getStatus().getId().equals(statusId))
                .map(taskMapper::toDTO)
                .toList();
    }

    public List<TaskDTO> sortTasksByDeadline(SortDirectionEnum sortParam) {
        if(sortParam.equals(SortDirectionEnum.ASC)){
            return taskRepository.findAll()
                    .stream()
                    .sorted(Comparator.comparing(Task::getDeadline))
                    .map(taskMapper::toDTO)
                    .toList();
        }
        return taskRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Task::getDeadline).reversed())
                .map(taskMapper::toDTO)
                .toList();

    }

    public List<TaskDTO> sortTasksByStatus(SortDirectionEnum sortParam) {
        Comparator<Task> statusComparator = Comparator.comparing(
                task -> task.getStatus().getStatus()
        );

        if(sortParam.equals(SortDirectionEnum.ASC)){
            return taskRepository.findAll()
                    .stream()
                    .sorted(statusComparator)
                    .map(taskMapper::toDTO)
                    .toList();
        }
        return taskRepository.findAll()
                .stream()
                .sorted(statusComparator.reversed())
                .map(taskMapper::toDTO)
                .toList();

    }

    public List<TaskDTO> findAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(taskMapper::toDTO)
                .toList();
    }

    @Override
    public TaskDTO updateTask(TaskDTO taskDTO) {
        Task exsitingTask = taskRepository.findById(taskDTO.getId()).orElseThrow(()-> new EntityNotFoundException("Задача не найдена"));

        Task task = taskMapper.updateTask(exsitingTask, taskDTO);
        Task updatedTask = taskRepository.save(task);

        return taskMapper.toDTO(updatedTask);
    }

    @Override
    public TaskDTO saveTask(TaskDTO taskDTO) {
        Task task = taskMapper.toTask(taskDTO);

        if(taskDTO.getStatus() == null){
            Status todoStatus = statusRepository
                    .findByStatus(StatusEnum.TODO)
                    .orElseThrow(() -> new RuntimeException("Статус TODO не найден"));

            task.setStatus(todoStatus);
        }
        Task savedTask = taskRepository.save(task);

        return taskMapper.toDTO(savedTask);
    }

    @Override
    public List<TaskDTO> findTaskByName(String title) {
        return taskRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(taskMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}
