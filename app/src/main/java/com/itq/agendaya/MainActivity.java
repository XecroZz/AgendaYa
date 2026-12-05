package com.itq.agendaya;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.itq.agendaya.ui.auth.LoginActivity;
import com.itq.agendaya.viewmodel.AuthViewModel;

public class MainActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;
    private MaterialToolbar topAppBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        topAppBar = findViewById(R.id.topAppBar);

        setupToolbar();
        setupObservers();

        // Cargar datos del perfil del usuario actual (nombre y rol)
        authViewModel.fetchCurrentUserProfile();
    }

    private void setupToolbar() {
        topAppBar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                authViewModel.signOut();
                goToLogin();
                return true;
            }
            return false;
        });
    }

    private void setupObservers() {
        authViewModel.getUserLiveData().observe(this, usuario -> {
            if (usuario != null) {
                String badge = com.itq.agendaya.model.Usuario.ROL_NEGOCIO.equals(usuario.getRol()) ? " [Negocio]" : " [Cliente]";
                topAppBar.setTitle(usuario.getNombre() + badge);
            }
        });

        authViewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                // Manejar error si no se pudo cargar perfil
                authViewModel.clearError();
            }
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
