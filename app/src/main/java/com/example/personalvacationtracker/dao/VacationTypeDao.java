package com.example.personalvacationtracker.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.personalvacationtracker.entity.VacationType;

import java.util.List;

@Dao
public interface VacationTypeDao {
    @Query("SELECT * FROM vacation_types ORDER BY typeName ASC")
    LiveData<List<VacationType>> getAllTypes();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(VacationType vacationType);


}
