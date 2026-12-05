package com.itq.agendaya.viewmodel;

import androidx.lifecycle.ViewModel;
import com.itq.agendaya.repository.AgendaRepository;

public class ServiciosViewModel extends ViewModel {
    private AgendaRepository agendaRepository;

    public ServiciosViewModel() {
        agendaRepository = new AgendaRepository();
    }
}
