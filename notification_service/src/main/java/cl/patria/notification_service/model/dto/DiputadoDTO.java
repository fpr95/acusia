package cl.patria.notification_service.model.dto;

import lombok.Data;

@Data
public class DiputadoDTO {

    private int diputado_id;
    private String nombreCompleto;
    private String aliasPartido;
    private Integer distritoNum;
}
