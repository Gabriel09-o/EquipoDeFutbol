package com.equipo.futbol.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.equipo.futbol.entity.TrainingSession;

@Repository
public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {

    /**
     * Busca todas las sesiones de una semana específica.
     */
    List<TrainingSession> findByWeekStartDate(LocalDate weekStartDate);

    /**
     * Busca una sesión por semana y número de sesión.
     */
    Optional<TrainingSession> findByWeekStartDateAndSessionNumber(
            LocalDate weekStartDate, Integer sessionNumber);

    /**
     * Cuenta cuántas sesiones se han registrado para una semana.
     */
    @Query("SELECT COUNT(ts) FROM TrainingSession ts WHERE ts.weekStartDate = :weekStartDate")
    long countByWeekStartDate(@Param("weekStartDate") LocalDate weekStartDate);
}
