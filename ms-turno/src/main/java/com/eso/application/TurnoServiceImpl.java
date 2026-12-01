package com.eso.application;

import com.eso.adapter.in.web.dto.TurnoMapper;
import com.eso.adapter.in.web.dto.TurnoResponse;
import com.eso.domain.exception.*;
import com.eso.domain.model.EstadoTurno;
import com.eso.domain.model.Turno;
import com.eso.domain.port.in.TurnoService;
import com.eso.domain.port.out.DuenoServicePort;
import com.eso.domain.port.out.MascotaServicePort;
import com.eso.domain.port.out.TurnoRepositoryPort;
import com.eso.domain.port.out.VeterinarioServicePort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TurnoServiceImpl implements TurnoService {

    private static final int MAX_TURNOS_POR_DIA = 8;

    private final TurnoRepositoryPort turnoRepository;
    private final MascotaServicePort mascotaService;
    private final VeterinarioServicePort veterinarioService;
    private final DuenoServicePort duenoService;

    @Override
    public List<Turno> findAll() {
        return turnoRepository.findAll();
    }

    @Override
    public TurnoResponse findById(Long id) {
        Turno turno = obtenerEntidad(id);

        String nombreDueno;
        try {
            Long duenioId = mascotaService.obtenerDuenioIdPorMascotaId(turno.getMascotaId());
            nombreDueno = duenoService.obtenerNombreCompletoPorId(duenioId);
        } catch (Exception e) {
            e.printStackTrace();
            nombreDueno = "No disponible";
        }

        return TurnoMapper.toResponse(turno, nombreDueno);
    }

    @Override
    public List<Turno> findByVeterinarioId(Long veterinarioId) {
        return turnoRepository.findByVeterinarioId(veterinarioId);
    }

    @Override
    public List<Turno> findByMascotaId(Long mascotaId) {
        return turnoRepository.findByMascotaId(mascotaId);
    }

    @Override
    @Transactional
    public Turno save(Turno turno) {
        if (!mascotaService.existsById(turno.getMascotaId())) {
            throw new MascotaNotFoundException(turno.getMascotaId());
        }
        if (!veterinarioService.existsById(turno.getVeterinarioId())) {
            throw new VeterinarioNotFoundException(turno.getVeterinarioId());
        }
        if (turnoRepository.existsByVeterinarioIdAndFechaHora(turno.getVeterinarioId(), turno.getFechaHora())) {
            throw new TurnoSuperpuestoException("El veterinario ya tiene un turno asignado en esa fecha y hora");
        }

        validarLimiteTurnosDiarios(turno.getVeterinarioId(), turno.getFechaHora().toLocalDate());

        turno.setEstado(EstadoTurno.PENDIENTE);
        return turnoRepository.save(turno);
    }

    private void validarLimiteTurnosDiarios(Long veterinarioId, LocalDate fecha) {
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.atTime(LocalTime.MAX);

        int turnosDelDia = turnoRepository.countByVeterinarioIdAndFechaHoraBetween(veterinarioId, inicioDia, finDia);

        if (turnosDelDia >= MAX_TURNOS_POR_DIA) {
            throw new ReglaNegocioException("El veterinario ya tiene el máximo de turnos para ese día (8)");
        }
    }

    @Override
    @Transactional
    public Turno cancel(Long id) {
        Turno turno = obtenerEntidad(id);
        turno.setEstado(EstadoTurno.CANCELADO);
        return turnoRepository.save(turno);
    }

    private Turno obtenerEntidad(Long id) {
        Turno turno = turnoRepository.findById(id);
        if (turno == null) {
            throw new TurnoNotFoundException(id);
        }
        return turno;
    }
}