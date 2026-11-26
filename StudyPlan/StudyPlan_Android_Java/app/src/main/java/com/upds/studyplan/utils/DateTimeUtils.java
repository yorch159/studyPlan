package com.upds.studyplan.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateTimeUtils {

    private static final SimpleDateFormat ISO_DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static final SimpleDateFormat DISPLAY_DATE_FORMAT =
            new SimpleDateFormat("dd MMM yyyy", new Locale("es", "ES"));

    public static String getTodayIso() {
        return ISO_DATE_FORMAT.format(new Date());
    }

    public static String formatIsoDate(int year, int monthZeroBased, int dayOfMonth) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, monthZeroBased, dayOfMonth);
        return ISO_DATE_FORMAT.format(cal.getTime());
    }

    public static String formatDisplayDate(String isoDate) {
        try {
            Date date = ISO_DATE_FORMAT.parse(isoDate);
            if (date != null) {
                if (isoDate.equals(getTodayIso())) {
                    return "Hoy, " + DISPLAY_DATE_FORMAT.format(date);
                }
                return DISPLAY_DATE_FORMAT.format(date);
            }
        } catch (ParseException ignored) {
        }
        return isoDate;
    }

    public static String[] getCurrentWeekRange() {
        return getWeekRangeOffset(0);
    }

    public static String[] getPreviousWeekRange() {
        return getWeekRangeOffset(-1);
    }

    private static String[] getWeekRangeOffset(int weekOffset) {
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.add(Calendar.WEEK_OF_YEAR, weekOffset);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        String start = ISO_DATE_FORMAT.format(cal.getTime());
        cal.add(Calendar.DAY_OF_WEEK, 6);
        String end = ISO_DATE_FORMAT.format(cal.getTime());
        return new String[]{start, end};
    }

    /**
     * Calcula la duracion en horas decimales entre horaInicio y horaFin (formato HH:MM).
     */
    public static double calcularDuracionHoras(String horaInicio, String horaFin) {
        int inicioMin = convertirAMinutos(horaInicio);
        int finMin = convertirAMinutos(horaFin);
        if (inicioMin < 0 || finMin < 0 || finMin <= inicioMin) {
            return 0.0;
        }
        return (finMin - inicioMin) / 60.0;
    }

    public static int convertirAMinutos(String hora24) {
        if (hora24 == null || !hora24.contains(":")) return -1;
        String[] parts = hora24.split(":");
        if (parts.length != 2) return -1;
        try {
            int h = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            return h * 60 + m;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String formatHours(double hours) {
        if (hours == Math.floor(hours)) {
            return String.format(Locale.US, "%.0f", hours);
        }
        return String.format(Locale.US, "%.1f", hours);
    }
}
