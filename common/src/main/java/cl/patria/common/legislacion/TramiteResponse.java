package cl.patria.common.legislacion;

import lombok.Data;

@Data
public class TramiteResponse {
    /** 1=Primer Trámite, 2=Segundo Trámite, 3=Tercer Trámite */
    private int id;
    private String nombre;
}
