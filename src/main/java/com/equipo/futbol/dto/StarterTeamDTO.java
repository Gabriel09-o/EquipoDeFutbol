package com.equipo.futbol.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Respuesta con el equipo titular de la semana.
 * Solo se retorna cuando se completaron los 3 entrenamientos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StarterTeamDTO {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate weekStartDate;

    private int totalSessionsCompleted;

    private int startersCount;

    private List<StarterPlayerDTO> starters;

    private String message;
}
