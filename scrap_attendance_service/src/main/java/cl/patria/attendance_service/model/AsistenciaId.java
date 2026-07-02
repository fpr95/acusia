package cl.patria.attendance_service.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class AsistenciaId implements Serializable {
    private int diputadoId;
    private int sesionId;
}
