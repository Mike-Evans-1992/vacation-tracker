package com.example.personalvacationtracker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.personalvacationtracker.dao.ExcursionDao;
import com.example.personalvacationtracker.database.AppDatabase;
import com.example.personalvacationtracker.entity.Excursion;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExcursionViewModel extends AndroidViewModel {
    private final ExcursionDao excursionDao;
    private final ExecutorService executorService;

    public ExcursionViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getDatabase(application);
        excursionDao = db.excursionDao();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<Excursion>> getExcursionsForVacation(int vacationId) {
        return excursionDao.getExcursionsForVacation(vacationId);
    }

    public void saveExcursion(Integer excursionId, String excursionName, LocalDate excursionDate, int vacationId) {
        executorService.execute(() -> {
            if(excursionId == null || excursionId == 0) {
                Excursion newExcursion = new Excursion(excursionName, excursionDate, vacationId);
                excursionDao.insert(newExcursion);
            }
            else {
                Excursion newExcursion = new Excursion(excursionId, excursionName, excursionDate, vacationId);
                excursionDao.update(newExcursion);
            }
        });
    }

    public void delete(Excursion excursion) {
        executorService.execute(() -> excursionDao.delete(excursion));
    }
}
