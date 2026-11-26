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

import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.databinding.FragmentInicioBinding;
import com.upds.studyplan.ui.activities.MotivacionActivity;
import com.upds.studyplan.ui.activities.RegistroSesionActivity;
import com.upds.studyplan.ui.adapters.SesionAdapter;
import com.upds.studyplan.utils.DateTimeUtils;
import com.upds.studyplan.utils.SessionManager;
import com.upds.studyplan.viewmodel.MainViewModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InicioFragment extends Fragment {

    private FragmentInicioBinding binding;
    private MainViewModel viewModel;
    private SessionManager sessionManager;
    private SesionAdapter adapter;

    private final Map<Integer, Materia> materiaMap = new HashMap<>();
    private MetaSemanal metaActual;
    private double horasCompletadasSemana = 0.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInicioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        int userId = sessionManager.getUserId();

        binding.tvSaludo.setText("¡Hola, " + sessionManager.getUserName() + "!");

        adapter = new SesionAdapter(new SesionAdapter.OnSesionClickListener() {
            @Override
            public void onSesionClick(SesionEstudio sesion) {
                Intent i = new Intent(requireContext(), RegistroSesionActivity.class);
                i.putExtra(RegistroSesionActivity.EXTRA_SESION_ID, sesion.idSesion);
                startActivity(i);
            }

            @Override
            public void onToggleCompletada(SesionEstudio sesion) {
                String nuevoEstado = "Completada".equalsIgnoreCase(sesion.estado) ? "Pendiente" : "Completada";
                viewModel.cambiarEstadoSesion(sesion.idSesion, nuevoEstado);
            }
        });

        binding.rvSesionesHoy.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSesionesHoy.setAdapter(adapter);

        binding.btnNuevaSesion.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), RegistroSesionActivity.class))
        );

        viewModel.getMaterias(userId).observe(getViewLifecycleOwner(), materias -> {
            materiaMap.clear();
            if (materias != null) {
                for (Materia m : materias) {
                    materiaMap.put(m.idMateria, m);
                }
            }
            adapter.setMaterias(materias);
        });

        viewModel.getSesionesDeHoy(userId).observe(getViewLifecycleOwner(), sesiones -> {
            adapter.setSesiones(sesiones);
            boolean empty = (sesiones == null || sesiones.isEmpty());
            binding.tvSinSesionesHoy.setVisibility(empty ? View.VISIBLE : View.GONE);
        });

        viewModel.getProximaSesion(userId).observe(getViewLifecycleOwner(), proxima -> {
            if (proxima != null) {
                Materia m = materiaMap.get(proxima.idMateria);
                binding.tvProximaMateria.setText(m != null ? m.nombreMat : "Sesión programada");
                binding.tvProximaHorario.setText(
                        DateTimeUtils.formatDisplayDate(proxima.fecha) + " · " +
                                proxima.horaInicio + " - " + proxima.horaFin
                );
            } else {
                binding.tvProximaMateria.setText("Sin próximas sesiones");
                binding.tvProximaHorario.setText("Planifica tu siguiente bloque de estudio");
            }
        });

        viewModel.getMetaActiva(userId).observe(getViewLifecycleOwner(), meta -> {
            metaActual = meta;
            actualizarBarraMeta();
        });

        viewModel.getCompletadasSemanaActual(userId).observe(getViewLifecycleOwner(), completadas -> {
            double total = 0.0;
            if (completadas != null) {
                for (SesionEstudio s : completadas) {
                    total += DateTimeUtils.calcularDuracionHoras(s.horaInicio, s.horaFin);
                }
            }
            horasCompletadasSemana = total;
            actualizarBarraMeta();
        });
    }

    private void actualizarBarraMeta() {
        double objetivo = (metaActual != null && metaActual.horasObjetivo > 0) ? metaActual.horasObjetivo : 20.0;
        binding.tvMetaProgreso.setText(
                DateTimeUtils.formatHours(horasCompletadasSemana) + " / " +
                        DateTimeUtils.formatHours(objetivo) + " horas"
        );
        int porcentaje = (int) Math.min(100, Math.round((horasCompletadasSemana / objetivo) * 100));
        binding.progressMeta.setProgress(porcentaje);

        // Disparar pantalla de motivacion si alcanzo la meta y no ha sido notificada (CU06)
        if (metaActual != null && horasCompletadasSemana >= objetivo && !metaActual.logroNotificado) {
            viewModel.marcarLogroNotificado(metaActual.idMeta);
            startActivity(new Intent(requireContext(), MotivacionActivity.class));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
