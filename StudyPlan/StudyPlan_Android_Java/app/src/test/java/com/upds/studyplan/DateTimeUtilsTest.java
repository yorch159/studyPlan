package com.upds.studyplan;

import com.upds.studyplan.utils.DateTimeUtils;
import com.upds.studyplan.utils.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DateTimeUtilsTest {

    @Test
    public void calcularDuracionHoras_rangoValido_retornaDecimalExacto() {
        double duracion = DateTimeUtils.calcularDuracionHoras("10:00", "11:30");
        assertEquals(1.5, duracion, 0.001);
    }

    @Test
    public void esHorarioValido_horaFinMenorOIgual_retornaFalse() {
        assertFalse(ValidationUtils.esHorarioValido("14:00", "13:00"));
        assertFalse(ValidationUtils.esHorarioValido("14:00", "14:00"));
    }

    @Test
    public void esHorarioValido_horaFinMayor_retornaTrue() {
        assertTrue(ValidationUtils.esHorarioValido("08:00", "09:30"));
    }
}
