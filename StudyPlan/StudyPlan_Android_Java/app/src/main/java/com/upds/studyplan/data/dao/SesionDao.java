package com.upds.studyplan.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.upds.studyplan.data.entity.SesionEstudio;

import java.util.List;

@Dao
public interface SesionDao {

    @Insert
    long insertarSesion(SesionEstudio sesion);

    @Update
    void actualizarSesion(SesionEstudio sesion);

    @Delete
    void eliminarSesion(SesionEstudio sesion);

    @Query("SELECT * FROM sesion_estudio WHERE id_sesion = :idSesion LIMIT 1")
    SesionEstudio obtenerPorIdSync(int idSesion);

    @Query("SELECT s.* FROM sesion_estudio s " +
            "INNER JOIN materia_academica m ON s.id_materia = m.id_materia " +
            "WHERE m.id_estudiante = :idEstudiante AND s.fecha = :fecha " +
            "ORDER BY s.hora_inicio ASC")
    LiveData<List<SesionEstudio>> obtenerSesionesPorFecha(int idEstudiante, String fecha);

    @Query("SELECT s.* FROM sesion_estudio s " +
            "INNER JOIN materia_academica m ON s.id_materia = m.id_materia " +
            "WHERE m.id_estudiante = :idEstudiante AND s.estado = 'Completada' " +
            "AND s.fecha BETWEEN :inicioSemana AND :finSemana")
    LiveData<List<SesionEstudio>> obtenerCompletadasSemana(int idEstudiante, String inicioSemana, String finSemana);

    @Query("SELECT s.* FROM sesion_estudio s " +
            "INNER JOIN materia_academica m ON s.id_materia = m.id_materia " +
            "WHERE m.id_estudiante = :idEstudiante AND s.estado != 'Completada' " +
            "AND s.fecha >= :fechaHoy " +
            "ORDER BY s.fecha ASC, s.hora_inicio ASC LIMIT 1")
    LiveData<SesionEstudio> obtenerProximaSesion(int idEstudiante, String fechaHoy);

    @Query("UPDATE sesion_estudio SET estado = :nuevoEstado WHERE id_sesion = :idSesion")
    void actualizarEstado(int idSesion, String nuevoEstado);
}
