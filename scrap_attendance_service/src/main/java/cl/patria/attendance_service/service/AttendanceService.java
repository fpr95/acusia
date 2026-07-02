package cl.patria.attendance_service.service;

import cl.patria.common.sesion.AsistenciaResponse;
import cl.patria.common.sesion.SesionResponse;

import java.util.List;

public interface AttendanceService {
    List<SesionResponse> syncSesiones(int legislaturaId);
    List<AsistenciaResponse> syncAsistencia(int sesionId);
    List<AsistenciaResponse> findByDiputado(int diputadoId);
    List<AsistenciaResponse> findBySesion(int sesionId);
}
