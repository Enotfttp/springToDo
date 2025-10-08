package ru.kurs.springtodo.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Entity
@Table(name="task")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="status_id")
    private Status status;

    @Column(nullable=false)
    private String title;

    private String description;

    @Column(nullable=false)
    private LocalDateTime deadline;
}
