package com.eso.domain.port.in;

import com.eso.adapter.in.web.dto.TurnoResponse;
import com.eso.domain.model.Turno;

import java.util.List;

public interface TurnoService {
    List<Turno> findAll();
    TurnoResponse findById(Long id);
    List<Turno> findByVeterinarioId(Long veterinarioId);
    List<Turno> findByMascotaId(Long mascotaId);
    Turno save(Turno turno);
    Turno cancel(Long id);
}