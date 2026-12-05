package com.itq.agendaya.viewmodel;

import androidx.lifecycle.ViewModel;
import com.itq.agendaya.repository.AgendaRepository;

public class CitasViewModel extends ViewModel {
    private AgendaRepository agendaRepository;

    public CitasViewModel() {
        agendaRepository = new AgendaRepository();
    }
}
