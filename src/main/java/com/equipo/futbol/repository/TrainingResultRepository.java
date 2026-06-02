package com.equipo.futbol.repository;

import com.equipo.futbol.entity.TrainingResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TrainingResultRepository extends JpaRepository<TrainingResult, Long> {

    /**
     * Obtiene todos los resultados de un jugador en una semana específica.
     */
    @Query("""
        SELECT tr FROM TrainingResult tr
        JOIN FETCH tr.player p
        JOIN FETCH tr.trainingSession ts
        WHERE ts.weekStartDate = :weekStartDate
        AND p.id = :playerId
    """)
    List<TrainingResult> findByWeekAndPlayer(
            @Param("weekStartDate") LocalDate weekStartDate,
            @Param("playerId") Long playerId);

    /**
     * Obtiene el promedio de puntaje por jugador para una semana,
     * ordenado de mayor a menor. Usado para calcular el equipo titular.
     */
    @Query("""
        SELECT p.id, p.name, AVG(tr.score) as avgScore
        FROM TrainingResult tr
        JOIN tr.player p
        JOIN tr.trainingSession ts
        WHERE ts.weekStartDate = :weekStartDate
        GROUP BY p.id, p.name
        ORDER BY avgScore DESC
    """)
    List<Object[]> findPlayerAverageScoresByWeek(@Param("weekStartDate") LocalDate weekStartDate);

    /**
     * Verifica si ya existe un resultado para un jugador en una sesión.
     */
    boolean existsByTrainingSessionIdAndPlayerId(Long trainingSessionId, Long playerId);
}