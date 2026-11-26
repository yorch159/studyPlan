package com.upds.studyplan.ui.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Materia;
import com.upds.studyplan.data.entity.SesionEstudio;
import com.upds.studyplan.databinding.ActivityRegistroSesionBinding;
import com.upds.studyplan.utils.DateTimeUtils;
import com.upds.studyplan.utils.SessionManager;
import com.upds.studyplan.viewmodel.RegistroViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RegistroSesionActivity extends AppCompatActivity {

    public static final String EXTRA_SESION_ID = "extra_sesion_id";
    public static final String EXTRA_FECHA_INICIAL = "extra_fecha_inicial";

    private ActivityRegistroSesionBinding binding;
    private RegistroViewModel viewModel;
    private SessionManager sessionManager;

    private List<Materia> listaMaterias = new ArrayList<>();
    private String fechaSeleccionada;
    private String horaInicio = "10:00";
    private String horaFin = "11:30";
    private SesionEstudio sesionEditando = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroSesionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        viewModel = new ViewModelProvider(this).get(RegistroViewModel.class);

        String fechaExtra = getIntent().getStringExtra(EXTRA_FECHA_INICIAL);
        fechaSeleccionada = (fechaExtra != null && !fechaExtra.isEmpty())
                ? fechaExtra
                : DateTimeUtils.getTodayIso();

        actualizarTextosFechaHora();

        binding.btnVolver.setOnClickListener(v -> finish());
        binding.tvFecha.setOnClickListener(v -> mostrarDatePicker());
        binding.tvHoraInicio.setOnClickListener(v -> mostrarTimePicker(true));
        binding.tvHoraFin.setOnClickListener(v -> mostrarTimePicker(false));

        viewModel.getMaterias(sessionManager.getUserId()).observe(this, materias -> {
            listaMaterias = materias != null ? materias : new ArrayList<>();
            ArrayAdapter<Materia> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_dropdown_item,
                    listaMaterias
            );
            binding.spinnerMateria.setAdapter(adapter);
            if (sesionEditando != null) {
                seleccionarMateriaEnSpinner(sesionEditando.idMateria);
            }
        });

        int sesionId = getIntent().getIntExtra(EXTRA_SESION_ID, -1);
        if (sesionId != -1) {
            binding.tvTituloToolbar.setText("Editar sesión");
            binding.btnEliminarSesion.setVisibility(View.VISIBLE);
            viewModel.cargarSesion(sesionId);
        }

        viewModel.getSesionCargada().observe(this, sesion -> {
            if (sesion != null) {
                sesionEditando = sesion;
                fechaSeleccionada = sesion.fecha;
                horaInicio = sesion.horaInicio;
                horaFin = sesion.horaFin;
                actualizarTextosFechaHora();
                seleccionarMateriaEnSpinner(sesion.idMateria);
                binding.etNotas.setText(sesion.notas != null ? sesion.notas : "");

                if ("Completada".equalsIgnoreCase(sesion.estado)) {
                    binding.chipCompletada.setChecked(true);
                } else if ("Reprogramada".equalsIgnoreCase(sesion.estado)) {
                    binding.chipReprogramada.setChecked(true);
                } else {
                    binding.chipPendiente.setChecked(true);
                }
            }
        });

        viewModel.getErrorMessage().observe(this, err -> {
            if (err != null) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getOperacionExitosa().observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        binding.btnGuardar.setOnClickListener(v -> guardar());
        binding.btnEliminarSesion.setOnClickListener(v -> {
            if (sesionEditando != null) {
                viewModel.eliminarSesion(sesionEditando);
            }
        });
    }

    private void seleccionarMateriaEnSpinner(int idMateria) {
        for (int i = 0; i < listaMaterias.size(); i++) {
            if (listaMaterias.get(i).idMateria == idMateria) {
                binding.spinnerMateria.setSelection(i);
                break;
            }
        }
    }

    private void actualizarTextosFechaHora() {
        binding.tvFecha.setText(DateTimeUtils.formatDisplayDate(fechaSeleccionada));
        binding.tvHoraInicio.setText(horaInicio);
        binding.tvHoraFin.setText(horaFin);
    }

    private void mostrarDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            fechaSeleccionada = DateTimeUtils.formatIsoDate(year, month, dayOfMonth);
            actualizarTextosFechaHora();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void mostrarTimePicker(boolean esInicio) {
        String actual = esInicio ? horaInicio : horaFin;
        String[] parts = actual.split(":");
        int h = parts.length == 2 ? Integer.parseInt(parts[0]) : 10;
        int m = parts.length == 2 ? Integer.parseInt(parts[1]) : 0;

        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String formatted = String.format(Locale.US, "%02d:%02d", hourOfDay, minute);
            if (esInicio) {
                horaInicio = formatted;
            } else {
                horaFin = formatted;
            }
            actualizarTextosFechaHora();
        }, h, m, true).show();
    }

    private void guardar() {
        if (listaMaterias.isEmpty() || binding.spinnerMateria.getSelectedItem() == null) {
            Toast.makeText(this, "Seleccione una materia (agregue una en la pestaña Más)", Toast.LENGTH_SHORT).show();
            return;
        }

        Materia materia = (Materia) binding.spinnerMateria.getSelectedItem();
        String estado = "Pendiente";
        int checkedId = binding.chipGroupEstado.getCheckedChipId();
        if (checkedId == R.id.chipCompletada) {
            estado = "Completada";
        } else if (checkedId == R.id.chipReprogramada) {
            estado = "Reprogramada";
        }

        String notas = binding.etNotas.getText() != null ? binding.etNotas.getText().toString().trim() : "";

        if (sesionEditando != null) {
            sesionEditando.idMateria = materia.idMateria;
            sesionEditando.fecha = fechaSeleccionada;
            sesionEditando.horaInicio = horaInicio;
            sesionEditando.horaFin = horaFin;
            sesionEditando.estado = estado;
            sesionEditando.notas = notas;
            viewModel.guardarSesion(sesionEditando, true);
        } else {
            SesionEstudio nueva = new SesionEstudio(
                    materia.idMateria, fechaSeleccionada, horaInicio, horaFin, estado, notas
            );
            viewModel.guardarSesion(nueva, false);
        }
    }
}
