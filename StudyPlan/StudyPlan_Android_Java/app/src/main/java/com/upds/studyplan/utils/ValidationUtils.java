package com.upds.studyplan.utils;

import android.util.Patterns;

public class ValidationUtils {

    public static boolean esHorarioValido(String horaInicio, String horaFin) {
        int inicio = DateTimeUtils.convertirAMinutos(horaInicio);
        int fin = DateTimeUtils.convertirAMinutos(horaFin);
        return inicio >= 0 && fin > inicio;
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && !correo.trim().isEmpty()
                && Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches();
    }

    public static boolean esPasswordValida(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean esTextoNoVacio(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }
}
