package com.example.englishlearningapp1.data;

public class UserAnswer {
    private int taskId; // id задания
    private String answer; // ответ пользователя
    private boolean isCorrect; // флаг правильный/неправильный ответ

    // конструктор создает полностью готовый ответ: UserAnswer ua = new UserAnswer(12, "cat", true);
    public UserAnswer(int taskId, String answer, boolean isCorrect) {
        this.taskId = taskId;
        this.answer = answer;
        this.isCorrect = isCorrect;
    }

    // геттеры
    public int getTaskId() {
        return taskId;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isCorrect() {
        return isCorrect;
    }
}
