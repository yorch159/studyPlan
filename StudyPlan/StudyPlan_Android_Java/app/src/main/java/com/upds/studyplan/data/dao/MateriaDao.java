package com.upds.studyplan.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.upds.studyplan.data.entity.Materia;

import java.util.List;

@Dao
public interface MateriaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertarMateria(Materia materia);

    @Update
    void actualizarMateria(Materia materia);

    @Delete
    void eliminarMateria(Materia materia);

    @Query("SELECT * FROM materia_academica WHERE id_estudiante = :idEstudiante ORDER BY nombre_mat ASC")
    LiveData<List<Materia>> obtenerMateriasPorEstudiante(int idEstudiante);

    @Query("SELECT * FROM materia_academica WHERE id_estudiante = :idEstudiante ORDER BY nombre_mat ASC")
    List<Materia> obtenerMateriasSync(int idEstudiante);

    @Query("SELECT COUNT(*) FROM materia_academica WHERE id_estudiante = :idEstudiante AND LOWER(nombre_mat) = LOWER(:nombre)")
    int contarPorNombre(int idEstudiante, String nombre);
}
