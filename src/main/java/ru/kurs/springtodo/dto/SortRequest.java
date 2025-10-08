package ru.kurs.springtodo.dto;

import lombok.Data;
import ru.kurs.springtodo.enums.SortDirectionEnum;
import ru.kurs.springtodo.enums.SortFieldEnum;

@Data
public class SortRequest {
    private SortFieldEnum sortField;
    private SortDirectionEnum sortDirection;
}
