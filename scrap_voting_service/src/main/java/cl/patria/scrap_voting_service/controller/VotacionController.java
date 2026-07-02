package cl.patria.scrap_voting_service.controller;

import cl.patria.common.votacion.VotacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;
import cl.patria.scrap_voting_service.service.VotacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/voting")
@Tag(name = "Votos", description = "API para obtener votaciones desde opendata.camara.cl")
public class VotacionController {

    @Autowired
    private VotacionService votacionService;

    @GetMapping("/anno/{anno}")
    @Operation(summary = "Obtener todos los votos dentro de un año", description = "Retorna una lista de todos los votos para un año específico")
    public List<EntityModel<VotacionResponse>> getVotacionesByAnno(@Parameter(description = "Año") @PathVariable int anno) {
        List<VotacionResponse> votaciones = votacionService.getVotacionesByAnno(anno);
        if(!votaciones.isEmpty()) {
            return votaciones.stream().map(this::addLinks).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @GetMapping("/{votacionId}")
    @Operation(summary = "Obtener una votación por su ID", description = "Retorna los detalles de una votación para un ID específico")
    public ResponseEntity<EntityModel<VotacionResponse>> getVotacionById(@Parameter(description = "Id de una votación") @PathVariable int votacionId) {
        return votacionService.getVotacionById(votacionId)
                .map(v -> ResponseEntity.ok(EntityModel.of(v)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{votacionId}/detalle")
    @Operation(summary = "Obtener el detalle de una votación", description = "Retorna el detalle de una votación para un ID específico")
    public List<EntityModel<VotoDiputadoResponse>> getDetalle(@Parameter(description = "Id de una votación") @PathVariable int votacionId) {
        List<VotoDiputadoResponse> votoDiputadoResponses =  votacionService.getVotacionDetalle(votacionId);
        if(!votoDiputadoResponses.isEmpty()) {
            return votoDiputadoResponses.stream().map(this::addLinksVotoDiputadoResponse).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @GetMapping("/sync/votacion/{votacionId}")
    @Operation(summary = "Sincronizar y obtener votos de una votación", description = "Sincroniza desde opendata.camara.cl y retorna los votos para un ID de votación")
    public List<EntityModel<VotoDiputadoResponse>> syncVotacion(@Parameter(description = "Id de una votación") @PathVariable int votacionId) {
        List<VotoDiputadoResponse> votoDiputadoResponses = votacionService.syncVotacion(votacionId);
        if(!votoDiputadoResponses.isEmpty()) {
            return votoDiputadoResponses.stream().map(this::addLinksVotoDiputadoResponse).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private EntityModel<VotacionResponse> addLinks(VotacionResponse votacion) {
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(VotacionController.class)
                .getDetalle(votacion.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(VotacionController.class)
                .getVotacionesByAnno(votacion.getFecha().getYear())).withRel("votaciones");
        return EntityModel.of(votacion, selfLink, allLink);
    }

    private EntityModel<VotoDiputadoResponse> addLinksVotoDiputadoResponse(VotoDiputadoResponse voto) {
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(VotacionController.class)
                .getDetalle(voto.getVotacionId())).withSelfRel();
        return EntityModel.of(voto, selfLink);
    }

}
