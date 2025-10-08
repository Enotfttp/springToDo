package ru.kurs.springtodo.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kurs.springtodo.enums.StatusEnum;
import ru.kurs.springtodo.model.Status;
import ru.kurs.springtodo.repository.StatusRepository;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatusServiceImplTests {

    @Mock
    private StatusRepository statusRepository;

    @InjectMocks
    private StatusServiceImpl statusService;

    @Test
    @DisplayName("Должен вернуть все статусы из базы данных")
    void getAllStatuses_ShouldReturnAllStatusesFromDatabase() {
        // Arrange - создаем тестовые данные
        Status statusFirst = new Status();
        statusFirst.setStatus(StatusEnum.TODO);
        statusFirst.setId(1L);

        Status statusSecond = new Status();
        statusSecond.setStatus(StatusEnum.IN_PROGRESS);
        statusSecond.setId(2L);

        Status statusThird = new Status();
        statusThird.setStatus(StatusEnum.DONE);
        statusThird.setId(3L);

        List<Status> expectedStatuses = Arrays.asList(statusFirst, statusSecond, statusThird);

        // Настраиваем mock - когда вызовут findAll, вернуть наш список
        when(statusRepository.findAll()).thenReturn(expectedStatuses);

        // Act - вызываем ТОЛЬКО метод получения статусов
        List<Status> actualStatuses = statusService.getAllStatuses();

        // Assert - проверяем результат
        assertNotNull(actualStatuses, "Список статусов не должен быть null");
        assertEquals(3, actualStatuses.size(), "Должно вернуться 3 статуса");

        // Проверяем конкретные статусы
        assertEquals(StatusEnum.TODO, actualStatuses.get(0).getStatus());
        assertEquals(StatusEnum.IN_PROGRESS, actualStatuses.get(1).getStatus());
        assertEquals(StatusEnum.DONE, actualStatuses.get(2).getStatus());

        // Проверяем, что метод findAll был вызван ровно один раз
        verify(statusRepository, times(1)).findAll();

        // Убеждаемся, что save НЕ вызывался в этом тесте
        verify(statusRepository, never()).save(any(Status.class));
        verify(statusRepository, never()).existsByStatus(any(StatusEnum.class));
        verify(statusRepository, never()).count();
    }

    @Test
    @DisplayName("Должен создать все статусы из enum")
    void createStatus_ShouldCreateAllStatusesFromEnum() {
        // Arrange - настраиваем mock так, чтобы все статусы считались отсутствующими
        when(statusRepository.existsByStatus(any(StatusEnum.class))).thenReturn(false);

        // Act - вызываем метод создания статусов
        statusService.createStatus();

        // Assert - проверяем, что save был вызван для каждого значения enum
        verify(statusRepository, times(StatusEnum.values().length)).save(any(Status.class));

        // Проверяем, что создаются именно нужные статусы
        verify(statusRepository).save(argThat(status ->
                status.getStatus() == StatusEnum.TODO && status.getId() == null
        ));
        verify(statusRepository).save(argThat(status ->
                status.getStatus() == StatusEnum.IN_PROGRESS && status.getId() == null
        ));
        verify(statusRepository).save(argThat(status ->
                status.getStatus() == StatusEnum.DONE && status.getId() == null
        ));

        // Проверяем, что existsByStatus вызывался для каждого статуса
        verify(statusRepository, times(StatusEnum.values().length)).existsByStatus(any(StatusEnum.class));

        // Убеждаемся, что findAll НЕ вызывался в этом тесте
        verify(statusRepository, never()).findAll();
        verify(statusRepository, never()).count();
    }

    @Test
    @DisplayName("Не должен создавать статусы, если они уже существуют")
    void createStatus_WhenStatusesExist_ShouldNotCreateDuplicates() {
        // Arrange - настраиваем mock так, чтобы КАЖДЫЙ статус считался существующим
        when(statusRepository.existsByStatus(StatusEnum.TODO)).thenReturn(true);
        when(statusRepository.existsByStatus(StatusEnum.IN_PROGRESS)).thenReturn(true);
        when(statusRepository.existsByStatus(StatusEnum.DONE)).thenReturn(true);

        // Act
        statusService.createStatus();

        // Assert - save не должен вызываться вообще
        verify(statusRepository, never()).save(any(Status.class));

        // Но existsByStatus должен вызываться для каждого статуса
        verify(statusRepository, times(1)).existsByStatus(StatusEnum.TODO);
        verify(statusRepository, times(1)).existsByStatus(StatusEnum.IN_PROGRESS);
        verify(statusRepository, times(1)).existsByStatus(StatusEnum.DONE);
    }
    @Test
    @DisplayName("Должен вернуть пустой список когда статусов нет в базе")
    void getAllStatuses_WhenNoStatuses_ShouldReturnEmptyList() {
        // Arrange
        when(statusRepository.findAll()).thenReturn(List.of());

        // Act
        List<Status> actualStatuses = statusService.getAllStatuses();

        // Assert
        assertNotNull(actualStatuses);
        assertTrue(actualStatuses.isEmpty());
        verify(statusRepository, times(1)).findAll();
    }
}