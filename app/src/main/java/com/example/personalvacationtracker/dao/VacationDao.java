package com.example.personalvacationtracker.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.personalvacationtracker.entity.Vacation;

import java.util.List;

@Dao
public interface VacationDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Vacation vacation);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertForTest(Vacation vacation);

    @Update
    void update(Vacation vacation);

    @Delete
    void delete(Vacation vacation);

    @Query("SELECT * FROM vacation ORDER BY vacationId ASC")
    LiveData<List<Vacation>> getAllVacations();

    @Query("SELECT * FROM vacation")
    List<Vacation> getAllVacationsForTest();

    @Query("SELECT * FROM vacation WHERE vacationId = :vacationId LIMIT 1")
    LiveData<Vacation> getVacationById(int vacationId);

    @Query("SELECT * FROM vacation WHERE destination LIKE '%' || :query || '%' ORDER BY destination ASC")
    LiveData<List<Vacation>> searchVacations(String query);
}
