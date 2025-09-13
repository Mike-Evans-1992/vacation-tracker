package com.example.personalvacationtracker.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "vacation_types",
        indices = {@Index(value = {"typeName"}, unique = true)}
)
public class VacationType {
    @PrimaryKey(autoGenerate = true)
    public int typeId;

    @ColumnInfo(name = "typeName")
    public String typeName;

    public VacationType(String typeName) {
        this.typeName = typeName;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}
