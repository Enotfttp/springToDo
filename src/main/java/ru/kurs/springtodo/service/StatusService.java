package ru.kurs.springtodo.service;

import ru.kurs.springtodo.model.Status;

import java.util.List;

public interface StatusService {
    List<Status> getAllStatuses();
    void createStatus();

}
