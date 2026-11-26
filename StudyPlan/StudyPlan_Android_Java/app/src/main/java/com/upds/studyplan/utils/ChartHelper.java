package com.upds.studyplan.utils;

import android.graphics.Color;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ChartHelper {

    public static class MateriaSlice {
        public final String nombre;
        public final double horas;
        public final String hexColor;

        public MateriaSlice(String nombre, double horas, String hexColor) {
            this.nombre = nombre;
            this.horas = horas;
            this.hexColor = hexColor;
        }
    }

    public static void configurarGraficoDonut(PieChart pieChart, List<MateriaSlice> slices) {
        if (slices == null || slices.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("Completa sesiones para ver tu distribución");
            pieChart.setNoDataTextColor(Color.parseColor("#6B7280"));
            pieChart.invalidate();
            return;
        }

        // Ordenar descendente por horas
        List<MateriaSlice> sorted = new ArrayList<>(slices);
        Collections.sort(sorted, (a, b) -> Double.compare(b.horas, a.horas));

        // Si hay 6 o mas materias, agrupar las menores en "Otras" (HU13 / QA_09)
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        if (sorted.size() >= 6) {
            for (int i = 0; i < 4; i++) {
                MateriaSlice s = sorted.get(i);
                entries.add(new PieEntry((float) s.horas, s.nombre));
                colors.add(parseColorSafe(s.hexColor));
            }
            double otrasHoras = 0;
            for (int i = 4; i < sorted.size(); i++) {
                otrasHoras += sorted.get(i).horas;
            }
            if (otrasHoras > 0) {
                entries.add(new PieEntry((float) otrasHoras, "Otras"));
                colors.add(Color.parseColor("#BDC3C7"));
            }
        } else {
            for (MateriaSlice s : sorted) {
                entries.add(new PieEntry((float) s.horas, s.nombre));
                colors.add(parseColorSafe(s.hexColor));
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(11f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));

        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setHoleRadius(55f);
        pieChart.setTransparentCircleRadius(60f);
        pieChart.setDrawEntryLabels(false);

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.CENTER);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        legend.setOrientation(Legend.LegendOrientation.VERTICAL);
        legend.setDrawInside(false);
        legend.setTextSize(12f);
        legend.setTextColor(Color.parseColor("#1F2937"));

        pieChart.animateY(600);
        pieChart.invalidate();
    }

    private static int parseColorSafe(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            return Color.parseColor("#4A56E2");
        }
    }
}
