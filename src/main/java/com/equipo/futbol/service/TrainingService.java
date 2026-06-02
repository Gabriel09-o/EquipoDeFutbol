package com.equipo.futbol.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.equipo.futbol.config.TrainingProperties;
import com.equipo.futbol.dto.PlayerResultDTO;
import com.equipo.futbol.dto.PlayerScoreDTO;
import com.equipo.futbol.dto.StarterPlayerDTO;
import com.equipo.futbol.dto.StarterTeamDTO;
import com.equipo.futbol.dto.TrainingSessionRequestDTO;
import com.equipo.futbol.dto.TrainingSessionResponseDTO;
import com.equipo.futbol.entity.Player;
import com.equipo.futbol.entity.TrainingResult;
import com.equipo.futbol.entity.TrainingSession;
import com.equipo.futbol.exception.DuplicateSessionException;
import com.equipo.futbol.exception.InsufficientTrainingsException;
import com.equipo.futbol.repository.PlayerRepository;
import com.equipo.futbol.repository.TrainingResultRepository;
import com.equipo.futbol.repository.TrainingSessionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio principal con la lógica de negocio para:
 * - Registrar sesiones de entrenamiento
 * - Calcular el puntaje individual de cada jugador
 * - Determinar el equipo titular de la semana
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TrainingService {

    private final TrainingSessionRepository sessionRepository;
    private final TrainingResultRepository resultRepository;
    private final PlayerRepository playerRepository;
    private final TrainingProperties trainingProperties;

    /**
     * Registra una sesión de entrenamiento con los resultados de todos los jugadores.
     *
     * @param request DTO con los datos de la sesión
     * @return DTO de respuesta con puntajes calculados
     * @throws DuplicateSessionException si ya existe la sesión para esa semana
     */
    @Transactional
    public TrainingSessionResponseDTO registerTrainingSession(TrainingSessionRequestDTO request) {
        log.info("Registrando sesión {} de la semana iniciada el {}",
                request.getSessionNumber(), request.getWeekStartDate());

        // Validar que no exista ya esa sesión en esa semana
        validateSessionNotDuplicated(request.getWeekStartDate(), request.getSessionNumber());

        // Crear y guardar la sesión
        TrainingSession session = TrainingSession.builder()
                .weekStartDate(request.getWeekStartDate())
                .sessionNumber(request.getSessionNumber())
                .trainingDate(request.getTrainingDate())
                .build();
        session = sessionRepository.save(session);

        // Procesar resultados de cada jugador
        List<PlayerScoreDTO> playerScores = new ArrayList<>();
        for (PlayerResultDTO playerResult : request.getResults()) {
            PlayerScoreDTO scoreDTO = processPlayerResult(session, playerResult);
            playerScores.add(scoreDTO);
        }

        long totalSessions = sessionRepository.countByWeekStartDate(request.getWeekStartDate());

        String statusMessage = buildSessionStatusMessage(totalSessions);

        log.info("Sesión registrada exitosamente. Total sesiones esta semana: {}", totalSessions);

        return TrainingSessionResponseDTO.builder()
                .sessionId(session.getId())
                .weekStartDate(session.getWeekStartDate())
                .sessionNumber(session.getSessionNumber())
                .trainingDate(session.getTrainingDate())
                .playerScores(playerScores)
                .totalSessionsThisWeek(totalSessions)
                .message(statusMessage)
                .build();
    }

    /**
     * Obtiene el equipo titular de la semana indicada.
     * Solo retorna resultado si se completaron los 3 entrenamientos.
     *
     * @param weekStartDate fecha de inicio de la semana
     * @return DTO con los jugadores titulares ordenados por puntaje promedio
     * @throws InsufficientTrainingsException si la semana no tiene los 3 entrenamientos
     */
    @Transactional(readOnly = true)
    public StarterTeamDTO getStarterTeam(LocalDate weekStartDate) {
        log.info("Obteniendo equipo titular para la semana del {}", weekStartDate);

        long completedSessions = sessionRepository.countByWeekStartDate(weekStartDate);

        if (completedSessions < trainingProperties.getRequiredPerWeek()) {
            String message = String.format(
                    "No hay suficiente información. Se completaron %d de %d entrenamientos " +
                    "requeridos para la semana del %s.",
                    completedSessions, trainingProperties.getRequiredPerWeek(), weekStartDate);
            log.warn(message);
            throw new InsufficientTrainingsException(message);
        }

        // Obtener promedios de puntaje por jugador
        List<Object[]> averages = resultRepository.findPlayerAverageScoresByWeek(weekStartDate);

        List<StarterPlayerDTO> starters = new ArrayList<>();
        int limit = Math.min(trainingProperties.getStartersCount(), averages.size());

        for (int i = 0; i < limit; i++) {
            Object[] row = averages.get(i);
            starters.add(StarterPlayerDTO.builder()
                    .position(i + 1)
                    .playerName((String) row[1])
                    .averageScore(roundToTwoDecimals((Double) row[2]))
                    .build());
        }

        log.info("Equipo titular calculado. {} jugadores titulares para la semana del {}",
                starters.size(), weekStartDate);

        return StarterTeamDTO.builder()
                .weekStartDate(weekStartDate)
                .totalSessionsCompleted((int) completedSessions)
                .startersCount(starters.size())
                .starters(starters)
                .message(String.format("Equipo titular de la semana del %s calculado exitosamente " +
                        "con base en %d entrenamientos.", weekStartDate, completedSessions))
                .build();
    }

    // -------------------------------------------------------------------------
    // Métodos privados de apoyo
    // -------------------------------------------------------------------------

    /**
     * Calcula el puntaje de un jugador y guarda el resultado en la base de datos.
     * Fórmula: (shootingPower * 0.20) + (speed * 0.30) + (effectivePasses * 0.50)
     */
    private PlayerScoreDTO processPlayerResult(TrainingSession session, PlayerResultDTO dto) {
        Player player = findOrCreatePlayer(dto.getPlayerName());

        double score = calculateScore(dto.getShootingPower(), dto.getSpeed(), dto.getEffectivePasses());

        TrainingResult result = TrainingResult.builder()
                .trainingSession(session)
                .player(player)
                .shootingPower(dto.getShootingPower())
                .speed(dto.getSpeed())
                .effectivePasses(dto.getEffectivePasses())
                .score(score)
                .build();
        resultRepository.save(result);

        log.debug("Jugador: {} | Potencia: {} | Velocidad: {} | Pases: {} | Puntaje: {}",
                player.getName(), dto.getShootingPower(), dto.getSpeed(),
                dto.getEffectivePasses(), score);

        return PlayerScoreDTO.builder()
                .playerName(player.getName())
                .shootingPower(dto.getShootingPower())
                .speed(dto.getSpeed())
                .effectivePasses(dto.getEffectivePasses())
                .score(roundToTwoDecimals(score))
                .build();
    }

    /**
     * Busca un jugador por nombre o lo crea si no existe.
     */
    private Player findOrCreatePlayer(String name) {
        return playerRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    log.info("Creando nuevo jugador: {}", name);
                    return playerRepository.save(Player.builder().name(name).build());
                });
    }

    /**
     * Aplica la fórmula de cálculo de puntaje.
     */
    private double calculateScore(double shootingPower, double speed, int effectivePasses) {
        TrainingProperties.Weight w = trainingProperties.getWeight();
        return (shootingPower * w.getShootingPower())
                + (speed * w.getSpeed())
                + (effectivePasses * w.getEffectivePasses());
    }

    /**
     * Valida que no exista ya una sesión con el mismo número para esa semana.
     */
    private void validateSessionNotDuplicated(LocalDate weekStartDate, int sessionNumber) {
        sessionRepository.findByWeekStartDateAndSessionNumber(weekStartDate, sessionNumber)
                .ifPresent(s -> {
                    throw new DuplicateSessionException(
                            String.format("Ya existe el entrenamiento #%d para la semana del %s.",
                                    sessionNumber, weekStartDate));
                });
    }

    /**
     * Construye un mensaje de estado según las sesiones completadas en la semana.
     */
    private String buildSessionStatusMessage(long totalSessions) {
        int required = trainingProperties.getRequiredPerWeek();
        if (totalSessions >= required) {
            return String.format("Semana completa. Se han registrado los %d entrenamientos. " +
                    "Ya puedes consultar el equipo titular.", required);
        }
        return String.format("Entrenamiento registrado. Faltan %d entrenamiento(s) para completar la semana.",
                required - totalSessions);
    }

    /**
     * Redondea un valor a 2 decimales.
     */
    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
