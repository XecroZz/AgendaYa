package com.itq.agendaya.viewmodel;

import androidx.lifecycle.ViewModel;
import com.itq.agendaya.repository.AuthRepository;

public class AuthViewModel extends ViewModel {
    private AuthRepository authRepository;

    public AuthViewModel() {
        authRepository = new AuthRepository();
    }
}
