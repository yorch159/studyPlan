package com.upds.studyplan.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.databinding.FragmentCalendarioBinding;
import com.upds.studyplan.ui.activities.RegistroSesionActivity;
import com.upds.studyplan.ui.adapters.SesionAdapter;
import com.upds.studyplan.utils.DateTimeUtils;
import com.upds.studyplan.utils.SessionManager;
import com.upds.studyplan.viewmodel.CalendarioViewModel;

public class CalendarioFragment extends Fragment {

    private FragmentCalendarioBinding binding;
    private CalendarioViewModel viewModel;
    private SesionAdapter adapter;
    private String fechaActual = DateTimeUtils.getTodayIso();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCalendarioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SessionManager sessionManager = new SessionManager(requireContext());
        int userId = sessionManager.getUserId();

        viewModel = new ViewModelProvider(this).get(CalendarioViewModel.class);
        viewModel.setIdEstudiante(userId);

        adapter = new SesionAdapter(new SesionAdapter.OnSesionClickListener() {
            @Override
            public void onSesionClick(SesionEstudio sesion) {
                Intent i = new Intent(requireContext(), RegistroSesionActivity.class);
                i.putExtra(RegistroSesionActivity.EXTRA_SESION_ID, sesion.idSesion);
                startActivity(i);
            }

            @Override
            public void onToggleCompletada(SesionEstudio sesion) {
                String nuevo = "Completada".equalsIgnoreCase(sesion.estado) ? "Pendiente" : "Completada";
                viewModel.cambiarEstadoSesion(sesion.idSesion, nuevo);
            }
        });

        binding.rvSesionesDia.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSesionesDia.setAdapter(adapter);

        viewModel.getMaterias(userId).observe(getViewLifecycleOwner(), adapter::setMaterias);

        viewModel.getFechaSeleccionada().observe(getViewLifecycleOwner(), fecha -> {
            fechaActual = fecha;
            binding.tvTituloDia.setText("Sesiones · " + DateTimeUtils.formatDisplayDate(fecha));
        });

        viewModel.getSesionesDelDia().observe(getViewLifecycleOwner(), sesiones -> {
            adapter.setSesiones(sesiones);
            boolean empty = (sesiones == null || sesiones.isEmpty());
            binding.tvDiaLibre.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        binding.calendarView.setOnDateChangeListener((cv, year, month, dayOfMonth) -> {
            String iso = DateTimeUtils.formatIsoDate(year, month, dayOfMonth);
            viewModel.seleccionarFecha(iso);
        });

        binding.fabAgregarEnFecha.setOnClickListener(v -> {
            Intent i = new Intent(requireContext(), RegistroSesionActivity.class);
            i.putExtra(RegistroSesionActivity.EXTRA_FECHA_INICIAL, fechaActual);
            startActivity(i);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
