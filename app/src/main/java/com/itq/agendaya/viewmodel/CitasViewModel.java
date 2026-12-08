package com.itq.agendaya.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.itq.agendaya.model.Cita;
import com.itq.agendaya.repository.AgendaRepository;
import java.util.List;
import java.util.UUID;

public class CitasViewModel extends ViewModel {

    private final AgendaRepository repository;
    private final MutableLiveData<List<Cita>> citasLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<String>> horariosOcupadosLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public CitasViewModel() {
        repository = new AgendaRepository();
    }

    public LiveData<List<Cita>> getCitasLiveData() { return citasLiveData; }
    public LiveData<List<String>> getHorariosOcupadosLiveData() { return horariosOcupadosLiveData; }
    public LiveData<Boolean> getSuccessLiveData() { return successLiveData; }
    public LiveData<String> getErrorLiveData() { return errorLiveData; }

    public void cargarCitasUsuario(String uid, String rol) {
        repository.obtenerCitasPorUsuario(uid, rol, citasLiveData, errorLiveData);
    }

    public void cargarHorariosOcupados(String servicioId, String fecha) {
        repository.obtenerHorariosOcupados(servicioId, fecha, horariosOcupadosLiveData);
    }

    public void reservarCita(Cita cita) {
        if (cita.getId() == null || cita.getId().isEmpty()) {
            cita.setId(UUID.randomUUID().toString());
        }
        cita.setCreadaEn(System.currentTimeMillis());
        repository.reservarCitaConTransaccion(cita, successLiveData, errorLiveData);
    }

    public void cancelarCita(Cita cita) {
        repository.cancelarCitaConTransaccion(cita, successLiveData, errorLiveData);
    }
}
