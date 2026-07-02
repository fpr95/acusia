package cl.patria.notification_service.service;

import cl.patria.common.diputado.DiputadoResponse;
import cl.patria.common.notificacion.NotificacionResponse;
import cl.patria.common.votacion.VotoDiputadoResponse;
import cl.patria.notification_service.model.dto.DiputadoDTO;
import cl.patria.notification_service.model.dto.JuicyNotificationDTO;

import java.util.List;

public interface NotificationService {
    // ── Deputy queries (proxied from profile_service) ─────────────────────────
    List<DiputadoResponse> getDiputados();
    DiputadoResponse getDiputadoById(int id);
    List<DiputadoResponse> getDiputadosByDistrito(int distritoNum);
    List<DiputadoResponse> getDiputadosByPartido(String aliasPartido);
    List<DiputadoResponse> syncDiputados();

    // ── Deputy queries (proxied from Exe's diputado_profile_service) ──────────
    List<DiputadoDTO> getDiputadosExe();
    List<VotoDiputadoResponse> getVotacionesWithDeputyId(int idDiputado);
    List<VotoDiputadoResponse> getAsistenciasWithDeputyId(int idDiputado);

    // ── Notification queries ──────────────────────────────────────────────────
    List<NotificacionResponse> findAll();
    List<NotificacionResponse> findByDiputado(int diputadoId);
    List<NotificacionResponse> findByDiputadoAndTipo(int diputadoId, String tipo);

    // ── Generation (orchestrate sync + create notifications) ──────────────────
    List<NotificacionResponse> generarAsistencia(int sesionId);
    List<NotificacionResponse> generarVotacion(int votacionId);
    List<JuicyNotificationDTO> generarNotificacionesPrincipales(String comuna);
}
