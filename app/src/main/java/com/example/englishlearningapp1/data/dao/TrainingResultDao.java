package com.example.englishlearningapp1.data.dao;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishlearningapp1.data.entity.TrainingResultEntity;

import java.util.List;

// Dao - класс для работы с БД
@Dao
public interface TrainingResultDao {

    // @Insert - Room автоматически создаёт SQL для вставки результатов
    @Insert
    void insert(TrainingResultEntity result); // одна строка таблицы: percent, mode, level, timestamp

    // лучшие результаты (:level - параметр метода, getTopResultsByLevel("BEGINNER")), 3 лучших результата
    @Query(
            "SELECT * FROM training_results " +
                    "WHERE levelId = :levelId " +
                    "ORDER BY percent DESC, timestamp DESC " +
                    "LIMIT 3"
    )
    List<TrainingResultEntity> getTopResultsByLevel(int levelId);


    // последние результаты (5 штук)
    @Query(
            "SELECT * FROM training_results " +
                    "WHERE levelId = :levelId " +
                    "ORDER BY timestamp DESC " +
                    "LIMIT 5"
    )
    List<TrainingResultEntity> getLastResultsByLevel(int levelId);


}
