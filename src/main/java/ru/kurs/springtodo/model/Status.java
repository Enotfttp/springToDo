package ru.kurs.springtodo.model;

import jakarta.persistence.*;
import lombok.Data;
import ru.kurs.springtodo.enums.StatusEnum;

@Data
@Entity
@Table(name="status")
public class Status {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private StatusEnum status = StatusEnum.TODO;

    // Геттер для отображаемого имени
    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : null;
    }
}
