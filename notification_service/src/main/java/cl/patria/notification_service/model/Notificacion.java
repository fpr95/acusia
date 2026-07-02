package cl.patria.notification_service.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificacion", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tipo", "diputado_id", "evento_ref_id"})
})
@Data
public class Notificacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20) private String tipo;
    @Column(name = "diputado_id", nullable = false) private int diputadoId;
    @Column(name = "nombre_diputado") private String nombreDiputado;
    @Column(length = 1000) private String descripcion;
    @Column(name = "fecha_evento") private LocalDateTime fechaEvento;
    @Column(name = "fecha_creacion", nullable = false) private LocalDateTime fechaCreacion;
    @Column(name = "url_detalle", length = 500) private String urlDetalle;
    @Column(name = "evento_ref_id", nullable = false) private int eventoRefId;
}
