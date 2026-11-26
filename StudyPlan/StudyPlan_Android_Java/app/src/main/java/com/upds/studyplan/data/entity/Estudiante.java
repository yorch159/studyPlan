package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "estudiante",
        indices = {@Index(value = {"correo"}, unique = true)}
)
public class Estudiante {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_estudiante")
    public int idEstudiante;

    @NonNull
    @ColumnInfo(name = "nombre")
    public String nombre;

    @NonNull
    @ColumnInfo(name = "correo")
    public String correo;

    @NonNull
    @ColumnInfo(name = "password")
    public String password;

    public Estudiante(@NonNull String nombre, @NonNull String correo, @NonNull String password) {
        this.nombre = nombre;
        this.correo = correo;
        this.password = password;
    }
}
