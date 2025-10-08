package ru.kurs.springtodo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kurs.springtodo.model.Task;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByTitleContainingIgnoreCase(String title);

}
