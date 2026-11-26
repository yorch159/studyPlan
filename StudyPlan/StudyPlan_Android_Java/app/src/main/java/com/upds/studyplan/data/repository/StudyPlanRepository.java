package com.upds.studyplan.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.upds.studyplan.data.dao.EstudianteDao;
import com.upds.studyplan.data.dao.MateriaDao;
import com.upds.studyplan.data.dao.MetaSemanalDao;
import com.upds.studyplan.data.dao.SesionDao;
import com.upds.studyplan.data.database.StudyPlanDatabase;
import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.utils.DateTimeUtils;

import java.util.List;

public class StudyPlanRepository {

    public interface AuthCallback {
        void onSuccess(Estudiante estudiante);
        void onError(String message);
    }

    public interface OperationCallback {
        void onResult(boolean success, String message);
    }

    public interface SesionLoadedCallback {
        void onLoaded(SesionEstudio sesion);
    }

    private final EstudianteDao estudianteDao;
    private final MateriaDao materiaDao;
    private final SesionDao sesionDao;
    private final MetaSemanalDao metaSemanalDao;

    public StudyPlanRepository(Application application) {
        StudyPlanDatabase db = StudyPlanDatabase.getDatabase(application);
        estudianteDao = db.estudianteDao();
        materiaDao = db.materiaDao();
        sesionDao = db.sesionDao();
        metaSemanalDao = db.metaSemanalDao();
    }

    // --- Autenticacion ---
    public void iniciarSesionAsync(String correo, String password, AuthCallback callback) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            Estudiante est = estudianteDao.iniciarSesion(correo.trim().toLowerCase(), password);
            if (est != null) {
                callback.onSuccess(est);
            } else {
                callback.onError("Correo o contraseña incorrectos");
            }
        });
    }

    public void registrarEstudianteAsync(String nombre, String correo, String password, AuthCallback callback) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            String correoNorm = correo.trim().toLowerCase();
            Estudiante existente = estudianteDao.obtenerPorCorreo(correoNorm);
            if (existente != null) {
                callback.onError("Ya existe una cuenta con este correo");
                return;
            }
            Estudiante nuevo = new Estudiante(nombre.trim(), correoNorm, password);
            long id = estudianteDao.insertarEstudiante(nuevo);
            nuevo.idEstudiante = (int) id;

            // Sembrar materias iniciales y meta semanal por defecto (20h)
            materiaDao.insertarMateria(new Materia(nuevo.idEstudiante, "Matemáticas", "#3498DB"));
            materiaDao.insertarMateria(new Materia(nuevo.idEstudiante, "Historia", "#2ECC71"));
            materiaDao.insertarMateria(new Materia(nuevo.idEstudiante, "Inglés", "#9B59B6"));

            String[] week = DateTimeUtils.getCurrentWeekRange();
            metaSemanalDao.insertarMeta(new MetaSemanal(nuevo.idEstudiante, 20.0, 0.0, week[0], week[1]));

            callback.onSuccess(nuevo);
        });
    }

    // --- Materias ---
    public LiveData<List<Materia>> obtenerMaterias(int idEstudiante) {
        return materiaDao.obtenerMateriasPorEstudiante(idEstudiante);
    }

    public void insertarMateriaAsync(Materia materia, OperationCallback callback) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            int count = materiaDao.contarPorNombre(materia.idEstudiante, materia.nombreMat.trim());
            if (count > 0) {
                callback.onResult(false, "La materia ya existe");
                return;
            }
            materiaDao.insertarMateria(materia);
            callback.onResult(true, "Materia guardada");
        });
    }

    public void eliminarMateriaAsync(Materia materia) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> materiaDao.eliminarMateria(materia));
    }

    // --- Sesiones ---
    public LiveData<List<SesionEstudio>> obtenerSesionesPorFecha(int idEstudiante, String fecha) {
        return sesionDao.obtenerSesionesPorFecha(idEstudiante, fecha);
    }

    public LiveData<List<SesionEstudio>> obtenerCompletadasSemana(int idEstudiante, String inicio, String fin) {
        return sesionDao.obtenerCompletadasSemana(idEstudiante, inicio, fin);
    }

    public LiveData<SesionEstudio> obtenerProximaSesion(int idEstudiante, String fechaHoy) {
        return sesionDao.obtenerProximaSesion(idEstudiante, fechaHoy);
    }

    public void obtenerSesionPorIdAsync(int idSesion, SesionLoadedCallback callback) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            SesionEstudio s = sesionDao.obtenerPorIdSync(idSesion);
            callback.onLoaded(s);
        });
    }

    public void insertarSesionAsync(SesionEstudio sesion, OperationCallback callback) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            sesionDao.insertarSesion(sesion);
            if (callback != null) callback.onResult(true, "Sesión guardada");
        });
    }

    public void actualizarSesionAsync(SesionEstudio sesion, OperationCallback callback) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            sesionDao.actualizarSesion(sesion);
            if (callback != null) callback.onResult(true, "Sesión actualizada");
        });
    }

    public void eliminarSesionAsync(SesionEstudio sesion, OperationCallback callback) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            sesionDao.eliminarSesion(sesion);
            if (callback != null) callback.onResult(true, "Sesión eliminada");
        });
    }

    public void actualizarEstadoAsync(int idSesion, String nuevoEstado) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() ->
                sesionDao.actualizarEstado(idSesion, nuevoEstado)
        );
    }

    // --- Meta Semanal ---
    public LiveData<MetaSemanal> obtenerMetaActiva(int idEstudiante) {
        return metaSemanalDao.obtenerMetaActiva(idEstudiante);
    }

    public void actualizarMetaObjetivoAsync(int idEstudiante, double horasObjetivo) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() -> {
            MetaSemanal actual = metaSemanalDao.obtenerMetaActivaSync(idEstudiante);
            String[] week = DateTimeUtils.getCurrentWeekRange();
            if (actual == null) {
                metaSemanalDao.insertarMeta(new MetaSemanal(idEstudiante, horasObjetivo, 0.0, week[0], week[1]));
            } else {
                actual.horasObjetivo = horasObjetivo;
                actual.logroNotificado = false;
                metaSemanalDao.actualizarMeta(actual);
            }
        });
    }

    public void marcarLogroNotificadoAsync(int idMeta) {
        StudyPlanDatabase.databaseWriteExecutor.execute(() ->
                metaSemanalDao.marcarLogroNotificado(idMeta)
        );
    }
}
