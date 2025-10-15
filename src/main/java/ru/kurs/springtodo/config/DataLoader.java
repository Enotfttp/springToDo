package ru.kurs.springtodo.config;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.kurs.springtodo.dto.TaskDTO;
import ru.kurs.springtodo.dto.TaskMapper;
import ru.kurs.springtodo.model.Task;
import ru.kurs.springtodo.service.StatusService;
import ru.kurs.springtodo.service.impl.TodoServiceImpl;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final StatusService statusService;
    private final TodoServiceImpl todoService;
    private final TaskMapper taskMapper;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        statusService.createStatus();

        TaskDTO firstTask = new TaskDTO();
        firstTask.setTitle("First Task");
        firstTask.setDescription("First Task");
        firstTask.setDeadline(LocalDateTime.of(2025,10,10, 10,10));
        TaskDTO secondtTask = new TaskDTO();
        secondtTask.setTitle("Second Task");
        secondtTask.setDescription("Second Task");
        secondtTask.setDeadline(LocalDateTime.of(2025,9,9, 9,9));

        todoService.saveTask(firstTask);
        todoService.saveTask(secondtTask);
        System.out.println("Задачи успешно созданы");
    }
}
