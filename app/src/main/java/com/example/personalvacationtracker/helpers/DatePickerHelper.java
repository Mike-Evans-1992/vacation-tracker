package com.example.personalvacationtracker.helpers;

import android.app.DatePickerDialog;
import android.content.Context;
import android.widget.EditText;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class DatePickerHelper {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");

    public interface OnDateSelectedListener {
        void onDateSelected(LocalDate date, String formattedDate);
    }

    //date picker box to select start and end date
    public void showDatePicker(Context context, OnDateSelectedListener listener) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    LocalDate selectedDate = LocalDate.of(selectedYear, selectedMonth + 1, selectedDay);

                    String formattedDate = selectedDate.format(formatter);

                    listener.onDateSelected(selectedDate, formattedDate);
                },
                year, month, day
        );
        datePickerDialog.show();
    }
}
