package com.upds.studyplan.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.upds.studyplan.data.entity.Estudiante;

@Dao
public interface EstudianteDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertarEstudiante(Estudiante estudiante);

    @Query("SELECT * FROM estudiante WHERE correo = :correo AND password = :password LIMIT 1")
    Estudiante iniciarSesion(String correo, String password);

    @Query("SELECT * FROM estudiante WHERE correo = :correo LIMIT 1")
    Estudiante obtenerPorCorreo(String correo);

    @Query("SELECT * FROM estudiante WHERE id_estudiante = :idEstudiante LIMIT 1")
    Estudiante obtenerPorId(int idEstudiante);
}
