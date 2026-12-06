package com.itq.agendaya.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.itq.agendaya.model.Servicio;
import com.itq.agendaya.repository.AgendaRepository;
import java.util.ArrayList;
import java.util.List;

public class ServiciosViewModel extends ViewModel {

    private final AgendaRepository repository;
    private final MutableLiveData<List<Servicio>> serviciosLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    private List<Servicio> allServicios = new ArrayList<>();

    public ServiciosViewModel() {
        repository = new AgendaRepository();
        repository.obtenerServicios(serviciosLiveData);
    }

    public LiveData<List<Servicio>> getServiciosLiveData() {
        return serviciosLiveData;
    }

    public LiveData<Boolean> getSuccessLiveData() {
        return successLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void crearServicio(Servicio servicio) {
        repository.crearServicio(servicio, successLiveData, errorLiveData);
    }

    public void setAllServicios(List<Servicio> list) {
        this.allServicios = list != null ? list : new ArrayList<>();
    }

    public void filtrarServicios(String query, String categoria) {
        List<Servicio> filtrados = new ArrayList<>();
        for (Servicio s : allServicios) {
            boolean matchQuery = query == null || query.isEmpty() || s.getTitulo().toLowerCase().contains(query.toLowerCase()) || s.getNombreNegocio().toLowerCase().contains(query.toLowerCase());
            boolean matchCategoria = categoria == null || categoria.equals("Todos") || categoria.equals(s.getCategoria());
            if (matchQuery && matchCategoria) {
                filtrados.add(s);
            }
        }
        serviciosLiveData.setValue(filtrados);
    }
}
