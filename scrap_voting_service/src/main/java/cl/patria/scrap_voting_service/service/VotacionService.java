package cl.patria.scrap_voting_service.service;

import cl.patria.common.votacion.VotacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;

import java.util.List;
import java.util.Optional;

public interface VotacionService {
    List<VotacionResponse> getVotacionesByAnno(int anno);
    List<VotoDiputadoResponse> getVotacionDetalle(int votacionId);
    List<VotoDiputadoResponse> syncVotacion(int votacionId);
    Optional<VotacionResponse> getVotacionById(int votacionId);
}
