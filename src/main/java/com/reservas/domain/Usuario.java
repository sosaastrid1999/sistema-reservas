package com.reservas.domain;

public class Usuario implements Entidad {
    private Long id;
    private final String nombre;
    private final String correo;
    private Rol rol;
    private boolean activo = true;

    public Usuario(String nombre, String correo, Rol rol) {
        if (nombre == null || nombre.isBlank()) throw new com.reservas.domain.exception.ReglaNegocioException("El nombre es obligatorio");
        if (correo == null || !correo.contains("@")) throw new com.reservas.domain.exception.ReglaNegocioException("El correo no es válido");
        if (rol == null) throw new com.reservas.domain.exception.ReglaNegocioException("El rol es obligatorio");
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }

    @Override public Long getId() { return id; }
    @Override public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override public String toString() { return "Usuario[" + id + ", " + nombre + ", " + rol + "]"; }
}
