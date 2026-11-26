package com.upds.studyplan.ui.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.upds.studyplan.R;
import com.upds.studyplan.databinding.FragmentMasBinding;
import com.upds.studyplan.ui.activities.LoginActivity;
import com.upds.studyplan.ui.adapters.MateriaAdapter;
import com.upds.studyplan.utils.DateTimeUtils;
import com.upds.studyplan.utils.SessionManager;
import com.upds.studyplan.viewmodel.MasViewModel;

public class MasFragment extends Fragment {

    private FragmentMasBinding binding;
    private MasViewModel viewModel;
    private SessionManager sessionManager;
    private MateriaAdapter adapter;

    private static final String[] COLOR_NAMES = {
            "Azul (#3498DB)", "Verde (#2ECC71)", "Morado (#9B59B6)",
            "Naranja (#E67E22)", "Rojo (#E74C3C)", "Índigo (#4A56E2)"
    };
    private static final String[] COLOR_HEX = {
            "#3498DB", "#2ECC71", "#9B59B6", "#E67E22", "#E74C3C", "#4A56E2"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        int userId = sessionManager.getUserId();

        binding.tvPerfilNombre.setText(sessionManager.getUserName());
        binding.tvPerfilCorreo.setText(sessionManager.getUserEmail());

        viewModel = new ViewModelProvider(this).get(MasViewModel.class);

        adapter = new MateriaAdapter(materia -> new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar materia")
                .setMessage("¿Eliminar '" + materia.nombreMat + "' y todas sus sesiones asociadas?")
                .setPositiveButton("Eliminar", (d, w) -> viewModel.eliminarMateria(materia))
                .setNegativeButton("Cancelar", null)
                .show());

        binding.rvMaterias.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMaterias.setAdapter(adapter);

        viewModel.getMaterias(userId).observe(getViewLifecycleOwner(), adapter::setMaterias);

        viewModel.getMetaActiva(userId).observe(getViewLifecycleOwner(), meta -> {
            if (meta != null) {
                binding.etMetaHoras.setText(DateTimeUtils.formatHours(meta.horasObjetivo));
            }
        });

        viewModel.getFeedback().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnGuardarMeta.setOnClickListener(v -> {
            String txt = binding.etMetaHoras.getText() != null ? binding.etMetaHoras.getText().toString().trim() : "";
            try {
                double horas = Double.parseDouble(txt);
                if (horas <= 0) {
                    Toast.makeText(requireContext(), "Ingrese un valor mayor a 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                viewModel.actualizarMeta(userId, horas);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Número inválido", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnAgregarMateria.setOnClickListener(v -> mostrarDialogoNuevaMateria(userId));

        binding.btnCerrarSesion.setOnClickListener(v -> {
            sessionManager.logout();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            requireActivity().finish();
        });
    }

    private void mostrarDialogoNuevaMateria(int userId) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_nueva_materia, null);
        EditText etNombre = dialogView.findViewById(R.id.etNombreMateria);
        Spinner spinnerColor = dialogView.findViewById(R.id.spinnerColorMateria);

        ArrayAdapter<String> colorAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, COLOR_NAMES
        );
        spinnerColor.setAdapter(colorAdapter);

        new AlertDialog.Builder(requireContext())
                .setTitle("Nueva Materia")
                .setView(dialogView)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nombre = etNombre.getText().toString().trim();
                    if (nombre.isEmpty()) {
                        Toast.makeText(requireContext(), "Ingrese un nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String hex = COLOR_HEX[spinnerColor.getSelectedItemPosition()];
                    viewModel.agregarMateria(userId, nombre, hex);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
