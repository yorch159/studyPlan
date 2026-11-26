package com.upds.studyplan.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.upds.studyplan.data.entity.MetaSemanal;

@Dao
public interface MetaSemanalDao {

    @Insert
    long insertarMeta(MetaSemanal meta);

    @Update
    void actualizarMeta(MetaSemanal meta);

    @Query("SELECT * FROM meta_semanal WHERE id_estudiante = :idEstudiante ORDER BY id_meta DESC LIMIT 1")
    LiveData<MetaSemanal> obtenerMetaActiva(int idEstudiante);

    @Query("SELECT * FROM meta_semanal WHERE id_estudiante = :idEstudiante ORDER BY id_meta DESC LIMIT 1")
    MetaSemanal obtenerMetaActivaSync(int idEstudiante);

    @Query("UPDATE meta_semanal SET logro_notificado = 1 WHERE id_meta = :idMeta")
    void marcarLogroNotificado(int idMeta);
}
