package com.upds.studyplan.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.repository.StudyPlanRepository;
import com.upds.studyplan.utils.DateTimeUtils;

import java.util.List;

public class MainViewModel extends AndroidViewModel {

    private final StudyPlanRepository repository;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyPlanRepository(application);
    }

    public LiveData<List<SesionEstudio>> getSesionesDeHoy(int idEstudiante) {
        return repository.obtenerSesionesPorFecha(idEstudiante, DateTimeUtils.getTodayIso());
    }

    public LiveData<SesionEstudio> getProximaSesion(int idEstudiante) {
        return repository.obtenerProximaSesion(idEstudiante, DateTimeUtils.getTodayIso());
    }

    public LiveData<List<SesionEstudio>> getCompletadasSemanaActual(int idEstudiante) {
        String[] range = DateTimeUtils.getCurrentWeekRange();
        return repository.obtenerCompletadasSemana(idEstudiante, range[0], range[1]);
    }

    public LiveData<MetaSemanal> getMetaActiva(int idEstudiante) {
        return repository.obtenerMetaActiva(idEstudiante);
    }

    public LiveData<List<Materia>> getMaterias(int idEstudiante) {
        return repository.obtenerMaterias(idEstudiante);
    }

    public void cambiarEstadoSesion(int idSesion, String nuevoEstado) {
        repository.actualizarEstadoAsync(idSesion, nuevoEstado);
    }

    public void marcarLogroNotificado(int idMeta) {
        repository.marcarLogroNotificadoAsync(idMeta);
    }
}
