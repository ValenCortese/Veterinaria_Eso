package com.eso.adapter.in.web.dto;

import com.eso.domain.model.EstadoTurno;
import com.eso.domain.model.Turno;

public class TurnoMapper {

    public static Turno toEntity(TurnoRequest request) {
        Turno turno = new Turno();
        turno.setFechaHora(request.getFechaHora());
        turno.setMascotaId(request.getMascotaId());
        turno.setVeterinarioId(request.getVeterinarioId());
        turno.setMotivo(request.getMotivo());
        turno.setEstado(EstadoTurno.PENDIENTE);
        return turno;
    }

    public static TurnoResponse toResponse(Turno turno) {
        return toResponse(turno, null);
    }

    public static TurnoResponse toResponse(Turno turno, String nombreDueno) {
        return new TurnoResponse(
                turno.getId(),
                turno.getFechaHora(),
                turno.getMascotaId(),
                turno.getVeterinarioId(),
                nombreDueno,
                turno.getMotivo(),
                turno.getEstado()
        );
    }
}