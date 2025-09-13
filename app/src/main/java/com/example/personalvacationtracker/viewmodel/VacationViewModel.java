package com.example.personalvacationtracker.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.personalvacationtracker.dao.VacationDao;
import com.example.personalvacationtracker.dao.VacationTypeDao;
import com.example.personalvacationtracker.database.AppDatabase;
import com.example.personalvacationtracker.entity.Vacation;
import com.example.personalvacationtracker.entity.VacationType;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VacationViewModel extends AndroidViewModel {
    private final VacationDao vacationDao;
    private final VacationTypeDao vacationTypeDao;
    private final LiveData<List<Vacation>> allVacations;
    private final LiveData<List<VacationType>> allVacationTypes;
    private final ExecutorService executorService;

    public VacationViewModel(Application application) {
        super(application);
        AppDatabase db = AppDatabase.getDatabase(application);
        vacationDao = db.vacationDao();
        allVacations = vacationDao.getAllVacations();
        vacationTypeDao = db.vacationTypeDao();
        allVacationTypes = vacationTypeDao.getAllTypes();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<Vacation>> getAllVacations() {
        return allVacations;
    }

    public LiveData<Vacation> getVacationById(int vacationId) {
        return vacationDao.getVacationById(vacationId);
    }

    public void saveVacation(Integer vacationId, String destination, String hotelName, LocalDate startDate, LocalDate endDate, String vacationType) {
        executorService.execute(() -> {
            if(vacationId == null || vacationId == 0) {
                Vacation newVacation = new Vacation(destination, hotelName, startDate, endDate, vacationType);
                vacationDao.insert(newVacation);
            }
            else {
                Vacation newVacation = new Vacation(vacationId, destination, hotelName, startDate, endDate, vacationType);
                vacationDao.update(newVacation);
            }
        });
    }

    public LiveData<List<VacationType>> getAllTypes() {
        return allVacationTypes;
    }

    public LiveData<List<Vacation>> searchVacations(String query) {
        return vacationDao.searchVacations(query);
    }

    public void delete(Vacation vacation) {
        executorService.execute(() -> vacationDao.delete(vacation));
    }
}









