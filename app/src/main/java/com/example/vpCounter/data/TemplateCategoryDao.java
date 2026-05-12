package com.example.vpCounter.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TemplateCategoryDao {

    @Insert
    void insertAll(List<TemplateCategory> categories);

    @Query("DELETE FROM template_categories WHERE templateId = :templateId")
    void deleteByTemplateId(long templateId);
}
