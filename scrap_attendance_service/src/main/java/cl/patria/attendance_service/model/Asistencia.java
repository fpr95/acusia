package cl.patria.attendance_service.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "asistencia")
@IdClass(AsistenciaId.class)
@Data
public class Asistencia {
    @Id
    @Column(name = "diputado_id") private int diputadoId;
    @Id
    @Column(name = "sesion_id")   private int sesionId;
    @Column(name = "tipo_asistencia") private String tipoAsistencia;
}
