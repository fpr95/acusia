package cl.patria.scrap_voting_service.model.votacion;

import lombok.Data;

import java.io.Serializable;

@Data
public class VotoDiputadoId implements Serializable {
    private int diputadoId;
    private int votacionId;
}
