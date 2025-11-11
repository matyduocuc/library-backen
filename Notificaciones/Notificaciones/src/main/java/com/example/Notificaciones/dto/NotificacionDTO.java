package com.example.Notificaciones.dto;

import com.example.Notificaciones.model.EstadoNotificacion;
import com.example.Notificaciones.model.TipoNotificacion;
import com.example.Notificaciones.util.UuidConverter;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class NotificacionDTO {
    private String id; // UUID String
    private String usuarioId; // UUID String
    private String titulo;
    private String mensaje;
    private String tipo; // String minúscula (email, in_app, sms)
    @Deprecated
    private TipoNotificacion tipoOld; // Mantener para compatibilidad
    private String estado; // String minúscula (pendiente, enviada, leida, fallida)
    @Deprecated
    private EstadoNotificacion estadoOld; // Mantener para compatibilidad
    private String destinatarioEmail;
    private Integer intentosEnvio;
    private String errorMensaje;
    private String fechaCreacion; // ISO-8601 UTC
    @Deprecated
    private LocalDateTime fechaCreacionOld; // Mantener para compatibilidad
    private String fechaEnvio; // ISO-8601 UTC o null
    @Deprecated
    private LocalDateTime fechaEnvioOld; // Mantener para compatibilidad
    private String fechaLectura; // ISO-8601 UTC o null
    @Deprecated
    private LocalDateTime fechaLecturaOld; // Mantener para compatibilidad

    // Constructores
    public NotificacionDTO() {}

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    // Método helper para establecer ID desde Long
    public void setIdFromLong(Long id) {
        this.id = UuidConverter.longToUuidString(id);
    }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
    
    // Método helper para establecer usuarioId desde Long
    public void setUsuarioIdFromLong(Long usuarioId) {
        this.usuarioId = UuidConverter.longToUuidString(usuarioId);
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    
    @Deprecated
    public TipoNotificacion getTipoOld() { return tipoOld; }
    @Deprecated
    public void setTipoOld(TipoNotificacion tipoOld) { this.tipoOld = tipoOld; }
    
    // Método helper para establecer tipo desde Enum
    public void setTipoFromEnum(TipoNotificacion tipoEnum) {
        if (tipoEnum != null) {
            this.tipo = tipoEnum.name().toLowerCase();
            this.tipoOld = tipoEnum; // Mantener para compatibilidad
        }
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    
    @Deprecated
    public EstadoNotificacion getEstadoOld() { return estadoOld; }
    @Deprecated
    public void setEstadoOld(EstadoNotificacion estadoOld) { this.estadoOld = estadoOld; }
    
    // Método helper para establecer estado desde Enum
    public void setEstadoFromEnum(EstadoNotificacion estadoEnum) {
        if (estadoEnum != null) {
            this.estado = estadoEnum.name().toLowerCase();
            this.estadoOld = estadoEnum; // Mantener para compatibilidad
        }
    }

    public String getDestinatarioEmail() { return destinatarioEmail; }
    public void setDestinatarioEmail(String destinatarioEmail) { this.destinatarioEmail = destinatarioEmail; }

    public Integer getIntentosEnvio() { return intentosEnvio; }
    public void setIntentosEnvio(Integer intentosEnvio) { this.intentosEnvio = intentosEnvio; }

    public String getErrorMensaje() { return errorMensaje; }
    public void setErrorMensaje(String errorMensaje) { this.errorMensaje = errorMensaje; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    @Deprecated
    public LocalDateTime getFechaCreacionOld() { return fechaCreacionOld; }
    @Deprecated
    public void setFechaCreacionOld(LocalDateTime fechaCreacionOld) { this.fechaCreacionOld = fechaCreacionOld; }
    
    // Método helper para establecer fecha desde LocalDateTime
    public void setFechaCreacionFromLocalDateTime(LocalDateTime fecha) {
        if (fecha != null) {
            this.fechaCreacion = fecha.atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ISO_INSTANT);
            this.fechaCreacionOld = fecha; // Mantener para compatibilidad
        }
    }

    public String getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(String fechaEnvio) { this.fechaEnvio = fechaEnvio; }
    
    @Deprecated
    public LocalDateTime getFechaEnvioOld() { return fechaEnvioOld; }
    @Deprecated
    public void setFechaEnvioOld(LocalDateTime fechaEnvioOld) { this.fechaEnvioOld = fechaEnvioOld; }
    
    // Método helper para establecer fecha desde LocalDateTime
    public void setFechaEnvioFromLocalDateTime(LocalDateTime fecha) {
        if (fecha != null) {
            this.fechaEnvio = fecha.atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ISO_INSTANT);
            this.fechaEnvioOld = fecha; // Mantener para compatibilidad
        }
    }

    public String getFechaLectura() { return fechaLectura; }
    public void setFechaLectura(String fechaLectura) { this.fechaLectura = fechaLectura; }
    
    @Deprecated
    public LocalDateTime getFechaLecturaOld() { return fechaLecturaOld; }
    @Deprecated
    public void setFechaLecturaOld(LocalDateTime fechaLecturaOld) { this.fechaLecturaOld = fechaLecturaOld; }
    
    // Método helper para establecer fecha desde LocalDateTime
    public void setFechaLecturaFromLocalDateTime(LocalDateTime fecha) {
        if (fecha != null) {
            this.fechaLectura = fecha.atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ISO_INSTANT);
            this.fechaLecturaOld = fecha; // Mantener para compatibilidad
        }
    }
}