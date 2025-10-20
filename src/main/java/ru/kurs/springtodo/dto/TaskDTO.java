package ru.kurs.springtodo.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import ru.kurs.springtodo.enums.StatusEnum;

import java.time.LocalDateTime;

@Data
public class TaskDTO {
  @NotNull(message ="Id не может быть null")
  private Long id;

  @NotBlank(message = "Название не может быть null")
  private String title;

  @NotBlank(message = "Описание не может быть null")
  private String description;

  @NotNull(message = "Время не может быть null")
  private LocalDateTime deadline;

  @NotBlank(message = "Статус не может быть null")
  private StatusEnum status;

  @NotNull(message = "Id статуса не может быть null")
  private Long statusId;
}

