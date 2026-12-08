package com.itq.agendaya;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.itq.agendaya.ui.auth.LoginActivity;
import com.itq.agendaya.ui.citas.CitasFragment;
import com.itq.agendaya.ui.servicios.ServiciosFragment;
import com.itq.agendaya.util.NotificationHelper;
import com.itq.agendaya.viewmodel.AuthViewModel;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_POST_NOTIFICATIONS = 101;

    private AuthViewModel authViewModel;
    private MaterialToolbar topAppBar;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        topAppBar = findViewById(R.id.topAppBar);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        NotificationHelper.crearCanalNotificaciones(this);
        checkNotificationPermission();

        setupToolbar();
        setupObservers();
        setupNavigation();

        // Cargar datos del perfil del usuario actual (nombre y rol)
        authViewModel.fetchCurrentUserProfile();
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_POST_NOTIFICATIONS
                );
            }
        }
    }

    private void setupNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment;
            if (item.getItemId() == R.id.nav_citas) {
                fragment = new CitasFragment();
            } else {
                fragment = new ServiciosFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment, fragment)
                    .commit();
            return true;
        });

        // Seleccionar tab inicial
        bottomNavigation.setSelectedItemId(R.id.nav_servicios);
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
