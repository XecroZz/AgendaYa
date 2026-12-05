package com.itq.agendaya.repository;

import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.itq.agendaya.model.Usuario;

public class AuthRepository {

    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;

    public AuthRepository() {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public void signIn(String email, String password, MutableLiveData<Usuario> userLiveData, MutableLiveData<String> errorLiveData) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> fetchUserRole(authResult.getUser().getUid(), userLiveData, errorLiveData))
                .addOnFailureListener(e -> errorLiveData.setValue(getSpanishErrorMessage(e)));
    }

    public void register(Usuario usuario, String password, MutableLiveData<Usuario> userLiveData, MutableLiveData<String> errorLiveData) {
        firebaseAuth.createUserWithEmailAndPassword(usuario.getCorreo(), password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    usuario.setUid(uid);
                    firestore.collection("usuarios").document(uid).set(usuario)
                            .addOnSuccessListener(aVoid -> userLiveData.setValue(usuario))
                            .addOnFailureListener(e -> errorLiveData.setValue("Error al guardar perfil: " + e.getLocalizedMessage()));
                })
                .addOnFailureListener(e -> errorLiveData.setValue(getSpanishErrorMessage(e)));
    }

    public void fetchUserRole(String uid, MutableLiveData<Usuario> userLiveData, MutableLiveData<String> errorLiveData) {
        firestore.collection("usuarios").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Usuario usuario = documentSnapshot.toObject(Usuario.class);
                        userLiveData.setValue(usuario);
                    } else {
                        errorLiveData.setValue("El perfil del usuario no existe.");
                    }
                })
                .addOnFailureListener(e -> errorLiveData.setValue("Error al obtener perfil: " + e.getLocalizedMessage()));
    }

    public void signOut() {
        firebaseAuth.signOut();
    }

    private String getSpanishErrorMessage(Exception e) {
        String msg = e.getMessage();
        if (msg == null) return "Error de autenticación.";
        if (msg.contains("password")) return "Contraseña incorrecta o inválida.";
        if (msg.contains("email")) return "Formato de correo inválido o ya está en uso.";
        if (msg.contains("no user record")) return "No existe una cuenta con este correo.";
        return "Error: " + msg;
    }
}
