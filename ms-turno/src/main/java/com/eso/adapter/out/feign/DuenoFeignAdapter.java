package com.eso.adapter.out.feign;

import com.eso.domain.port.out.DuenoServicePort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DuenoFeignAdapter implements DuenoServicePort {

    private static final String NO_DISPONIBLE = "No disponible";

    private final DuenoFeignClient duenoFeignClient;

    @CircuitBreaker(name = "ms-duenio", fallbackMethod = "fallbackObtenerDueno")
    @Override
    public String obtenerNombreCompletoPorId(Long duenoId) {
        if (duenoId == null) {
            return NO_DISPONIBLE;
        }
        DuenoResponse dueno = duenoFeignClient.obtenerDueno(duenoId);
        if (dueno == null || dueno.getNombre() == null) {
            return NO_DISPONIBLE;
        }
        String apellido = dueno.getApellido() != null ? " " + dueno.getApellido() : "";
        return (dueno.getNombre() + apellido).trim();
    }

    private String fallbackObtenerDueno(Long duenoId, Throwable ex) {
        ex.printStackTrace();
        return NO_DISPONIBLE;
    }
}