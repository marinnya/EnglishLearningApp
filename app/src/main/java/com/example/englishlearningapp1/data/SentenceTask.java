package com.example.englishlearningapp1.data;

import java.util.List;

// SentenceTask наследуется от Task
public class SentenceTask extends Task {

    private String russianText;          // русский текст предложения для показа пользователю
    private List<String> words;          // правильный порядок английских слов ["I", "love", "learning", "English"]
    private List<String> userOrder;      // порядок, который составил пользователь

    // конструктор
    public SentenceTask(int id, String russianText, Level level, List<String> words) {
        // вызывает конструктор Task, указываем тип задания и текст
        super(id, TaskType.SENTENCE, russianText, level);
        this.russianText = russianText;
        this.words = words;
        this.userOrder = null;
    }

    // Геттеры
    // для вывода перевода предложения UI
    public String getRussianText() {
        return russianText;
    }

    // UI получает слова и перемешивает перед показом пользователю
    public List<String> getWords() {
        return words;
    }

    // для получения порядка пользователя
    public List<String> getUserOrder() {
        return userOrder;
    }

    // для ответа, UI передаёт порядок слов, ViewModel сохраняет его
    public void setUserOrder(List<String> userOrder) {
        this.userOrder = userOrder;
    }

    // Переопределяем метод для проверки из Task
    @Override
    public boolean isCorrect() {
        if (userOrder == null) return false; // если пользователь не ответил, считаем ответ неправильным
        if (userOrder.size() != words.size()) return false; // защита от пропущенных и лишних слов
        for (int i = 0; i < words.size(); i++) { // проходим по всем словам по порядку
            if (!words.get(i).equals(userOrder.get(i))) return false; // если хотя бы одно слово не сопадло, то false
        }
        return true; // иначе true
    }
}

