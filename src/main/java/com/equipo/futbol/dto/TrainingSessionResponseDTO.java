package com.equipo.futbol.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Respuesta devuelta al registrar exitosamente una sesión de entrenamiento.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingSessionResponseDTO {

    private Long sessionId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate weekStartDate;

    private Integer sessionNumber;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate trainingDate;

    private List<PlayerScoreDTO> playerScores;

    private long totalSessionsThisWeek;

    private String message;
}