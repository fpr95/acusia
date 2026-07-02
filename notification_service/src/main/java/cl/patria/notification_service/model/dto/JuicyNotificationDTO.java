package cl.patria.notification_service.model.dto;

import lombok.Data;

@Data
public class JuicyNotificationDTO {

    private int id;
    private String currentSessionSituation;
    private String futureSessionsSituation;
}
