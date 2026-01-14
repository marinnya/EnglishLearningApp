package com.example.englishlearningapp1.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "sentences",
        foreignKeys = @ForeignKey(
                entity = LevelEntity.class,
                parentColumns = "id",
                childColumns = "levelId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index("levelId")
        }
)
public class SentenceEntity {

    @PrimaryKey
    private int id;

    // внешний ключ
    private int levelId;
    private String englishText;
    private String russianText;

    // Пустой конструктор для Room
    public SentenceEntity() {}

    public SentenceEntity(int id, int levelId, String englishText, String russianText) {
        this.id = id;
        this.levelId = levelId;
        this.englishText = englishText;
        this.russianText = russianText;
    }

    // Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public int getLevelId() {
        return levelId;
    }
    public String getEnglishText() {
        return englishText;
    }

    public String getRussianText() {
        return russianText;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setLevelId(int levelId) {
        this.levelId = levelId;
    }

    public void setEnglishText(String englishText) {
        this.englishText = englishText;
    }

    public void setRussianText(String russianText) {
        this.russianText = russianText;
    }

}


