package com.example.englishlearningapp1.data;


// абстрактный класс
public abstract class Task {
    protected int id; // id задания (статистика + к чему относится ответ?)
    protected TaskType type; // тип задания (какой экран показать?)
    protected String question; // текст вопроса
    protected Level level; // уровень сложности (фильтрация заданий)

    //конструктор
    public Task(int id, TaskType type, String question, Level level) { // обязательные параметры
        // инициализация полей
        this.id = id;
        this.type = type;
        this.question = question;
        this.level = level;
    }

    // геттеры
    public int getId() {
        return id;
    }

    public TaskType getType() {
        return type;
    }

    public String getQuestion() {
        return question;
    }

    public Level getLevel() {
        return level;
    }

    // Абстрактный метод, у каждого типа задания своя проверка
    public abstract boolean isCorrect();

}
