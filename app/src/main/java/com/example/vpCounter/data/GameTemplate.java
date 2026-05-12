package com.example.vpCounter.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "templates")
public class GameTemplate {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;

    public GameTemplate(String name) {
        this.name = name;
    }
}
