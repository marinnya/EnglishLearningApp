package com.example.englishlearningapp1.data;

// конкретный тип задания наследуется от абстрактного Task
// YesNoTask наследуется от Task
public class YesNoTask extends Task {

    private final String word; // слово, которое показывается пользователю (нельзя изменить после создания)
    private final String translation; // перевод слова
    private final boolean correctAnswer; // правильный ответ задания (да/нет)
    private boolean userAnswer; // ответ пользователя

    // конструктор, при создании задания сразу задаются: id задания, уровень, слово, перевод, правильный ответ
    public YesNoTask(
            int id,
            Level level,
            String word,
            String translation,
            boolean correctAnswer
    ) {
        // вызов конструктора родителя
        super(id, TaskType.YES_NO, "", level);
        // инициализация полей
        this.word = word;
        this.translation = translation;
        this.correctAnswer = correctAnswer;
    }

    // геттеры
    public String getWord() {
        return word;
    } // для получения англ слова

    public String getTranslation() {
        return translation;
    } // для получения рус. слова

    public boolean getCorrectAnswer() {
        return correctAnswer;
    } // для получения корректного ответа

    // для установки ответа пользователя UI (true/false)
    public void setUserAnswer(boolean userAnswer) {
        this.userAnswer = userAnswer;
    }

    // переопределяем метод проверки из Task
    @Override
    public boolean isCorrect() {
        return userAnswer == correctAnswer;
    }
}
