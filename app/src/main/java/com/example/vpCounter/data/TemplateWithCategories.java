package com.example.vpCounter.data;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class TemplateWithCategories {

    @Embedded
    public GameTemplate template;

    @Relation(parentColumn = "id", entityColumn = "templateId")
    public List<TemplateCategory> categories;
}
