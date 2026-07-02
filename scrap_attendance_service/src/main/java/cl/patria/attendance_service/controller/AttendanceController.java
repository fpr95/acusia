package cl.patria.attendance_service.controller;

import cl.patria.attendance_service.service.AttendanceService;
import cl.patria.common.sesion.AsistenciaResponse;
import cl.patria.common.sesion.SesionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/attendance")
@Tag(name = "Asistencias", description = "API para obtener las asistencias desde opendata.camara.cl")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/sync/legislatura/{legislaturaId}")
    @Operation(summary = "Sincronizar las sesiones", description = "Retorna la lista de sesiones para una legislatura")
    public List<EntityModel<SesionResponse>> syncSesiones(@PathVariable int legislaturaId) {
        List<SesionResponse> listaSesiones = attendanceService.syncSesiones(legislaturaId);
        return !listaSesiones.isEmpty()
                ? listaSesiones.stream().map(this::addLinksForSession).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/sync/sesion/{sesionId}")
    @Operation(summary = "Sincronizar las asistencias", description = "Retorna la lista de sesiones para una sesion")
    public List<EntityModel<AsistenciaResponse>> syncAsistencia(@PathVariable int sesionId) {
        List<AsistenciaResponse> listaAsistencias = attendanceService.syncAsistencia(sesionId);
        return !listaAsistencias.isEmpty()
                ? listaAsistencias.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/diputado/{diputadoId}")
    @Operation(summary = "Obtener las asistencias de un diputado", description = "Retorna la lista de asistencias para un ID de diputado o diputada")
    public List<EntityModel<AsistenciaResponse>> getByDiputado(@PathVariable int diputadoId) {
        List<AsistenciaResponse> listaAsistencias = attendanceService.findByDiputado(diputadoId);
        return !listaAsistencias.isEmpty()
                ? listaAsistencias.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/sesion/{sesionId}")
    @Operation(summary = "Obtener las asistencias de una sesión", description = "Retorna la lista de asistencias para un ID de sesión")
    public List<EntityModel<AsistenciaResponse>> getBySesion(@PathVariable int sesionId) {
        List<AsistenciaResponse> listaAsistencias = attendanceService.findBySesion(sesionId);
        return !listaAsistencias.isEmpty()
                ? listaAsistencias.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }


    private EntityModel<AsistenciaResponse> addLinks(AsistenciaResponse asistencia) {
        Link selfLinkDiputado = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(AttendanceController.class)
                .getByDiputado(asistencia.getDiputadoId())).withRel("asistencias_diputado");
        Link selfLinkSesion = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(AttendanceController.class)
                .getBySesion(asistencia.getSesionId())).withRel("asistencias_sesion");
        Link allLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(AttendanceController.class)
                .syncAsistencia(asistencia.getSesionId())).withRel("asistencias");
        return EntityModel.of(asistencia, selfLinkDiputado, selfLinkSesion, allLink);
    }

    private EntityModel<SesionResponse> addLinksForSession(SesionResponse sesion) {
        Link allLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(AttendanceController.class)
                .syncSesiones(sesion.getLegislaturaId())).withRel("sesiones");
        return EntityModel.of(sesion, allLink);
    }
}
