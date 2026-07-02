package cl.patria.notification_service.model.dto;

import lombok.Data;

import java.util.Set;

@Data
public class DistritoDTO {

    private int id;
    Set<ComunaDTO> comunas;
    private RegionDTO region;
}
