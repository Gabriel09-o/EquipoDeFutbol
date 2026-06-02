package com.equipo.futbol.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Métricas de un jugador dentro de una sesión de entrenamiento.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerResultDTO {

    @NotBlank(message = "El nombre del jugador es obligatorio")
    private String playerName;

    @NotNull(message = "La potencia de tiro es obligatoria")
    @Positive(message = "La potencia de tiro debe ser mayor a 0")
    private Double shootingPower;

    @NotNull(message = "La velocidad es obligatoria")
    @Positive(message = "La velocidad debe ser mayor a 0")
    private Double speed;

    @NotNull(message = "Los pases efectivos son obligatorios")
    @Min(value = 0, message = "Los pases efectivos no pueden ser negativos")
    private Integer effectivePasses;
}