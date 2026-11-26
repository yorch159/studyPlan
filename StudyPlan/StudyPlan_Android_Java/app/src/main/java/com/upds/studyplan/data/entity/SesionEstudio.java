package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "sesion_estudio",
        foreignKeys = @ForeignKey(
                entity = Materia.class,
                parentColumns = "id_materia",
                childColumns = "id_materia",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("id_materia"), @Index("fecha")}
)
public class SesionEstudio {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_sesion")
    public int idSesion;

    @ColumnInfo(name = "id_materia")
    public int idMateria;

    @NonNull
    @ColumnInfo(name = "fecha")
    public String fecha; // ISO-8601: YYYY-MM-DD

    @NonNull
    @ColumnInfo(name = "hora_inicio")
    public String horaInicio; // 24h: HH:MM

    @NonNull
    @ColumnInfo(name = "hora_fin")
    public String horaFin; // 24h: HH:MM

    @NonNull
    @ColumnInfo(name = "estado")
    public String estado; // Completada, Pendiente, Reprogramada

    @ColumnInfo(name = "notas")
    public String notas;

    public SesionEstudio(int idMateria, @NonNull String fecha, @NonNull String horaInicio,
                         @NonNull String horaFin, @NonNull String estado, String notas) {
        this.idMateria = idMateria;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
        this.notas = notas;
    }
}
