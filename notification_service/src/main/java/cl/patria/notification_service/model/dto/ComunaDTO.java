package cl.patria.notification_service.model.dto;

import lombok.Data;

@Data
public class ComunaDTO {

    private int id;
    private String nombre;
    private DistritoDTO distrito;
}
