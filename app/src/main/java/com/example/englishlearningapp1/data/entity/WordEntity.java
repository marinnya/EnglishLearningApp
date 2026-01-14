package com.example.englishlearningapp1.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "words",
        foreignKeys = @ForeignKey(
                entity = LevelEntity.class,          // родительская таблица
                parentColumns = "id",                // PK в levels
                childColumns = "levelId",            // FK в words
                onDelete = ForeignKey.CASCADE        // если уровень удалён — удаляем слова
        ),
        indices = {
                @Index("levelId")                    // ускоряет запросы по levelId
        }
)
public class WordEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String english;
    private String russian;

    // внешний ключ
    private int levelId;

    // ОБЯЗАТЕЛЬНЫЙ пустой конструктор для Room
    public WordEntity() {}

    // Удобный конструктор
    public WordEntity(String english, String russian, int levelId) {
        this.english = english;
        this.russian = russian;
        this.levelId = levelId;
    }

    // GETTERS / SETTERS

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEnglish() {
        return english;
    }

    public void setEnglish(String english) {
        this.english = english;
    }

    public String getRussian() {
        return russian;
    }

    public void setRussian(String russian) {
        this.russian = russian;
    }

    public int getLevelId() {
        return levelId;
    }

    public void setLevelId(int levelId) {
        this.levelId = levelId;
    }
}
