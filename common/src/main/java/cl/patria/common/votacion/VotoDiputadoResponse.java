package cl.patria.common.votacion;

import lombok.Data;

@Data
public class VotoDiputadoResponse {
    private int diputadoId;
    private int votacionId;
    /** Valor 0=En Contra, 1=Afirmativo, 2=Abstención, 3=null — text from OpcionVoto element */
    private String opcionVoto;
}
