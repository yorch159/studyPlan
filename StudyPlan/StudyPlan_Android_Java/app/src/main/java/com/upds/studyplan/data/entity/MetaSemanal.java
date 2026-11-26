package com.upds.studyplan.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "meta_semanal",
        foreignKeys = @ForeignKey(
                entity = Estudiante.class,
                parentColumns = "id_estudiante",
                childColumns = "id_estudiante",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("id_estudiante")}
)
public class MetaSemanal {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_meta")
    public int idMeta;

    @ColumnInfo(name = "id_estudiante")
    public int idEstudiante;

    @ColumnInfo(name = "horas_objetivo")
    public double horasObjetivo;

    @ColumnInfo(name = "horas_completadas")
    public double horasCompletadas;

    @NonNull
    @ColumnInfo(name = "fecha_inicio")
    public String fechaInicio; // YYYY-MM-DD

    @NonNull
    @ColumnInfo(name = "fecha_fin")
    public String fechaFin; // YYYY-MM-DD

    @ColumnInfo(name = "logro_notificado")
    public boolean logroNotificado;

    public MetaSemanal(int idEstudiante, double horasObjetivo, double horasCompletadas,
                       @NonNull String fechaInicio, @NonNull String fechaFin) {
        this.idEstudiante = idEstudiante;
        this.horasObjetivo = horasObjetivo;
        this.horasCompletadas = horasCompletadas;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.logroNotificado = false;
    }
}
