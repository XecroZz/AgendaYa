package com.itq.agendaya.model;

import java.util.List;

public class Servicio {
    private String id;
    private String proveedorId;
    private String nombreNegocio;
    private String titulo;
    private String categoria;
    private String descripcion;
    private double precio;
    private int duracionMinutos;
    private String direccion;
    private List<String> horariosDisponibles;

    public Servicio() {}

    public Servicio(String id, String proveedorId, String nombreNegocio, String titulo, String categoria, String descripcion, double precio, int duracionMinutos, String direccion, List<String> horariosDisponibles) {
        this.id = id;
        this.proveedorId = proveedorId;
        this.nombreNegocio = nombreNegocio;
        this.titulo = titulo;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.precio = precio;
        this.duracionMinutos = duracionMinutos;
        this.direccion = direccion;
        this.horariosDisponibles = horariosDisponibles;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProveedorId() { return proveedorId; }
    public void setProveedorId(String proveedorId) { this.proveedorId = proveedorId; }

    public String getNombreNegocio() { return nombreNegocio; }
    public void setNombreNegocio(String nombreNegocio) { this.nombreNegocio = nombreNegocio; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public List<String> getHorariosDisponibles() { return horariosDisponibles; }
    public void setHorariosDisponibles(List<String> horariosDisponibles) { this.horariosDisponibles = horariosDisponibles; }
}
