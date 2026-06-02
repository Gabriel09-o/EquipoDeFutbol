package com.equipo.futbol.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa el puntaje obtenido por un jugador en una sesión o como promedio semanal.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlayerScoreDTO {

    private String playerName;
    private Double shootingPower;
    private Double speed;
    private Integer effectivePasses;
    private Double score;
}