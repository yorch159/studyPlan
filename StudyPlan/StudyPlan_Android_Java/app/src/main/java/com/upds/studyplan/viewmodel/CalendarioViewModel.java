package com.upds.studyplan.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.repository.StudyPlanRepository;
import com.upds.studyplan.utils.DateTimeUtils;

import java.util.List;

public class CalendarioViewModel extends AndroidViewModel {

    private final StudyPlanRepository repository;
    private final MutableLiveData<String> fechaSeleccionada = new MutableLiveData<>(DateTimeUtils.getTodayIso());
    private int idEstudiante = -1;

    public CalendarioViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyPlanRepository(application);
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public void seleccionarFecha(String isoDate) {
        fechaSeleccionada.setValue(isoDate);
    }

    public LiveData<String> getFechaSeleccionada() {
        return fechaSeleccionada;
    }

    public LiveData<List<SesionEstudio>> getSesionesDelDia() {
        return Transformations.switchMap(fechaSeleccionada, fecha ->
                repository.obtenerSesionesPorFecha(idEstudiante, fecha)
        );
    }

    public LiveData<List<Materia>> getMaterias(int idEstudiante) {
        return repository.obtenerMaterias(idEstudiante);
    }

    public void cambiarEstadoSesion(int idSesion, String nuevoEstado) {
        repository.actualizarEstadoAsync(idSesion, nuevoEstado);
    }
}
