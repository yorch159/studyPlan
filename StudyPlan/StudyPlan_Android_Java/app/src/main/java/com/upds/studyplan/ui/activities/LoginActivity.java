package com.upds.studyplan.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.upds.studyplan.databinding.ActivityLoginBinding;
import com.upds.studyplan.utils.SessionManager;
import com.upds.studyplan.utils.ValidationUtils;
import com.upds.studyplan.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            irAMain();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        viewModel.getAuthSuccess().observe(this, estudiante -> {
            if (estudiante != null) {
                sessionManager.createLoginSession(
                        estudiante.idEstudiante,
                        estudiante.nombre,
                        estudiante.correo
                );
                irAMain();
            }
        });

        viewModel.getAuthError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnLogin.setOnClickListener(v -> intentarLogin());

        binding.tvIrARegistro.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );
    }

    private void intentarLogin() {
        String correo = binding.etCorreo.getText() != null ? binding.etCorreo.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";

        if (!ValidationUtils.esCorreoValido(correo)) {
            binding.tilCorreo.setError("Ingrese un correo electrónico válido");
            return;
        } else {
            binding.tilCorreo.setError(null);
        }

        if (!ValidationUtils.esPasswordValida(password)) {
            binding.tilPassword.setError("La contraseña debe tener al menos 6 caracteres");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        viewModel.login(correo, password);
    }

    private void irAMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
