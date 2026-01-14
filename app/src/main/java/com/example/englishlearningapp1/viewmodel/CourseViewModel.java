package com.example.englishlearningapp1.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.englishlearningapp1.data.Level;
import com.example.englishlearningapp1.data.MatchingTask;
import com.example.englishlearningapp1.data.SentenceTask;
import com.example.englishlearningapp1.data.Task;
import com.example.englishlearningapp1.data.TaskType;
import com.example.englishlearningapp1.data.UserAnswer;
import com.example.englishlearningapp1.data.YesNoTask;
import com.example.englishlearningapp1.data.dao.LevelDao;
import com.example.englishlearningapp1.data.dao.SentenceDao;
import com.example.englishlearningapp1.data.dao.WordDao;
import com.example.englishlearningapp1.data.database.AppDatabase;
import com.example.englishlearningapp1.data.entity.LevelEntity;
import com.example.englishlearningapp1.data.entity.SentenceEntity;
import com.example.englishlearningapp1.data.entity.TrainingResultEntity;
import com.example.englishlearningapp1.data.entity.WordEntity;
import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Создаёт ViewModel, привязанную к жизненному циклу Activity
public class CourseViewModel extends AndroidViewModel {

    // поля класса
    private final Application application; // Глобальный Context приложения

    // фоновый поток (Room нельзя вызывать в UI-потоке, все операции с БД идут сюда)
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private List<Task> tasks = new ArrayList<>(); // список всех заданий текущего курса
    private int currentIndex = 0; // идекс текущего задания в списке tasks
    private int taskIdCounter = 0; // счетчик id заданий (чтобы id не повторялись)
    private Level userLevel = Level.ELEMENTARY; // текущий уровень пользователя
    private TaskType lastStartedType = null; // тип последнего запущенного курса
    private boolean wasMarathon = false; // флаг: был ли последний курс марафоном
    private final List<UserAnswer> history = new ArrayList<>(); // история ответов пользователя за курс (id задания, ответ пользователя, правильно/нет)
    private final MutableLiveData<Task> currentTaskLiveData = new MutableLiveData<>();

    // конструктор
    public CourseViewModel(@NonNull Application application) {
        super(application);
        this.application = application;
    }

    // бытрый доступ к WordDao
    private WordDao getDao() {
        return AppDatabase.getDatabase(application).wordDao();
    }

    // меняет текущий уровень пользователя
    public void setLevel(Level level) {
        userLevel = level;
    }

    // Получение enum уровня
    public Level getUserLevel() {
        return userLevel;
    }

    // Получение enum уровня (для UI)
    public Level getLevel() {
        return userLevel;
    }

    // Получение уровня в виде строки (для Room)
    /*public String getLevelString() {
        return userLevel.name(); // "BEGINNER", "ELEMENTARY", "INTERMEDIATE"
    }*/

    public int getUserLevelId() {
        return userLevel.getId();
    }



    // возвращает тип последнего курса
    public TaskType getLastStartedType() {
        return lastStartedType;
    }

    // UI получает только чтение, без права изменения (защита, UI не может сломать данные)
    public LiveData<Task> getCurrentTaskLiveData() {
        return currentTaskLiveData;
    }

    // возвращает текущее задание, чтобы не упасть с IndexOutOfBoundsException, когда курс закончился
    public Task getCurrentTask() {
        if (currentIndex >= tasks.size()) return null;
        return tasks.get(currentIndex);
    }

    // метод для перехода к следующему заданию
    public void nextTask() {
        currentIndex++; // увеличиваем индекс
        if (currentIndex >= tasks.size()) { // проверяем, закончился ли курс
            // курс завершён — определяем режим
            String mode; // Строка, которая пойдёт в статистику (Room)
            if (wasMarathon) { // если был марафон
                mode = "Марафон";
            } else if (lastStartedType != null) { // если обычный режим
                mode = lastStartedType.name();
            } else { // защита от ошибок, чтобы в БД не было NULL
                mode = "UNKNOWN";
            }

            saveResult(mode); // сохраняем результат

            // уведомляем UI, что курс завершен (null = "курс окончен")
            currentTaskLiveData.postValue(null);
        } else {
            currentTaskLiveData.postValue(getCurrentTask()); // если курс не завершен, берем следующее задание
        }
    }

    // проверка ответа
    public void submitAnswer(Object answer) {
        // получаем текущее задание
        Task task = getCurrentTask();
        if (task == null) return;

        // переменные ответа
        boolean correct = false; // правильно/нет
        String userAnswerStr = ""; // ответ в виде строки

        // если YES/NO задание
        if (task instanceof YesNoTask) { // является ли текущее задание заданием типа Yes / No
            boolean ua = (Boolean) answer; // приводим Object (ответ пользователя) к Boolean для Yes/No
            YesNoTask t = (YesNoTask) task; // приводим Task к YesNoTask
            t.setUserAnswer(ua); // сохраняет ответ пользователя внутрь задания
            correct = t.isCorrect(); // вызываем метод isCorrect()
            userAnswerStr = Boolean.toString(ua); // превращаем true/false в строку

            // если SENTENCE задание
        } else if (task instanceof SentenceTask) {
            List<String> ua = (List<String>) answer; // порядок слов от пользователя
            SentenceTask t = (SentenceTask) task;
            t.setUserOrder(ua);       // сохраняем ответ
            correct = t.isCorrect();  // проверяем правильность
            userAnswerStr = String.join(" ", ua); // для истории

            // если MATCHING задание
        } else if (task instanceof MatchingTask) {
            @SuppressWarnings("unchecked")
            HashMap<String, String> ua = (HashMap<String, String>) answer;
            MatchingTask t = (MatchingTask) task;
            t.setUserPairs(ua);       // сохраняем ответ
            correct = t.isCorrect();  // проверяем правильность
            userAnswerStr = ua.toString();
        }

        // добавляем запись в историю
        history.add(new UserAnswer(task.getId(), userAnswerStr, correct));
        nextTask(); // переходим к следующему заданию
    }

    // Words
    public void loadWordsIfEmpty() {
        executor.execute(() -> {
            WordDao dao = getDao();
            if (dao.getAllWordsByLevelId(1).isEmpty()){
                try {
                    InputStreamReader reader =
                            new InputStreamReader(application.getAssets().open("words.json"));
                    WordEntity[] words =
                            new Gson().fromJson(reader, WordEntity[].class);
                    dao.insertAll(Arrays.asList(words));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }


    public void loadLevelsIfEmpty() {
        executor.execute(() -> {
            LevelDao dao = AppDatabase.getDatabase(application).levelDao();

            if (dao.getAllLevels().isEmpty()) {
                List<LevelEntity> levels = Arrays.asList(
                        new LevelEntity(1, "ELEMENTARY"),
                        new LevelEntity(2, "INTERMEDIATE"),
                        new LevelEntity(3, "ADVANCED")
                );
                dao.insertAll(levels);
            }
        });
    }


    private void loadSentencesIfEmpty() {
        SentenceDao dao = AppDatabase.getDatabase(application).sentenceDao();
        if (dao.getAllSentences().isEmpty()) {
            try {
                InputStreamReader reader =
                        new InputStreamReader(application.getAssets().open("sentences.json"));
                SentenceEntity[] sentences =
                        new Gson().fromJson(reader, SentenceEntity[].class);
                dao.insertAll(Arrays.asList(sentences));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Task generators
    public void startTaskType(TaskType type) {
        lastStartedType = type;
        wasMarathon = false;

        executor.execute(() -> {
            taskIdCounter = 0; // сбрасываем id
            WordDao dao = getDao();
            List<Task> generated = new ArrayList<>();

            switch (type) {

                case YES_NO:
                    generated.addAll(generateYesNoTasks(5, dao));
                    break;

                case MATCHING:
                    for (int i = 0; i < 5; i++) {
                        generated.add(generateMatchingTask(dao, userLevel, 3));
                    }
                    break;

                case SENTENCE:
                    generated.addAll(generateSentenceTasks(5));
                    break;
            }

            tasks = generated;
            currentIndex = 0;
            currentTaskLiveData.postValue(getCurrentTask());
        });
    }

    public void startMarathon() {
        lastStartedType = null;
        wasMarathon = true;

        executor.execute(() -> {
            taskIdCounter = 0;
            WordDao dao = getDao();
            List<Task> generated = new ArrayList<>();

            // 2 задания YES/NO
            generated.addAll(generateYesNoTasks(2, dao));

            // 2 задания MATCHING
            for (int i = 0; i < 2; i++) {
                generated.add(generateMatchingTask(dao, userLevel, 3));
            }

            // 2 задания SENTENCE
            generated.addAll(generateSentenceTasks(2));

            tasks = generated;
            currentIndex = 0;
            currentTaskLiveData.postValue(getCurrentTask());
        });
    }

    // Generators
    private List<Task> generateYesNoTasks(int count, WordDao dao) {
        List<Task> list = new ArrayList<>();
        List<WordEntity> words = dao.getRandomWords(getUserLevelId(), count);

        Random random = new Random();

        for (WordEntity w : words) {
            boolean correct = random.nextBoolean();
            String shownTranslation =
                    correct ? w.getRussian() : getRandomWrongTranslation(dao, w.getRussian());

            list.add(new YesNoTask(
                    taskIdCounter++,
                    userLevel,
                    w.getEnglish(),
                    shownTranslation,
                    correct
            ));
        }
        return list;
    }

    private List<Task> generateSentenceTasks(int count) {
        loadSentencesIfEmpty();
        SentenceDao dao = AppDatabase.getDatabase(application).sentenceDao();
        List<Task> list = new ArrayList<>();

        List<SentenceEntity> sentences =
                dao.getRandomSentences(getUserLevelId(), count);

        for (SentenceEntity s : sentences) {
            if (s.getEnglishText() == null || s.getEnglishText().isEmpty()) continue;

            List<String> words =
                    Arrays.asList(s.getEnglishText().trim().split("\\s+"));

            list.add(new SentenceTask(
                    taskIdCounter++,
                    s.getRussianText(),
                    userLevel,
                    words
            ));
        }
        return list;
    }

    private MatchingTask generateMatchingTask(WordDao dao, Level level, int count) {

        List<WordEntity> words =
                dao.getRandomWords(level.getId(), count);

        List<String> eng = new ArrayList<>();
        List<String> rus = new ArrayList<>();
        HashMap<String, String> pairs = new HashMap<>();

        for (WordEntity w : words) {
            eng.add(w.getEnglish());
            rus.add(w.getRussian());
            pairs.put(w.getEnglish(), w.getRussian());
        }

        Collections.shuffle(rus);

        return new MatchingTask(
                taskIdCounter++,
                level,
                eng,
                rus,
                pairs
        );
    }


    private String getRandomWrongTranslation(WordDao dao, String correctRussian) {
        List<WordEntity> words = dao.getRandomWords(getUserLevelId(), 5);
        for (WordEntity w : words) {
            if (!w.getRussian().equals(correctRussian)) {
                return w.getRussian();
            }
        }
        return correctRussian;
    }

    // Results
    public int getResultPercent() {
        if (history.isEmpty()) return 0;

        int correct = 0;
        for (UserAnswer ua : history) {
            if (ua.isCorrect()) correct++;
        }
        return (correct * 100) / history.size();
    }

    public List<UserAnswer> getHistory() {
        return new ArrayList<>(history);
    }

    public void reset() {
        tasks.clear();
        history.clear();
        currentIndex = 0;
    }

    public void restartLastCourse() {
        reset();
        if (wasMarathon) {
            startMarathon();
        } else if (lastStartedType != null) {
            startTaskType(lastStartedType);
        }
    }

    public void saveResult(String mode) {
        int percent = getResultPercent();
        TrainingResultEntity result = new TrainingResultEntity(
                percent,
                mode,
                getUserLevelId()
        );

        executor.execute(() -> {
            AppDatabase.getDatabase(application)
                    .trainingResultDao()
                    .insert(result);
        });
    }
}


