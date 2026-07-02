package cl.patria.common.diputado;

import lombok.Data;

@Data
public class DiputadoResponse {
    private int diputadoId;
    private String nombreCompleto;
    private String aliasPartido;
    private Integer distritoNum;
}
