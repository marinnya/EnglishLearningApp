package com.example.englishlearningapp1.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.englishlearningapp1.data.dao.LevelDao;
import com.example.englishlearningapp1.data.dao.SentenceDao;
import com.example.englishlearningapp1.data.dao.TrainingResultDao;
import com.example.englishlearningapp1.data.dao.WordDao;
import com.example.englishlearningapp1.data.entity.TrainingResultEntity;
import com.example.englishlearningapp1.data.entity.WordEntity;
import com.example.englishlearningapp1.data.entity.SentenceEntity;
import com.example.englishlearningapp1.data.entity.LevelEntity;

// какие таблицы будут в базе, версия для миграций,отключаем экспорт схема БД в файл
@Database(
        entities = {
                WordEntity.class,
                SentenceEntity.class,
                TrainingResultEntity.class,
                LevelEntity.class
        },
        version = 4,
        exportSchema = false
)

public abstract class AppDatabase extends RoomDatabase {

    // static один экземпляр на всё приложение, volatile гарантирует корректную работу в многопоточности
    private static volatile AppDatabase INSTANCE;

    // dao-методы
    public abstract WordDao wordDao();
    public abstract SentenceDao sentenceDao();
    public abstract TrainingResultDao trainingResultDao();
    public abstract LevelDao levelDao();


    // метод получения базы данных
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) { // если база еще не создана
            synchronized (AppDatabase.class) { // блокирует доступ для других потоков (защита от создания некольких экземпляров)
                if (INSTANCE == null) { // создаем БД
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "english_learning_db"
                            )
                            // При несовпадении схемы Room удаляет старую базу и создаёт новую
                            .fallbackToDestructiveMigration()
                            .build(); // создает объект БД
                }
            }
        }
        return INSTANCE; // возвращает один и тот же объект базы
    }
}
