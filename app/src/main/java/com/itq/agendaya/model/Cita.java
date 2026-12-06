package com.itq.agendaya.model;

public class Cita {
    public static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    public static final String ESTADO_CANCELADA = "CANCELADA";
    public static final String ESTADO_COMPLETADA = "COMPLETADA";

    private String id;
    private String servicioId;
    private String servicioTitulo;
    private String nombreNegocio;
    private String direccion;
    private String clienteId;
    private String clienteNombre;
    private String proveedorId;
    private String fecha; // formato yyyy-MM-dd
    private String hora;  // formato HH:mm
    private int duracionMinutos;
    private double precio;
    private String estado;
    private String slotKey;
    private long creadaEn;

    public Cita() {}

    public Cita(String id, String servicioId, String servicioTitulo, String nombreNegocio, String direccion, String clienteId, String clienteNombre, String proveedorId, String fecha, String hora, int duracionMinutos, double precio, String estado, String slotKey, long creadaEn) {
        this.id = id;
        this.servicioId = servicioId;
        this.servicioTitulo = servicioTitulo;
        this.nombreNegocio = nombreNegocio;
        this.direccion = direccion;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.proveedorId = proveedorId;
        this.fecha = fecha;
        this.hora = hora;
        this.duracionMinutos = duracionMinutos;
        this.precio = precio;
        this.estado = estado;
        this.slotKey = slotKey;
        this.creadaEn = creadaEn;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getServicioId() { return servicioId; }
    public void setServicioId(String servicioId) { this.servicioId = servicioId; }

    public String getServicioTitulo() { return servicioTitulo; }
    public void setServicioTitulo(String servicioTitulo) { this.servicioTitulo = servicioTitulo; }

    public String getNombreNegocio() { return nombreNegocio; }
    public void setNombreNegocio(String nombreNegocio) { this.nombreNegocio = nombreNegocio; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getClienteId() { return clienteId; }
    public void setClienteId(String clienteId) { this.clienteId = clienteId; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getProveedorId() { return proveedorId; }
    public void setProveedorId(String proveedorId) { this.proveedorId = proveedorId; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getSlotKey() { return slotKey; }
    public void setSlotKey(String slotKey) { this.slotKey = slotKey; }

    public long getCreadaEn() { return creadaEn; }
    public void setCreadaEn(long creadaEn) { this.creadaEn = creadaEn; }
}
