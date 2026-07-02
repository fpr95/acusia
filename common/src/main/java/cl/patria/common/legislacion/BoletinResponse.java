package cl.patria.common.legislacion;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BoletinResponse {
    private int id;
    /** e.g. "17353-07" — NumeroBoletin from API */
    private String numeroBoletin;
    private String nombre;
    private LocalDateTime fechaIngreso;
    /** Mensaje / Moción */
    private String tipoIniciativa;
    /** Cámara de Diputados / Senado */
    private String camaraOrigen;
    private boolean admisible;
}
