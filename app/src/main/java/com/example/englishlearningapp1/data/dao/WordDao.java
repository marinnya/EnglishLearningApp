package com.example.englishlearningapp1.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.englishlearningapp1.data.entity.WordEntity;

import java.util.List;

// работа с БД
@Dao
public interface WordDao { // интерфейс (без реализации), т.к. Room сам создаёт класс с кодом SQL

    // метод для вставки данных в таблицу (Room сам сформирует SQL INSERT)
    @Insert(onConflict = OnConflictStrategy.REPLACE) // при конфликте (напр. совпадает PK), старая строка удаляется, а новая вставляется
    void insertAll(List<WordEntity> words); // вставляем список слов

    // Query позволяет писать сырой SQL (:level — параметр метода, :count берётся из параметра метода для огранич. кол-ва)
    @Query("SELECT * FROM words WHERE levelId = :levelId ORDER BY RANDOM() LIMIT :count")
    List<WordEntity> getRandomWords(int levelId, int count);

    @Query("SELECT * FROM words WHERE levelId = :levelId")
    List<WordEntity> getAllWordsByLevelId(int levelId);
}




