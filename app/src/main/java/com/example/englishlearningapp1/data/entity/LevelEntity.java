package com.example.englishlearningapp1.data.entity;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "levels")
public class LevelEntity {

    @PrimaryKey
    private int id;           // 1, 2, 3

    private String name;      // BEGINNER, ELEMENTARY, INTERMEDIATE

    public LevelEntity(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }
}
