package com.eso.adapter.out.feign;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DuenoResponse {
    private Long id;
    private String nombre;
    private String apellido;
}