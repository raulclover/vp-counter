package com.example.vpCounter.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface GameTemplateDao {

    @Transaction
    @Query("SELECT * FROM templates ORDER BY name ASC")
    LiveData<List<TemplateWithCategories>> getAllWithCategories();

    @Insert
    long insert(GameTemplate template);

    @Query("DELETE FROM templates WHERE id = :id")
    void deleteById(long id);
}
