package com.utp.elearning.model.usuario;

public class Docente extends Usuario {

    private static final long serialVersionUID = 1L;

    private String especialidad;

    public Docente(String id, String nombre, String correo, String especialidad) {
        super(id, nombre, correo);
        this.especialidad = especialidad == null ? "General" : especialidad.trim();
    }

    @Override
    public String getRol() {
        return "Docente";
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        if (especialidad != null && !especialidad.trim().isEmpty()) {
            this.especialidad = especialidad.trim();
        }
    }
}
