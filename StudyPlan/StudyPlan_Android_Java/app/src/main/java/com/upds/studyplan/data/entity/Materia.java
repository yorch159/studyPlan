package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "materia_academica",
        foreignKeys = @ForeignKey(
                entity = Estudiante.class,
                parentColumns = "id_estudiante",
                childColumns = "id_estudiante",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index("id_estudiante"),
                @Index(value = {"id_estudiante", "nombre_mat"}, unique = true)
        }
)
public class Materia {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_materia")
    public int idMateria;

    @ColumnInfo(name = "id_estudiante")
    public int idEstudiante;

    @NonNull
    @ColumnInfo(name = "nombre_mat")
    public String nombreMat;

    @NonNull
    @ColumnInfo(name = "hex_color")
    public String hexColor;

    public Materia(int idEstudiante, @NonNull String nombreMat, @NonNull String hexColor) {
        this.idEstudiante = idEstudiante;
        this.nombreMat = nombreMat;
        this.hexColor = hexColor;
    }

    @NonNull
    @Override
    public String toString() {
        return nombreMat;
    }
}
