package com.itq.agendaya.model;

public class Cita {
    private String id;
    private String usuarioId;
    private String servicioId;
    private long fechaHora; // Timestamp
    private String estado; // ej: "pendiente", "confirmada", "cancelada"

    // Constructor vacío requerido por Firestore
    public Cita() {}

    public Cita(String id, String usuarioId, String servicioId, long fechaHora, String estado) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.servicioId = servicioId;
        this.fechaHora = fechaHora;
        this.estado = estado;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
    public String getServicioId() { return servicioId; }
    public void setServicioId(String servicioId) { this.servicioId = servicioId; }
    public long getFechaHora() { return fechaHora; }
    public void setFechaHora(long fechaHora) { this.fechaHora = fechaHora; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
