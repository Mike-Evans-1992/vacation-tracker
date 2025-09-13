package com.example.personalvacationtracker;

import static org.junit.Assert.assertEquals;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.personalvacationtracker.dao.VacationDao;
import com.example.personalvacationtracker.database.AppDatabase;
import com.example.personalvacationtracker.entity.Vacation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.time.LocalDate;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class VacationDaoTest {
    private AppDatabase db;
    private VacationDao vacationDao;

    @Before
    public void createDb() {
        db = Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase.class
        ).allowMainThreadQueries().build();
        vacationDao = db.vacationDao();
    }

    @Test
    public void insertVacation_shouldInsertIntoDatabase() {
        Vacation vacation = new Vacation(
                "Italy",
                "Four Seasons",
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 6, 10),
                "Getaway"
        );


        vacationDao.insert(vacation);

        List<Vacation> vacations = vacationDao.getAllVacationsForTest();
        assertEquals(1, vacations.size());
        assertEquals("Italy", vacations.get(0).getDestination());
    }

    @Test
    public void updateVacation_shouldChangeInDatabase() {
        Vacation vacation = new Vacation(
                "Italy",
                "Four Seasons",
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 6, 10),
                "Getaway"
        );
        long vacationId = vacationDao.insertForTest(vacation);

        Vacation updatedVacation = new Vacation(
                (int) vacationId,
                "France",
                "Hotel France",
                LocalDate.of(2025, 6, 11),
                LocalDate.of(2025, 6, 20),
                "All-inclusive"
        );
        vacationDao.update(updatedVacation);

        List<Vacation> result = vacationDao.getAllVacationsForTest();
        assertEquals(1, result.size());
        assertEquals("France", result.get(0).getDestination());
        assertEquals("Hotel France", result.get(0).getHotelName());
    }

    @After
    public void closeDb() {
        db.close();
    }
}
