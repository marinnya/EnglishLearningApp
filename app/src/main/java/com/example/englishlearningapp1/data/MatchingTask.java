package com.example.englishlearningapp1.data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// MatchingTask наследуется от Task
public class MatchingTask extends Task {

    // поля класса
    private List<String> englishWords; // список англ. слов (левая колонка)
    private List<String> russianWords; // список рус. слов (правая колонка)
    private Map<String, String> correctPairs; // правильные соответствия {"cat"   -> "кот", "dog"   -> "собака", "house" -> "дом"}
    private Map<String, String> userPairs; // соотвествия, выбранные пользователем

    // конструктор
    public MatchingTask(
            int id,
            Level level,
            List<String> englishWords,
            List<String> russianWords,
            Map<String, String> correctPairs
    ) {
        // вызывает конструктор Task, указываем тип задания и задаем его текст
        super(id, TaskType.MATCHING, "Сопоставьте английские слова с переводом", level);
        this.englishWords = englishWords;
        this.russianWords = russianWords;
        this.correctPairs = correctPairs;
        this.userPairs = new HashMap<>();
    }

    // Геттеры

    // для получения английских слов (левая колонка)
    public List<String> getEnglishWords() {
        return englishWords;
    }

    // для получения русских слов (правая колонка)
    public List<String> getRussianWords() {
        return russianWords;
    }

    // для получения корректных пар (для проверки ответа)
    public Map<String, String> getCorrectPairs() {
        return correctPairs;
    }

    // для получения ответа пользователя
    public Map<String, String> getUserPairs() {
        return userPairs;
    }

    // UI собирает выбор пользователя и передает сюда
    public void setUserPairs(Map<String, String> userPairs) {
        this.userPairs = userPairs;
    }

    // переопределяем метод проверки из Task, Map.equals() проверяет, одинаковые ли ключи и значения у пар
    @Override
    public boolean isCorrect() {
        // Проверяем, совпадают ли все пары
        return correctPairs.equals(userPairs);
    }

}
