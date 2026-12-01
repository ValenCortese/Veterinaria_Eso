package com.eso.domain.port.out;

public interface MascotaServicePort {
    boolean existsById(Long id);
    Long obtenerDuenioIdPorMascotaId(Long mascotaId);
}
