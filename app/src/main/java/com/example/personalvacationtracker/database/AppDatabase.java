package com.example.personalvacationtracker.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabase.Callback;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.personalvacationtracker.converter.LocalDateConverter;
import com.example.personalvacationtracker.dao.ExcursionDao;
import com.example.personalvacationtracker.dao.VacationDao;
import com.example.personalvacationtracker.entity.Vacation;
import com.example.personalvacationtracker.entity.Excursion;
import com.example.personalvacationtracker.dao.VacationTypeDao;
import com.example.personalvacationtracker.entity.VacationType;

@Database(entities = {Vacation.class, Excursion.class, VacationType.class}, version = 8, exportSchema = false)
@TypeConverters({LocalDateConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract VacationDao vacationDao();
    public abstract ExcursionDao excursionDao();
    public abstract VacationTypeDao vacationTypeDao();
    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if(INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if(INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class,"appDatabase.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

