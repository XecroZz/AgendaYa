package com.itq.agendaya.model;

public class Usuario {
    public static final String ROL_CLIENTE = "CLIENTE";
    public static final String ROL_NEGOCIO = "NEGOCIO";

    private String uid;
    private String nombre;
    private String correo;
    private String telefono;
    private String rol;

    // Constructor vacío requerido por Firestore
    public Usuario() {}

    public Usuario(String uid, String nombre, String correo, String telefono, String rol) {
        this.uid = uid;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.rol = rol;
    }

    // Getters y Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
