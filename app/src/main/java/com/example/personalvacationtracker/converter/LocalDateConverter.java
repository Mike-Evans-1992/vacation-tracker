package com.example.personalvacationtracker.converter;

import androidx.room.TypeConverter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class LocalDateConverter {
    //convert LocalDate to Long to save to database
    @TypeConverter
    public static Long fromLocalDate(LocalDate date) {
        return (date == null) ? null : date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    //convert Long to LocalDate to retrieve from database
    @TypeConverter
    public static LocalDate toLocalDate(Long timestamp) {
        return (timestamp == null) ? null : Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
