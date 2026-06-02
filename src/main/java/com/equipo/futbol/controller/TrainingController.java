package com.equipo.futbol.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.equipo.futbol.dto.ApiResponseDTO;
import com.equipo.futbol.dto.StarterTeamDTO;
import com.equipo.futbol.dto.TrainingSessionRequestDTO;
import com.equipo.futbol.dto.TrainingSessionResponseDTO;
import com.equipo.futbol.service.TrainingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controlador REST para la gestión de entrenamientos y equipo titular.
 *
 * Endpoints:
 *  POST /api/v1/trainings         → Registrar resultados de una sesión
 *  GET  /api/v1/trainings/starters → Obtener equipo titular de la semana
 */
@RestController
@RequestMapping("/api/v1/trainings")
@RequiredArgsConstructor
@Slf4j
public class TrainingController {

    private final TrainingService trainingService;

    /**
     * Registra los resultados de una sesión de entrenamiento.
     *
     * @param request JSON con los datos de la sesión y métricas de los jugadores
     * @return 201 Created con los puntajes calculados
     *
     * Ejemplo de body:
     * {
     *   "weekStartDate": "2024-01-08",
     *   "sessionNumber": 1,
     *   "trainingDate": "2024-01-08",
     *   "results": [
     *     { "playerName": "Jugador1", "shootingPower": 10, "speed": 5, "effectivePasses": 25 },
     *     { "playerName": "Jugador2", "shootingPower": 16, "speed": 5, "effectivePasses": 20 }
     *   ]
     * }
     */
    @PostMapping
    public ResponseEntity<ApiResponseDTO<TrainingSessionResponseDTO>> registerTraining(
            @Valid @RequestBody TrainingSessionRequestDTO request) {

        log.info("POST /api/v1/trainings - Semana: {}, Sesión: {}",
                request.getWeekStartDate(), request.getSessionNumber());

        TrainingSessionResponseDTO response = trainingService.registerTrainingSession(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDTO.ok(response, "Entrenamiento registrado exitosamente."));
    }

    /**
     * Obtiene el equipo titular de una semana específica.
     * Solo retorna resultado si se completaron los 3 entrenamientos de la semana.
     *
     * @param weekStartDate Fecha de inicio de la semana (formato: yyyy-MM-dd)
     * @return 200 OK con el listado de 5 jugadores titulares
     *         422 Unprocessable Entity si no hay suficientes entrenamientos
     *
     * Ejemplo: GET /api/v1/trainings/starters?weekStartDate=2024-01-08
     */
    @GetMapping("/starters")
    public ResponseEntity<ApiResponseDTO<StarterTeamDTO>> getStarterTeam(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStartDate) {

        log.info("GET /api/v1/trainings/starters - Semana: {}", weekStartDate);

        StarterTeamDTO response = trainingService.getStarterTeam(weekStartDate);

        return ResponseEntity.ok(
                ApiResponseDTO.ok(response, response.getMessage()));
    }
}
