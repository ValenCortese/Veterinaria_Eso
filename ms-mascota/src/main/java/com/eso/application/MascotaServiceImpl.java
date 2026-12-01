package com.eso.application;

import com.eso.adapter.in.web.dto.MascotaMapper;
import com.eso.adapter.in.web.dto.MascotaRequest;
import com.eso.adapter.in.web.dto.MascotaResponse;
import com.eso.domain.exception.DuplicateResourceException;
import com.eso.domain.exception.MascotaNotFoundException;
import com.eso.domain.exception.ValidacionException;
import com.eso.domain.model.Mascota;
import com.eso.domain.port.in.MascotaService;
import com.eso.domain.port.out.MascotaRepositoryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MascotaServiceImpl implements MascotaService {

    private final MascotaRepositoryPort mascotaRepository;

    @Override
    public List<MascotaResponse> getAllMascotas() {
        return mascotaRepository.findAll().stream()
                .map(MascotaMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public MascotaResponse save(MascotaRequest mascotaRequest) {
        validarEdadMinima(mascotaRequest != null ? mascotaRequest.getFechaNacimiento() : null);
        Mascota mascota = MascotaMapper.toEntity(mascotaRequest);

        if (mascotaRepository.existsByNombreAndDuenioId(mascota.getNombre(), mascota.getDuenioId())) {
            throw new DuplicateResourceException("El dueño ya tiene una mascota registrada con el nombre: " + mascota.getNombre());
        }

        Mascota mascotaGuardada = mascotaRepository.save(mascota);
        return MascotaMapper.toResponse(mascotaGuardada);
    }

    private void validarEdadMinima(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            throw new ValidacionException("La fecha de nacimiento es obligatoria");
        }
        long diasDeVida = ChronoUnit.DAYS.between(fechaNacimiento, LocalDate.now());
        if (diasDeVida < 30) {
            throw new ValidacionException("La mascota debe tener al menos 30 días de vida para ser registrada");
        }
    }

    @Override
    @Transactional
    public MascotaResponse update(Long id, MascotaRequest mascotaRequest) {
        Mascota mascotaExistente = obtenerEntidadMascota(id);

        mascotaExistente.setNombre(mascotaRequest.getNombre());
        mascotaExistente.setEspecie(mascotaRequest.getEspecie());
        mascotaExistente.setRaza(mascotaRequest.getRaza());
        mascotaExistente.setFechaNacimiento(mascotaRequest.getFechaNacimiento());
        mascotaExistente.setDuenioId(mascotaRequest.getDuenioId());

        Mascota mascotaActualizada = mascotaRepository.save(mascotaExistente);
        return MascotaMapper.toResponse(mascotaActualizada);
    }

    @Override
    @Transactional
    public void deleteMascota(Long id) {
        obtenerEntidadMascota(id);
        mascotaRepository.deleteById(id);
    }

    @Override
    public MascotaResponse getMascotaById(Long id) {
        return MascotaMapper.toResponse(obtenerEntidadMascota(id));
    }

    @Override
    public List<MascotaResponse> findByDuenioId(Long duenioId) {
        return mascotaRepository.findByDuenioId(duenioId).stream()
                .map(MascotaMapper::toResponse)
                .toList();
    }

    private Mascota obtenerEntidadMascota(Long id) {
        Mascota mascota = mascotaRepository.findById(id);
        if (mascota == null) {
            throw new MascotaNotFoundException(id);
        }
        return mascota;
    }
}