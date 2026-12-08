package com.itq.agendaya.ui.servicios;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Cita;
import com.itq.agendaya.model.Usuario;
import com.itq.agendaya.util.AgendaValidator;
import com.itq.agendaya.util.CalendarHelper;
import com.itq.agendaya.util.NotificationHelper;
import com.itq.agendaya.viewmodel.AuthViewModel;
import com.itq.agendaya.viewmodel.CitasViewModel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReservarCitaActivity extends AppCompatActivity {

    private CitasViewModel citasViewModel;
    private AuthViewModel authViewModel;

    private String servicioId, titulo, negocio, proveedorId, direccion;
    private double precio;
    private int duracion;
    private List<String> horarios;

    private String fechaSeleccionada = null;
    private String horaSeleccionada = null;
    private Usuario usuarioActual = null;
    private Cita ultimaCitaReservada = null;

    private Button btnFecha, btnConfirmar;
    private ChipGroup chipGroupHorarios;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservar_cita);

        citasViewModel = new ViewModelProvider(this).get(CitasViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        servicioId = getIntent().getStringExtra("servicioId");
        titulo = getIntent().getStringExtra("titulo");
        negocio = getIntent().getStringExtra("negocio");
        proveedorId = getIntent().getStringExtra("proveedorId");
        direccion = getIntent().getStringExtra("direccion");
        precio = getIntent().getDoubleExtra("precio", 0);
        duracion = getIntent().getIntExtra("duracion", 0);
        horarios = getIntent().getStringArrayListExtra("horarios");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvTitulo = findViewById(R.id.tvTitulo);
        TextView tvNegocio = findViewById(R.id.tvNegocio);
        TextView tvPrecioDuracion = findViewById(R.id.tvPrecioDuracion);
        btnFecha = findViewById(R.id.btnFecha);
        btnConfirmar = findViewById(R.id.btnConfirmar);
        chipGroupHorarios = findViewById(R.id.chipGroupHorarios);

        tvTitulo.setText(titulo);
        tvNegocio.setText(negocio);
        tvPrecioDuracion.setText(AgendaValidator.formatPrecio(precio) + " • " + duracion + " min");

        setupObservers();

        btnFecha.setOnClickListener(v -> showDatePicker());

        chipGroupHorarios.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = findViewById(checkedIds.get(0));
                horaSeleccionada = chip.getText().toString();
                btnConfirmar.setEnabled(true);
            } else {
                horaSeleccionada = null;
                btnConfirmar.setEnabled(false);
            }
        });

        btnConfirmar.setOnClickListener(v -> intentarReserva());

        // Recuperar el usuario actual de auth
        authViewModel.fetchCurrentUserProfile();
    }

    private void setupObservers() {
        authViewModel.getUserLiveData().observe(this, usuario -> {
            usuarioActual = usuario;
        });

        citasViewModel.getHorariosOcupadosLiveData().observe(this, ocupados -> {
            poblarHorarios(ocupados);
        });

        citasViewModel.getSuccessLiveData().observe(this, success -> {
            if (success != null && success) {
                if (ultimaCitaReservada != null) {
                    NotificationHelper.mostrarNotificacionConfirmacion(this, ultimaCitaReservada);
                    NotificationHelper.programarRecordatorio(this, ultimaCitaReservada);
                    mostrarDialogoExito(ultimaCitaReservada);
                } else {
                    Toast.makeText(this, "Reserva confirmada exitosamente.", Toast.LENGTH_LONG).show();
                    finish();
                }
            }
        });

        citasViewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                btnConfirmar.setEnabled(true); // permitir reintentar
            }
        });
    }

    private void mostrarDialogoExito(Cita cita) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("¡Cita confirmada!")
                .setMessage("Tu reserva para " + cita.getServicioTitulo() + " el " + cita.getFecha() + " a las " + cita.getHora() + " ha sido confirmada.")
                .setPositiveButton("Agregar al calendario", (dialog, which) -> {
                    CalendarHelper.agregarCitaAlCalendario(ReservarCitaActivity.this, cita);
                    finish();
                })
                .setNegativeButton("Listo", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void showDatePicker() {
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now())
                .build();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Seleccionar fecha")
                .setCalendarConstraints(constraints)
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            fechaSeleccionada = sdf.format(new Date(selection));
            btnFecha.setText("Fecha: " + fechaSeleccionada);

            citasViewModel.cargarHorariosOcupados(servicioId, fechaSeleccionada);
        });

        picker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void poblarHorarios(List<String> ocupados) {
        chipGroupHorarios.removeAllViews();
        horaSeleccionada = null;
        btnConfirmar.setEnabled(false);

        if (horarios == null) return;

        for (String h : horarios) {
            Chip chip = new Chip(this);
            chip.setText(h);
            chip.setCheckable(true);
            if (ocupados != null && ocupados.contains(h)) {
                chip.setEnabled(false);
                chip.setText(h + " (Ocupado)");
            }
            chipGroupHorarios.addView(chip);
        }
    }

    private void intentarReserva() {
        if (usuarioActual == null || fechaSeleccionada == null || horaSeleccionada == null) return;

        btnConfirmar.setEnabled(false);

        String slotKey = AgendaValidator.buildSlotKey(servicioId, fechaSeleccionada, horaSeleccionada);

        Cita cita = new Cita();
        cita.setServicioId(servicioId);
        cita.setServicioTitulo(titulo);
        cita.setNombreNegocio(negocio);
        cita.setDireccion(direccion);
        cita.setClienteId(usuarioActual.getUid());
        cita.setClienteNombre(usuarioActual.getNombre());
        cita.setProveedorId(proveedorId);
        cita.setFecha(fechaSeleccionada);
        cita.setHora(horaSeleccionada);
        cita.setDuracionMinutos(duracion);
        cita.setPrecio(precio);
        cita.setEstado(Cita.ESTADO_CONFIRMADA);
        cita.setSlotKey(slotKey);

        ultimaCitaReservada = cita;
        citasViewModel.reservarCita(cita);
    }
}
