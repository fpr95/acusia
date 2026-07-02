package cl.patria.common.sesion;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SesionResponse {
    private int id;
    private int legislaturaId;
    private int numero;
    private String tipo;
    private String estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaTermino;
}
