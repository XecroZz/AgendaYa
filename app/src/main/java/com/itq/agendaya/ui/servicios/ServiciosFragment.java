package com.itq.agendaya.ui.servicios;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Servicio;
import com.itq.agendaya.model.Usuario;
import com.itq.agendaya.ui.adapter.ServicioAdapter;
import com.itq.agendaya.viewmodel.AuthViewModel;
import com.itq.agendaya.viewmodel.ServiciosViewModel;

import java.util.Arrays;

public class ServiciosFragment extends Fragment {

    private ServiciosViewModel serviciosViewModel;
    private AuthViewModel authViewModel;
    private ServicioAdapter adapter;
    private String currentCategory = "Todos";
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_servicios, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        serviciosViewModel = new ViewModelProvider(this).get(ServiciosViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        RecyclerView recycler = view.findViewById(R.id.recyclerServicios);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ServicioAdapter();
        recycler.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddService);
        TextInputEditText etSearch = view.findViewById(R.id.etSearch);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupCategorias);

        authViewModel.getUserLiveData().observe(getViewLifecycleOwner(), usuario -> {
            if (usuario != null && Usuario.ROL_NEGOCIO.equals(usuario.getRol())) {
                fab.setVisibility(View.VISIBLE);
            } else {
                fab.setVisibility(View.GONE);
            }
        });

        serviciosViewModel.getServiciosLiveData().observe(getViewLifecycleOwner(), servicios -> {
            serviciosViewModel.setAllServicios(servicios);
            adapter.setServicios(servicios);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString();
                serviciosViewModel.filtrarServicios(currentQuery, currentCategory);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                if (id == R.id.chipTodos) currentCategory = "Todos";
                else if (id == R.id.chipBarberia) currentCategory = "Barbería";
                else if (id == R.id.chipSalud) currentCategory = "Salud";
                else if (id == R.id.chipTaller) currentCategory = "Taller";
                else if (id == R.id.chipEstetica) currentCategory = "Estética";
                else if (id == R.id.chipAsesoria) currentCategory = "Asesoría";

                serviciosViewModel.filtrarServicios(currentQuery, currentCategory);
            }
        });

        fab.setOnClickListener(v -> mostrarDialogoCrearServicio());
    }

    private void mostrarDialogoCrearServicio() {
        Usuario usuario = authViewModel.getUserLiveData().getValue();
        if (usuario == null || !Usuario.ROL_NEGOCIO.equals(usuario.getRol())) {
            Toast.makeText(getContext(), "Solo cuentas de negocio pueden publicar servicios.", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        final EditText etTitulo = new EditText(getContext());
        etTitulo.setHint("Título del servicio");
        layout.addView(etTitulo);

        final EditText etCategoria = new EditText(getContext());
        etCategoria.setHint("Categoría (ej: Barbería, Salud, Taller)");
        layout.addView(etCategoria);

        final EditText etDescripcion = new EditText(getContext());
        etDescripcion.setHint("Descripción");
        layout.addView(etDescripcion);

        final EditText etPrecio = new EditText(getContext());
        etPrecio.setHint("Precio ($)");
        etPrecio.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etPrecio);

        final EditText etDuracion = new EditText(getContext());
        etDuracion.setHint("Duración en minutos");
        etDuracion.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etDuracion);

        final EditText etDireccion = new EditText(getContext());
        etDireccion.setHint("Dirección");
        layout.addView(etDireccion);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Publicar Nuevo Servicio")
                .setView(layout)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String titulo = etTitulo.getText().toString().trim();
                    String categoria = etCategoria.getText().toString().trim();
                    String descripcion = etDescripcion.getText().toString().trim();
                    String precioStr = etPrecio.getText().toString().trim();
                    String duracionStr = etDuracion.getText().toString().trim();
                    String direccion = etDireccion.getText().toString().trim();

                    if (titulo.isEmpty() || categoria.isEmpty()) {
                        Toast.makeText(getContext(), "El título y la categoría son requeridos.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double precio = 100.0;
                    try { precio = Double.parseDouble(precioStr); } catch (Exception ignored) {}

                    int duracion = 30;
                    try { duracion = Integer.parseInt(duracionStr); } catch (Exception ignored) {}

                    Servicio s = new Servicio();
                    s.setProveedorId(usuario.getUid());
                    s.setNombreNegocio(usuario.getNombre());
                    s.setTitulo(titulo);
                    s.setCategoria(categoria);
                    s.setDescripcion(descripcion);
                    s.setPrecio(precio);
                    s.setDuracionMinutos(duracion);
                    s.setDireccion(direccion.isEmpty() ? "Dirección local" : direccion);
                    s.setHorariosDisponibles(Arrays.asList("09:00", "10:00", "11:00", "12:00", "16:00", "17:00"));

                    serviciosViewModel.crearServicio(s);
                    Toast.makeText(getContext(), "Servicio publicado con éxito.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
