package cl.patria.scrap_voting_service.repository;

import cl.patria.scrap_voting_service.model.votacion.Votacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VotacionRepository extends JpaRepository<Votacion, Integer> {
}
