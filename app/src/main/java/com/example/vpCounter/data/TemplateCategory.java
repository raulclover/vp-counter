package com.example.vpCounter.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "template_categories")
public class TemplateCategory {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long templateId;
    public String name;
    public int position;

    public TemplateCategory(long templateId, String name, int position) {
        this.templateId = templateId;
        this.name = name;
        this.position = position;
    }
}
