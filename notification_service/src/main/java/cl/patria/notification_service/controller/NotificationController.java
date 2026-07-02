package cl.patria.notification_service.controller;

import cl.patria.common.diputado.DiputadoResponse;
import cl.patria.common.notificacion.NotificacionResponse;
import cl.patria.common.sesion.LegislaturaResponse;
import cl.patria.notification_service.model.dto.DiputadoDTO;
import cl.patria.notification_service.model.dto.JuicyNotificationDTO;
import cl.patria.notification_service.service.NotificationService;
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
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notificaciones", description = "API para obtener las notificaciones del sistema")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // Diputados (proxied from profile_service) -------------------------------------------------------------------

    @GetMapping("/diputados/sync")
    @Operation(summary = "Sincroniza y obtiene todos los diputados y diputadas", description = "Retorna una lista de todas los diputados y diputadas")
    public List<EntityModel<DiputadoResponse>> syncDiputados() {
        List<DiputadoResponse> listaDiputados = notificationService.syncDiputados();
        return (!listaDiputados.isEmpty())
                ? listaDiputados.stream().map(this::addLinksDeputies).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/diputados")
    @Operation(summary = "Obtener todos los diputados y diputadas", description = "Retorna una lista de todas los diputados y diputadas")
    public List<EntityModel<DiputadoResponse>> getDiputados() {
        List<DiputadoResponse> listaDiputados = notificationService.getDiputados();
        return (!listaDiputados.isEmpty())
                ? listaDiputados.stream().map(this::addLinksDeputies).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/diputados/{id}")
    @Operation(summary = "Obtener diputado con su Id", description = "Retorna un diputado o diputada con su Id")
    public EntityModel<DiputadoResponse> getDiputadoById(@PathVariable int id) {
        DiputadoResponse diputado = notificationService.getDiputadoById(id);
        return (diputado != null)
                ? addLinksDeputies(diputado)
                : null;
    }

    @GetMapping("/diputados/distrito/{distritoNum}")
    @Operation(summary = "Obtener diputados de un distrito", description = "Retorna una lista de todos los diputados y diputadas de un distrito específico")
    public List<EntityModel<DiputadoResponse>> getByDistrito(@PathVariable int distritoNum) {
        List<DiputadoResponse> listaDiputados = notificationService.getDiputadosByDistrito(distritoNum);
        return (!listaDiputados.isEmpty())
                ? listaDiputados.stream().map(this::addLinksDeputies).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/diputados/partido/{aliasPartido}")
    @Operation(summary = "Obtener diputados de un partido", description = "Retorna una lista de todos los diputados y diputadas de un partido político")
    public List<EntityModel<DiputadoResponse>> getByPartido(@PathVariable String aliasPartido) {
        List<DiputadoResponse> listaDiputados = notificationService.getDiputadosByPartido(aliasPartido);
        return (!listaDiputados.isEmpty())
                ? listaDiputados.stream().map(this::addLinksDeputies).collect(Collectors.toList())
                : Collections.emptyList();
    }



    // Diputados (proxied from Exe's diputado_profile_service) --------------------------------------------------------
    @GetMapping("/diputados/exe")
    @Operation(summary = "Obtener todos los diputados y diputadas", description = "Retorna una lista de todas los diputados y diputadas")
    public List<EntityModel<DiputadoDTO>> getDiputadosFromExeScraper() {
        List<DiputadoDTO> listaDiputados = notificationService.getDiputadosExe();
        return (!listaDiputados.isEmpty())
                ? listaDiputados.stream().map(this::addLinksDeputiesFromExeScraper).collect(Collectors.toList())
                : Collections.emptyList();
    }


    // Notification queries ---------------------------------------------------------------

    @GetMapping
    @Operation(summary = "Obtener todas las notificaciones", description = "Retorna una lista de todas las notificaciones")
    public List<EntityModel<NotificacionResponse>> getAll() {
        List<NotificacionResponse> listaNotificaciones = notificationService.findAll();
        return (!listaNotificaciones.isEmpty())
                ? listaNotificaciones.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/diputado/{diputadoId}")
    @Operation(summary = "Obtener notificaciones para un diputado", description = "Retorna una lista de todas las notificaciones para un dipitado específico")
    public List<EntityModel<NotificacionResponse>> getByDiputado(@PathVariable int diputadoId) {
        List<NotificacionResponse> listaNotificaciones = notificationService.findByDiputado(diputadoId);
        return (!listaNotificaciones.isEmpty())
                ? listaNotificaciones.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @GetMapping("/diputado/{diputadoId}/tipo/{tipo}")
    @Operation(summary = "Obtener notificaciones para un diputado y tipo", description = "Retorna una lista de todas las notificaciones para un dipitado y un tipo específicos")
    public List<EntityModel<NotificacionResponse>> getByDiputadoAndTipo(@PathVariable int diputadoId,
                                                            @PathVariable String tipo) {
        List<NotificacionResponse> listaNotificaciones = notificationService.findByDiputadoAndTipo(diputadoId, tipo);
        return (!listaNotificaciones.isEmpty())
                ? listaNotificaciones.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }

    // Generación (sync + creación de notificaciones) -----------------------------------------

    @PostMapping("/generar/asistencia/{sesionId}")
    @Operation(summary = "Obtener notificaciones de asistencias", description = "Retorna una lista de todas las notificaciones de asistencia a sesiones")
    public List<EntityModel<NotificacionResponse>> generarAsistencia(@PathVariable int sesionId) {
        List<NotificacionResponse> listaNotificaciones = notificationService.generarAsistencia(sesionId);
        return (!listaNotificaciones.isEmpty())
                ? listaNotificaciones.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }

    @PostMapping("/generar/votacion/{votacionId}")
    @Operation(summary = "Obtener notificaciones de votaciones", description = "Retorna una lista de todas las notificaciones de votaciones")
    public List<EntityModel<NotificacionResponse>> generarVotacion(@PathVariable int votacionId) {
        List<NotificacionResponse> listaNotificaciones = notificationService.generarVotacion(votacionId);
        return (!listaNotificaciones.isEmpty())
                ? listaNotificaciones.stream().map(this::addLinks).collect(Collectors.toList())
                : Collections.emptyList();
    }


    // NOMBRE COMUNA -> NUM DISTRITO -> DIPUTADOS Y DIPUTADAS DEL DISTRITO -> VOTACIONES Y ASISTENCIAS -> LLM
    @PostMapping("/generar/notificacion/{comuna}")
    @Operation(summary = "Generar notificaciones principales", description = "Retorna una lista con las notificaciones principales asociadas a una comuna")
    public List<EntityModel<JuicyNotificationDTO>> generateJuicyNotifications(@PathVariable String comuna) {
        List<JuicyNotificationDTO> listaNotificaciones = notificationService.generarNotificacionesPrincipales(comuna);
        return (!listaNotificaciones.isEmpty())
                ? listaNotificaciones.stream().map(this::addLinksNotifications).collect(Collectors.toList())
                : Collections.emptyList();
    }



    private EntityModel<NotificacionResponse> addLinks(NotificacionResponse notificacion) {
        Link allLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(NotificationController.class)
                .getAll()).withRel("asistencias");
        return EntityModel.of(notificacion, allLink);
    }

    private EntityModel<DiputadoResponse> addLinksDeputies(DiputadoResponse diputado) {
        Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(NotificationController.class)
                .getDiputadoById(diputado.getDiputadoId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(NotificationController.class)
                .getDiputados()).withRel("diputados");
        return EntityModel.of(diputado, selfLink, allLink);
    }

    private EntityModel<DiputadoDTO> addLinksDeputiesFromExeScraper(DiputadoDTO diputado) {
        //Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(NotificationController.class)
        //        .getDiputadoById(diputado.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(NotificationController.class)
                .getDiputadosFromExeScraper()).withRel("diputados");
        return EntityModel.of(diputado, allLink);
    }

    private EntityModel<JuicyNotificationDTO> addLinksNotifications(JuicyNotificationDTO notification) {
        //Link selfLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(NotificationController.class)
        //        .getDiputadoById(diputado.getId())).withSelfRel();
        //Link allLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(NotificationController.class)
        //        .generateJuicyNotifications(notification.)).withRel("diputados");
        return EntityModel.of(notification);
    }
}
