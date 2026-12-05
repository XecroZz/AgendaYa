package com.itq.agendaya.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.itq.agendaya.model.Usuario;
import com.itq.agendaya.repository.AuthRepository;

public class AuthViewModel extends ViewModel {
    private final AuthRepository authRepository;

    private final MutableLiveData<Usuario> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();

    public AuthViewModel() {
        authRepository = new AuthRepository();
    }

    public LiveData<Usuario> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public FirebaseUser getCurrentUser() {
        return authRepository.getCurrentUser();
    }

    public void signIn(String email, String password) {
        loadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        authRepository.signIn(email, password, userLiveData, errorLiveData);
        // Observaremos estos LiveData en la vista para apagar el loading
    }

    public void register(Usuario usuario, String password) {
        loadingLiveData.setValue(true);
        errorLiveData.setValue(null);
        authRepository.register(usuario, password, userLiveData, errorLiveData);
    }

    public void fetchCurrentUserProfile() {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user != null) {
            loadingLiveData.setValue(true);
            authRepository.fetchUserRole(user.getUid(), userLiveData, errorLiveData);
        }
    }

    public void signOut() {
        authRepository.signOut();
        userLiveData.setValue(null);
    }

    public void setLoading(boolean isLoading) {
        loadingLiveData.setValue(isLoading);
    }

    public void clearError() {
        errorLiveData.setValue(null);
    }
}
