package cl.patria.common.votacion;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VotacionResponse {
    private int id;
    /** e.g. "Boletín N° 17581-14" — raw text from API Descripcion element */
    private String descripcion;
    private LocalDateTime fecha;
    private int totalSi;
    private int totalNo;
    private int totalAbstencion;
    private int totalDispensado;
    private String quorum;
    /** Aprobado / Rechazado / Empate */
    private String resultado;
    /** Proyecto de Ley / Reglamentaria / etc. */
    private String tipo;
}
