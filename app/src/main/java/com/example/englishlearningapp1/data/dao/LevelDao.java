package com.example.englishlearningapp1.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.englishlearningapp1.data.entity.LevelEntity;

import java.util.List;

@Dao
public interface LevelDao {

    @Query("SELECT * FROM levels")
    List<LevelEntity> getAllLevels();

    @Insert
    void insertAll(List<LevelEntity> levels);

    @Query("SELECT * FROM levels WHERE name = :name LIMIT 1")
    LevelEntity getLevelByName(String name);
}
