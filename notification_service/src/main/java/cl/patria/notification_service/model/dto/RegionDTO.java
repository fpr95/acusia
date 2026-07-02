package cl.patria.notification_service.model.dto;

import lombok.Data;

import java.util.Set;

@Data
public class RegionDTO {

    private int id;
    private String nombre;
    private String numRomano;
    Set<DistritoDTO> distritos;
}
