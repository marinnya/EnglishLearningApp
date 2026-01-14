package com.example.englishlearningapp1.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "training_results",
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
public class TrainingResultEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public int percent;
    public String mode;      // "Марафон", "MATCHING", "SENTENCE"
    public int levelId;      // внешний ключ
    public long timestamp;

    public TrainingResultEntity(int percent, String mode, int levelId) {
        this.percent = percent;
        this.mode = mode;
        this.levelId = levelId;
        this.timestamp = System.currentTimeMillis();
    }
}

