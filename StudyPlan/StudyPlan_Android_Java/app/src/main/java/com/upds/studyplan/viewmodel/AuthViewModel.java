package com.upds.studyplan.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.repository.StudyPlanRepository;

public class AuthViewModel extends AndroidViewModel {

    private final StudyPlanRepository repository;
    private final MutableLiveData<Estudiante> authSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> authError = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new StudyPlanRepository(application);
    }

    public LiveData<Estudiante> getAuthSuccess() {
        return authSuccess;
    }

    public LiveData<String> getAuthError() {
        return authError;
    }

    public void login(String correo, String password) {
        repository.iniciarSesionAsync(correo, password, new StudyPlanRepository.AuthCallback() {
            @Override
            public void onSuccess(Estudiante estudiante) {
                authSuccess.postValue(estudiante);
            }

            @Override
            public void onError(String message) {
                authError.postValue(message);
            }
        });
    }

    public void register(String nombre, String correo, String password) {
        repository.registrarEstudianteAsync(nombre, correo, password, new StudyPlanRepository.AuthCallback() {
            @Override
            public void onSuccess(Estudiante estudiante) {
                authSuccess.postValue(estudiante);
            }

            @Override
            public void onError(String message) {
                authError.postValue(message);
            }
        });
    }
}
