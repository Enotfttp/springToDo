package ru.kurs.springtodo.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kurs.springtodo.enums.StatusEnum;
import ru.kurs.springtodo.model.Status;
import ru.kurs.springtodo.repository.StatusRepository;
import ru.kurs.springtodo.service.StatusService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StatusServiceImpl implements StatusService {

    private final StatusRepository statusRepository;

    @Override
    public List<Status> getAllStatuses() {
        return statusRepository.findAll();
    }

    @Override
    @Transactional
    public List<Status> createStatus() {
        for (StatusEnum statusEnum : StatusEnum.values()) {
            if (!statusRepository.existsByStatus(statusEnum)) {
                Status statusEntity = new Status();
                statusEntity.setStatus(statusEnum);
                statusRepository.save(statusEntity);
                System.out.println("Создан статус: " + statusEnum);
            } else {
                System.out.println("Статус уже существует: " + statusEnum);
            }
        }
        return this.getAllStatuses();
    }
}
