package com.itq.agendaya.ui.citas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Cita;
import com.itq.agendaya.ui.adapter.CitaAdapter;
import com.itq.agendaya.viewmodel.AuthViewModel;
import com.itq.agendaya.viewmodel.CitasViewModel;

public class CitasFragment extends Fragment implements CitaAdapter.OnCitaActionListener {

    private CitasViewModel citasViewModel;
    private AuthViewModel authViewModel;
    private CitaAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_citas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        citasViewModel = new ViewModelProvider(this).get(CitasViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        RecyclerView recycler = view.findViewById(R.id.recyclerCitas);
        TextView tvEmpty = view.findViewById(R.id.tvEmptyCitas);

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CitaAdapter(this);
        recycler.setAdapter(adapter);

        authViewModel.getUserLiveData().observe(getViewLifecycleOwner(), usuario -> {
            if (usuario != null) {
                citasViewModel.cargarCitasUsuario(usuario.getUid(), usuario.getRol());
            }
        });

        citasViewModel.getCitasLiveData().observe(getViewLifecycleOwner(), citas -> {
            if (citas != null && !citas.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                adapter.setCitas(citas);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                adapter.setCitas(new java.util.ArrayList<>());
            }
        });

        citasViewModel.getSuccessLiveData().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                Toast.makeText(getContext(), "Cita cancelada con éxito.", Toast.LENGTH_SHORT).show();
            }
        });

        citasViewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onCancelarCita(Cita cita) {
        citasViewModel.cancelarCita(cita);
    }

    @Override
    public void onAgregarCalendario(Cita cita) {
        Toast.makeText(getContext(), "Agregar al calendario en Fase 4", Toast.LENGTH_SHORT).show();
    }
}
