package com.itq.agendaya.ui.servicios;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Usuario;
import com.itq.agendaya.ui.adapter.ServicioAdapter;
import com.itq.agendaya.viewmodel.AuthViewModel;
import com.itq.agendaya.viewmodel.ServiciosViewModel;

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

        fab.setOnClickListener(v -> {
            // Placeholder para creación de servicio en Fase posterior
        });
    }
}
