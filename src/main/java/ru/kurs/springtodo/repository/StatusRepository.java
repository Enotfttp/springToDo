package ru.kurs.springtodo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kurs.springtodo.enums.StatusEnum;
import ru.kurs.springtodo.model.Status;

import java.util.Optional;

public interface StatusRepository extends JpaRepository<Status, Long> {
    boolean existsByStatus(StatusEnum status);

    Optional<Object> findByStatus(StatusEnum statusEnum);
}
