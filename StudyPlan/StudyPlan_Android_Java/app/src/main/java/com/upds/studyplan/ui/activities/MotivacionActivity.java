package com.upds.studyplan.ui.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.upds.studyplan.databinding.ActivityMotivacionBinding;

public class MotivacionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMotivacionBinding binding = ActivityMotivacionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnVolverInicio.setOnClickListener(v -> finish());
    }
}
