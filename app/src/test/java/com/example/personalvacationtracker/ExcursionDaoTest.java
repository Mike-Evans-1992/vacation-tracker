package com.example.personalvacationtracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;

import com.example.personalvacationtracker.dao.ExcursionDao;
import com.example.personalvacationtracker.dao.VacationDao;
import com.example.personalvacationtracker.database.AppDatabase;
import com.example.personalvacationtracker.entity.Excursion;
import com.example.personalvacationtracker.entity.Vacation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.time.LocalDate;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class ExcursionDaoTest {
    private AppDatabase db;
    private VacationDao vacationDao;
    private ExcursionDao excursionDao;

    @Before
    public void createDb() {
        db = Room.inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                AppDatabase.class
        ).allowMainThreadQueries().build();
        vacationDao = db.vacationDao();
        excursionDao = db.excursionDao();
    }

    @Test
    public void insertExcursion_validVacationId_shouldSucceed() {
        Vacation vacation = new Vacation(
                "Tahiti",
                "Four Seasons",
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 6, 10),
                "Getaway"
        );
        long vacationId = vacationDao.insertForTest(vacation);

        Excursion excursion = new Excursion(
                "Excursion 1",
                LocalDate.of(2025, 6, 5),
                (int) vacationId
        );

        excursionDao.insert(excursion);

        List<Excursion> excursions = excursionDao.getAllExcursionsForTest();
        assertEquals(1, excursions.size());
        assertEquals("Excursion 1", excursions.get(0).getExcursionName());
    }

    @Test
    public void insertExcursion_invalidVacationId_shouldFail() {
        Excursion excursion = new Excursion(
                "Excursion 2",
                LocalDate.of(2025, 6, 6),
                999
        );

        assertThrows(android.database.sqlite.SQLiteConstraintException.class, () -> {
            excursionDao.insert(excursion);
        });
    }

    @Test
    public void updateExcursion_changeInDatabase() {
        Vacation vacation = new Vacation(
                "Tahiti",
                "Four Seasons",
                LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 6, 10),
                "Getaway"
        );
        long vacationId = vacationDao.insertForTest(vacation);

        Excursion excursion = new Excursion(
                "Excursion 1",
                LocalDate.of(2025, 6, 5),
                (int) vacationId
        );

        long excursionId = excursionDao.insertForTest(excursion);

        Excursion updatedExcursion = new Excursion(
                "Changed Excursion Name",
                LocalDate.of(2025, 6, 4),
                (int) vacationId
        );
        updatedExcursion.setExcursionId((int) excursionId);

        excursionDao.update(updatedExcursion);

        List<Excursion> excursions = excursionDao.getAllExcursionsForTest();
        assertEquals(1, excursions.size());
        assertEquals("Changed Excursion Name", excursions.get(0).getExcursionName());
    }

    @After
    public void closeDb() { db.close(); }

}
