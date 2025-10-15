package ru.kurs.springtodo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.kurs.springtodo.enums.StatusEnum;

import java.time.LocalDateTime;

@Data
public class TaskDTO {
  private Long id;
  private String title;
  private String description;
  private LocalDateTime deadline;
  private StatusEnum status;
  private Long statusId;     // только ID статуса

}
