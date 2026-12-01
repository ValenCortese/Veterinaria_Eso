package com.eso.adapter.out.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-duenio")
public interface DuenoFeignClient {

    @GetMapping("/api/duenios/{id}")
    DuenoResponse obtenerDueno(@PathVariable("id") Long id);
}