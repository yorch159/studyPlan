package com.upds.studyplan.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.data.repository.StudyPlanRepository;
import com.upds.studyplan.utils.ValidationUtils;

import java.util.List;

public class RegistroViewModel extends AndroidViewModel {

    private final StudyPlanRepository repository;
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> operacionExitosa = new MutableLiveData<>();
    private final MutableLiveData<SesionEstudio> sesionCargada = new MutableLiveData<>();

    public RegistroViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyPlanRepository(application);
    }

    public LiveData<List<Materia>> getMaterias(int idEstudiante) {
        return repository.obtenerMaterias(idEstudiante);
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getOperacionExitosa() {
        return operacionExitosa;
    }

    public LiveData<SesionEstudio> getSesionCargada() {
        return sesionCargada;
    }

    public void cargarSesion(int idSesion) {
        repository.obtenerSesionPorIdAsync(idSesion, sesionCargada::postValue);
    }

    public void guardarSesion(SesionEstudio sesion, boolean esEdicion) {
        if (!ValidationUtils.esHorarioValido(sesion.horaInicio, sesion.horaFin)) {
            errorMessage.setValue("La hora de fin debe ser posterior a la hora de inicio");
            return;
        }
        StudyPlanRepository.OperationCallback cb = (success, message) -> {
            if (success) {
                operacionExitosa.postValue(true);
            } else {
                errorMessage.postValue(message);
            }
        };
        if (esEdicion) {
            repository.actualizarSesionAsync(sesion, cb);
        } else {
            repository.insertarSesionAsync(sesion, cb);
        }
    }

    public void eliminarSesion(SesionEstudio sesion) {
        repository.eliminarSesionAsync(sesion, (success, msg) -> operacionExitosa.postValue(success));
    }
}
