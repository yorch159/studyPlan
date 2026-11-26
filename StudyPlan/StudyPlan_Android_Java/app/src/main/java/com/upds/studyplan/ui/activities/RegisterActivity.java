package com.upds.studyplan.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.upds.studyplan.databinding.ActivityRegisterBinding;
import com.upds.studyplan.utils.SessionManager;
import com.upds.studyplan.utils.ValidationUtils;
import com.upds.studyplan.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthViewModel viewModel;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        viewModel.getAuthSuccess().observe(this, estudiante -> {
            if (estudiante != null) {
                sessionManager.createLoginSession(
                        estudiante.idEstudiante,
                        estudiante.nombre,
                        estudiante.correo
                );
                Toast.makeText(this, "¡Cuenta creada con éxito!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        viewModel.getAuthError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnRegistrar.setOnClickListener(v -> intentarRegistro());
        binding.tvVolverLogin.setOnClickListener(v -> finish());
    }

    private void intentarRegistro() {
        String nombre = binding.etNombre.getText() != null ? binding.etNombre.getText().toString().trim() : "";
        String correo = binding.etCorreo.getText() != null ? binding.etCorreo.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String confirm = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString() : "";

        if (!ValidationUtils.esTextoNoVacio(nombre)) {
            binding.tilNombre.setError("Ingrese su nombre");
            return;
        } else {
            binding.tilNombre.setError(null);
        }

        if (!ValidationUtils.esCorreoValido(correo)) {
            binding.tilCorreo.setError("Ingrese un correo válido");
            return;
        } else {
            binding.tilCorreo.setError(null);
        }

        if (!ValidationUtils.esPasswordValida(password)) {
            binding.tilPassword.setError("Mínimo 6 caracteres");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        if (!password.equals(confirm)) {
            binding.tilConfirmPassword.setError("Las contraseñas no coinciden");
            return;
        } else {
            binding.tilConfirmPassword.setError(null);
        }

        viewModel.register(nombre, correo, password);
    }
}
