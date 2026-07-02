package cl.patria.scrap_voting_service.repository;

import cl.patria.scrap_voting_service.model.votacion.VotoDiputado;
import cl.patria.scrap_voting_service.model.votacion.VotoDiputadoId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VotoDiputadoRepository extends JpaRepository<VotoDiputado, VotoDiputadoId> {
}
