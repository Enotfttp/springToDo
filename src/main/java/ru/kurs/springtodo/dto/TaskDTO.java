package ru.kurs.springtodo.dto;

import lombok.Data;
import ru.kurs.springtodo.enums.StatusEnum;
import ru.kurs.springtodo.model.Task;

import java.time.LocalDateTime;

@Data
public class TaskDTO {
  private Long id;
  private String title;
  private String description;
  private LocalDateTime deadline;
  private StatusEnum status;
  private Long statusId;     // только ID статуса

  public TaskDTO(Task task) {
      this.id = task.getId();
      this.title = task.getTitle();
      this.description = task.getDescription();
      this.deadline = task.getDeadline();
      this.status = task.getStatus() != null ? task.getStatus().getStatus() : null;
      this.statusId = task.getStatus() != null ? task.getStatus().getId() : null;
  }
}
