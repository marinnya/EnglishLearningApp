package com.example.englishlearningapp1.data;

// перечисление (набор фиксированных значений) уровней
public enum Level {
    ELEMENTARY(1),
    INTERMEDIATE(2),
    ADVANCED(3);

    private final int id;

    Level(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}


