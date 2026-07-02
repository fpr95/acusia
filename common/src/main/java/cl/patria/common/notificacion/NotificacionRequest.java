package cl.patria.common.notificacion;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificacionRequest {
    /** ASISTENCIA / VOTACION / BOLETIN */
    private String tipo;
    private int diputadoId;
    private String nombreDiputado;
    private String descripcion;
    private LocalDateTime fechaEvento;
    private String urlDetalle;
}
