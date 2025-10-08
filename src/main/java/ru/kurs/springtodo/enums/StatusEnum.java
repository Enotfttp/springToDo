package ru.kurs.springtodo.enums;

public enum StatusEnum {
    TODO,
    IN_PROGRESS,
    DONE;

    // Опционально: метод для красивого отображения
    public String getDisplayName() {
        switch (this) {
            case TODO: return "К выполнению";
            case IN_PROGRESS: return "В работе";
            case DONE: return "Выполнено";
            default: return this.name();
        }
    }
}
