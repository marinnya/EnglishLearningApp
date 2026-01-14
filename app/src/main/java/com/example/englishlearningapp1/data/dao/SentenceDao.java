package com.example.englishlearningapp1.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.englishlearningapp1.data.entity.SentenceEntity;

import java.util.List;

@Dao
public interface SentenceDao {

    // Получение случайных предложений по уровню
    @Query("SELECT * FROM sentences WHERE levelId = :levelId ORDER BY RANDOM() LIMIT :count")
    List<SentenceEntity> getRandomSentences(int levelId, int count);
    // создаёт объекты SentenceEntity и заполняет их данными из БД

    // Получение всех предложений (для проверки пустой таблицы)
    @Query("SELECT * FROM sentences")
    List<SentenceEntity> getAllSentences();

    // Вставка предложений
    @Insert
    void insertAll(List<SentenceEntity> sentences);

    // Новый метод для очистки таблицы
    @Query("DELETE FROM sentences")
    void deleteAll();

}
