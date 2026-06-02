package com.equipo.futbol.dto;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO para la solicitud de creación de una sesión de entrenamiento.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingSessionRequestDTO {

    @NotNull(message = "La fecha de inicio de semana es obligatoria (formato: yyyy-MM-dd)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate weekStartDate;

    @NotNull(message = "El número de sesión es obligatorio")
    @Min(value = 1, message = "El número de sesión debe ser entre 1 y 3")
    @Max(value = 3, message = "El número de sesión debe ser entre 1 y 3")
    private Integer sessionNumber;

    @NotNull(message = "La fecha del entrenamiento es obligatoria (formato: yyyy-MM-dd)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate trainingDate;

    @NotEmpty(message = "Debe incluir resultados de al menos un jugador")
    @Valid
    private List<PlayerResultDTO> results;
}
