package com.upds.studyplan.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.MetaSemanal;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.databinding.FragmentEstadisticasBinding;
import com.upds.studyplan.utils.ChartHelper;
import com.upds.studyplan.utils.DateTimeUtils;
import com.upds.studyplan.utils.SessionManager;
import com.upds.studyplan.viewmodel.EstadisticasViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EstadisticasFragment extends Fragment {

    private FragmentEstadisticasBinding binding;
    private EstadisticasViewModel viewModel;

    private List<SesionEstudio> completadasActual = new ArrayList<>();
    private List<SesionEstudio> completadasAnterior = new ArrayList<>();
    private final Map<Integer, Materia> materiaMap = new HashMap<>();
    private MetaSemanal metaActual;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEstadisticasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int userId = new SessionManager(requireContext()).getUserId();
        viewModel = new ViewModelProvider(this).get(EstadisticasViewModel.class);

        viewModel.getMaterias(userId).observe(getViewLifecycleOwner(), materias -> {
            materiaMap.clear();
            if (materias != null) {
                for (Materia m : materias) {
                    materiaMap.put(m.idMateria, m);
                }
            }
            actualizarEstadisticas();
        });

        viewModel.getCompletadasSemanaActual(userId).observe(getViewLifecycleOwner(), list -> {
            completadasActual = list != null ? list : new ArrayList<>();
            actualizarEstadisticas();
        });

        viewModel.getCompletadasSemanaAnterior(userId).observe(getViewLifecycleOwner(), list -> {
            completadasAnterior = list != null ? list : new ArrayList<>();
            actualizarEstadisticas();
        });

        viewModel.getMetaActiva(userId).observe(getViewLifecycleOwner(), meta -> {
            metaActual = meta;
            actualizarEstadisticas();
        });
    }

    private void actualizarEstadisticas() {
        double totalActual = 0.0;
        Map<Integer, Double> horasPorMateria = new HashMap<>();

        for (SesionEstudio s : completadasActual) {
            double h = DateTimeUtils.calcularDuracionHoras(s.horaInicio, s.horaFin);
            totalActual += h;
            horasPorMateria.put(s.idMateria, horasPorMateria.getOrDefault(s.idMateria, 0.0) + h);
        }

        double totalAnterior = 0.0;
        for (SesionEstudio s : completadasAnterior) {
            totalAnterior += DateTimeUtils.calcularDuracionHoras(s.horaInicio, s.horaFin);
        }

        binding.tvTotalHoras.setText(DateTimeUtils.formatHours(totalActual) + " h");

        if (totalAnterior > 0) {
            double diffPct = ((totalActual - totalAnterior) / totalAnterior) * 100.0;
            String sign = diffPct >= 0 ? "+" : "";
            binding.tvTendencia.setText(String.format(Locale.US, "%s%.0f%% vs. semana anterior", sign, diffPct));
        } else if (totalActual > 0) {
            binding.tvTendencia.setText("+100% vs. semana anterior");
        } else {
            binding.tvTendencia.setText("Sin variación registrada");
        }

        double objetivo = (metaActual != null && metaActual.horasObjetivo > 0) ? metaActual.horasObjetivo : 20.0;
        binding.tvMetaResumen.setText(
                DateTimeUtils.formatHours(totalActual) + " / " + DateTimeUtils.formatHours(objetivo) + " h"
        );
        int pct = (int) Math.min(100, Math.round((totalActual / objetivo) * 100));
        binding.progressMetaStats.setProgress(pct);

        List<ChartHelper.MateriaSlice> slices = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : horasPorMateria.entrySet()) {
            if (entry.getValue() <= 0) continue;
            Materia m = materiaMap.get(entry.getKey());
            String nombre = m != null ? m.nombreMat : "Materia";
            String color = m != null ? m.hexColor : "#4A56E2";
            slices.add(new ChartHelper.MateriaSlice(nombre, entry.getValue(), color));
        }

        ChartHelper.configurarGraficoDonut(binding.pieChartDistribucion, slices);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
