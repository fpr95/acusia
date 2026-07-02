package cl.patria.notification_service.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class ProfileDTO {

    private Integer id;
    private String nombreCompleto;
    private String partido;
    private int distritoId;
    private String region;
    private List<String> comunas;
}
