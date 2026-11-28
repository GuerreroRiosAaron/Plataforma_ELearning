package com.utp.elearning.model.notificacion;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Notificacion implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String id;
    private final String cursoTitulo;
    private final String mensaje;
    private final String destinatarioId; // null = notificación general para todo el curso
    private final LocalDateTime fechaHora;
    private boolean leida;

    public Notificacion(String cursoTitulo, String mensaje, String destinatarioId) {
        this.id = UUID.randomUUID().toString();
        this.cursoTitulo = cursoTitulo;
        this.mensaje = mensaje;
        this.destinatarioId = destinatarioId;
        this.fechaHora = LocalDateTime.now();
        this.leida = false;
    }

    public boolean esParaEstudiante(String idEstudiante) {
        return destinatarioId == null || destinatarioId.equals(idEstudiante);
    }

    public String getId() {
        return id;
    }

    public String getCursoTitulo() {
        return cursoTitulo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getDestinatarioId() {
        return destinatarioId;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public boolean isLeida() {
        return leida;
    }

    public void marcarComoLeida() {
        this.leida = true;
    }

    @Override
    public String toString() {
        String estado = leida ? "[Leída]" : "[NUEVA]";
        return String.format("%s [%s] %s - %s",
                estado,
                fechaHora.format(FORMATO),
                cursoTitulo,
                mensaje);
    }
}
