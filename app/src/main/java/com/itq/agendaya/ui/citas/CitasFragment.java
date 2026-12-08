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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Cita;
import com.itq.agendaya.model.Usuario;
import com.itq.agendaya.ui.adapter.CitaAdapter;
import com.itq.agendaya.util.CalendarHelper;
import com.itq.agendaya.util.NotificationHelper;
import com.itq.agendaya.viewmodel.AuthViewModel;
import com.itq.agendaya.viewmodel.CitasViewModel;

import java.util.ArrayList;

public class CitasFragment extends Fragment implements CitaAdapter.OnCitaActionListener {

    private CitasViewModel citasViewModel;
    private AuthViewModel authViewModel;
    private CitaAdapter adapter;
    private RecyclerView recycler;
    private TextView tvEmpty;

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

        recycler = view.findViewById(R.id.recyclerCitas);
        tvEmpty = view.findViewById(R.id.tvEmptyCitas);

        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CitaAdapter(this);
        recycler.setAdapter(adapter);

        setupObservers();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCitas();
    }

    private void cargarCitas() {
        Usuario usuario = authViewModel.getUserLiveData().getValue();
        if (usuario != null) {
            citasViewModel.cargarCitasUsuario(usuario.getUid(), usuario.getRol());
        } else {
            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
            if (firebaseUser != null) {
                authViewModel.fetchCurrentUserProfile();
            }
        }
    }

    private void setupObservers() {
        authViewModel.getUserLiveData().observe(getViewLifecycleOwner(), usuario -> {
            if (usuario != null) {
                citasViewModel.cargarCitasUsuario(usuario.getUid(), usuario.getRol());
            }
        });

        citasViewModel.getCitasLiveData().observe(getViewLifecycleOwner(), citas -> {
            if (citas != null && !citas.isEmpty()) {
                tvEmpty.setVisibility(View.GONE);
                recycler.setVisibility(View.VISIBLE);
                adapter.setCitas(citas);
            } else {
                tvEmpty.setVisibility(View.VISIBLE);
                recycler.setVisibility(View.GONE);
                adapter.setCitas(new ArrayList<>());
            }
        });

        citasViewModel.getSuccessLiveData().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                Toast.makeText(getContext(), "Operación realizada con éxito.", Toast.LENGTH_SHORT).show();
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
        if (cita != null) {
            citasViewModel.cancelarCita(cita);
            NotificationHelper.cancelarRecordatorio(requireContext(), cita.getId());
        }
    }

    @Override
    public void onAgregarCalendario(Cita cita) {
        if (cita != null) {
            CalendarHelper.agregarCitaAlCalendario(requireContext(), cita);
        }
    }

    @Override
    public void onProbarAviso(Cita cita) {
        if (cita != null) {
            NotificationHelper.programarRecordatorioPrueba(requireContext(), cita);
            Toast.makeText(requireContext(), "Recordatorio de prueba programado para dentro de 5 segundos.", Toast.LENGTH_SHORT).show();
        }
    }
}
