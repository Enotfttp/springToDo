package ru.kurs.springtodo.dto;

import org.springframework.stereotype.Component;
import ru.kurs.springtodo.model.Status;
import ru.kurs.springtodo.model.Task;

@Component
public class TaskMapper {


    public Task toTask(TaskDTO taskDTO) {
        Task currentTask = new Task();

        return this.updateTask(currentTask, taskDTO);
    }

    public TaskDTO toDTO(Task task) {
        TaskDTO currentTask = new TaskDTO();

        currentTask.setId(task.getId());
        currentTask.setTitle(task.getTitle());
        currentTask.setDescription(task.getDescription());
        currentTask.setDeadline(task.getDeadline());
        currentTask.setStatus(task.getStatus().getStatus());
        currentTask.setStatusId(task.getStatus().getId());

        return currentTask;
    }

    public Task updateTask(Task exsitingTask, TaskDTO taskDTO) {
        exsitingTask.setTitle(taskDTO.getTitle());
        exsitingTask.setDescription(taskDTO.getDescription());
        exsitingTask.setDeadline(taskDTO.getDeadline());

        Status status = new Status();

        status.setId(taskDTO.getStatusId());
        status.setStatus(taskDTO.getStatus());
        exsitingTask.setStatus(status);


        return exsitingTask;
    }


}
