package com.itq.agendaya.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.itq.agendaya.MainActivity;
import com.itq.agendaya.R;
import com.itq.agendaya.model.Usuario;
import com.itq.agendaya.util.AuthValidator;
import com.itq.agendaya.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;

    private TextInputLayout tilName, tilPhone, tilEmail, tilPassword;
    private TextInputEditText etName, etPhone, etEmail, etPassword;
    private MaterialButtonToggleGroup toggleRole;
    private Button btnRegister;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        tilName = findViewById(R.id.tilName);
        etName = findViewById(R.id.etName);
        tilPhone = findViewById(R.id.tilPhone);
        etPhone = findViewById(R.id.etPhone);
        tilEmail = findViewById(R.id.tilEmail);
        etEmail = findViewById(R.id.etEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etPassword = findViewById(R.id.etPassword);
        toggleRole = findViewById(R.id.toggleRole);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);

        setupObservers();

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void setupObservers() {
        authViewModel.getUserLiveData().observe(this, usuario -> {
            if (usuario != null) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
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
            btnRegister.setEnabled(isLoading == null || !isLoading);
        });
    }

    private void attemptRegister() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);

        boolean isValid = true;

        if (!AuthValidator.isValidName(name)) {
            tilName.setError(getString(R.string.error_invalid_name));
            isValid = false;
        }

        if (!AuthValidator.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }

        if (!AuthValidator.isValidPassword(password)) {
            tilPassword.setError(getString(R.string.error_invalid_password));
            isValid = false;
        }

        if (isValid) {
            String role = toggleRole.getCheckedButtonId() == R.id.btnRoleNegocio ? Usuario.ROL_NEGOCIO : Usuario.ROL_CLIENTE;

            Usuario newUser = new Usuario();
            newUser.setNombre(name);
            newUser.setTelefono(phone);
            newUser.setCorreo(email);
            newUser.setRol(role);

            authViewModel.register(newUser, password);
        }
    }
}
