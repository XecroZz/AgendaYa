package com.itq.agendaya.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.itq.agendaya.MainActivity;
import com.itq.agendaya.R;
import com.itq.agendaya.util.AuthValidator;
import com.itq.agendaya.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private MaterialButton btnRegisterLink;
    private ProgressBar progressBar;
    private Chip chipDemoCliente;
    private Chip chipDemoNegocio;
    private LinearLayout llDemos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Si ya está logueado, ir a MainActivity
        if (authViewModel.getCurrentUser() != null) {
            goToMainActivity();
            return;
        }

        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegisterLink = findViewById(R.id.btnRegisterLink);
        progressBar = findViewById(R.id.progressBar);
        chipDemoCliente = findViewById(R.id.chipDemoCliente);
        chipDemoNegocio = findViewById(R.id.chipDemoNegocio);
        llDemos = findViewById(R.id.llDemos);

        setupObservers();
        setupListeners();
    }

    private void setupObservers() {
        authViewModel.getUserLiveData().observe(this, usuario -> {
            if (usuario != null) {
                goToMainActivity();
            }
        });

        authViewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                authViewModel.setLoading(false);
                authViewModel.clearError();
            }
        });

        authViewModel.getLoadingLiveData().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading != null && isLoading ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(isLoading == null || !isLoading);
            btnRegisterLink.setEnabled(isLoading == null || !isLoading);
            llDemos.setVisibility((isLoading != null && isLoading) ? View.GONE : View.VISIBLE);
        });
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        btnRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        chipDemoCliente.setOnClickListener(v -> {
            etEmail.setText("cliente@agendaya.com");
            etPassword.setText("AgendaYa123!");
        });

        chipDemoNegocio.setOnClickListener(v -> {
            etEmail.setText("negocio@agendaya.com");
            etPassword.setText("AgendaYa123!");
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilEmail.setError(null);
        tilPassword.setError(null);

        boolean isValid = true;

        if (!AuthValidator.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }

        if (!AuthValidator.isValidPassword(password)) {
            tilPassword.setError(getString(R.string.error_invalid_password));
            isValid = false;
        }

        if (isValid) {
            authViewModel.signIn(email, password);
        }
    }

    private void goToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
