package com.upds.studyplan.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.repository.StudyPlanRepository;

import java.util.List;

public class MasViewModel extends AndroidViewModel {

    private final StudyPlanRepository repository;
    private final MutableLiveData<String> feedback = new MutableLiveData<>();

    public MasViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyPlanRepository(application);
    }

    public LiveData<String> getFeedback() {
        return feedback;
    }

    public LiveData<List<Materia>> getMaterias(int idEstudiante) {
        return repository.obtenerMaterias(idEstudiante);
    }

    public LiveData<MetaSemanal> getMetaActiva(int idEstudiante) {
        return repository.obtenerMetaActiva(idEstudiante);
    }

    public void agregarMateria(int idEstudiante, String nombre, String hexColor) {
        Materia m = new Materia(idEstudiante, nombre.trim(), hexColor);
        repository.insertarMateriaAsync(m, (success, msg) -> feedback.postValue(msg));
    }

    public void eliminarMateria(Materia materia) {
        repository.eliminarMateriaAsync(materia);
    }

    public void actualizarMeta(int idEstudiante, double horasObjetivo) {
        repository.actualizarMetaObjetivoAsync(idEstudiante, horasObjetivo);
        feedback.postValue("Meta semanal actualizada");
    }
}
