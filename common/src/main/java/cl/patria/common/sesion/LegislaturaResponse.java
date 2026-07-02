package cl.patria.common.sesion;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LegislaturaResponse {
    private int id;
    private int numero;
    private String tipo;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaTermino;
}
