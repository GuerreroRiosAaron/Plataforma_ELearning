package com.utp.elearning.model.usuario;

import java.io.Serializable;
import java.util.Objects;

public abstract class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String nombre;
    private String correo;

    protected Usuario(String id, String nombre, String correo) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID de usuario es obligatorio.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.correo = correo == null ? "" : correo.trim();
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre != null && !nombre.trim().isEmpty()) {
            this.nombre = nombre.trim();
        }
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo == null ? "" : correo.trim();
    }

    public abstract String getRol();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Usuario)) {
            return false;
        }
        Usuario other = (Usuario) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + getRol() + ")";
    }
}
