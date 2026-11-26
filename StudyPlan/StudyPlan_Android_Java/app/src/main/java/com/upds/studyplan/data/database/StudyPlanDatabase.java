package com.upds.studyplan.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.upds.studyplan.data.dao.EstudianteDao;
import com.upds.studyplan.data.dao.MateriaDao;
import com.upds.studyplan.data.dao.MetaSemanalDao;
import com.upds.studyplan.data.dao.SesionDao;
import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {Estudiante.class, Materia.class, SesionEstudio.class, MetaSemanal.class},
        version = 1,
        exportSchema = false
)
public abstract class StudyPlanDatabase extends RoomDatabase {

    public abstract EstudianteDao estudianteDao();
    public abstract MateriaDao materiaDao();
    public abstract SesionDao sesionDao();
    public abstract MetaSemanalDao metaSemanalDao();

    private static volatile StudyPlanDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static StudyPlanDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (StudyPlanDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    StudyPlanDatabase.class,
                                    "studyplan_database"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
