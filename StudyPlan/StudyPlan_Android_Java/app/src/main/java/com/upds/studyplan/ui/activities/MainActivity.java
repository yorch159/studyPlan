package com.upds.studyplan.ui.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.upds.studyplan.R;
import com.upds.studyplan.databinding.ActivityMainBinding;
import com.upds.studyplan.ui.fragments.CalendarioFragment;
import com.upds.studyplan.ui.fragments.EstadisticasFragment;
import com.upds.studyplan.ui.fragments.InicioFragment;
import com.upds.studyplan.ui.fragments.MasFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState == null) {
            cargarFragment(new InicioFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.nav_inicio) {
                selected = new InicioFragment();
            } else if (id == R.id.nav_calendario) {
                selected = new CalendarioFragment();
            } else if (id == R.id.nav_estadisticas) {
                selected = new EstadisticasFragment();
            } else if (id == R.id.nav_mas) {
                selected = new MasFragment();
            }
            if (selected != null) {
                cargarFragment(selected);
                return true;
            }
            return false;
        });
    }

    private void cargarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
