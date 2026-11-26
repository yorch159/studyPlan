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

public class EstadisticasViewModel extends AndroidViewModel {

    private final StudyPlanRepository repository;

    public EstadisticasViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyPlanRepository(application);
    }

    public LiveData<List<SesionEstudio>> getCompletadasSemanaActual(int idEstudiante) {
        String[] range = DateTimeUtils.getCurrentWeekRange();
        return repository.obtenerCompletadasSemana(idEstudiante, range[0], range[1]);
    }

    public LiveData<List<SesionEstudio>> getCompletadasSemanaAnterior(int idEstudiante) {
        String[] range = DateTimeUtils.getPreviousWeekRange();
        return repository.obtenerCompletadasSemana(idEstudiante, range[0], range[1]);
    }

    public LiveData<List<Materia>> getMaterias(int idEstudiante) {
        return repository.obtenerMaterias(idEstudiante);
    }

    public LiveData<MetaSemanal> getMetaActiva(int idEstudiante) {
        return repository.obtenerMetaActiva(idEstudiante);
    }
}
