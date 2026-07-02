package cl.patria.common.sesion;

import lombok.Data;

@Data
public class AsistenciaResponse {
    private int diputadoId;
    private int sesionId;
    /** Asiste / Ausente / Justificado / Pareado — text value from TipoAsistencia element */
    private String tipoAsistencia;
    private String nombreDiputado;
    private String aPaternoDiputado;
}
