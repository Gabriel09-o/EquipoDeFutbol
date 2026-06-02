package com.equipo.futbol.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Jugador titular con su posición en el ranking y puntaje promedio semanal.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StarterPlayerDTO {

    private int position;
    private String playerName;
    private Double averageScore;
}