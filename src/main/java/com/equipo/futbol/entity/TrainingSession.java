package com.equipo.futbol.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Entidad que representa una sesión de entrenamiento semanal.
 * Cada semana puede tener máximo 3 sesiones de entrenamiento.
 */
@Entity
@Table(
    name = "training_sessions",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_week_session_number",
        columnNames = {"week_start_date", "session_number"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Fecha de inicio de la semana (lunes) — identifica la semana.
     */
    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    /**
     * Número de sesión dentro de la semana (1, 2 o 3).
     */
    @Column(name = "session_number", nullable = false)
    private Integer sessionNumber;

    @Column(name = "training_date", nullable = false)
    private LocalDate trainingDate;

    @OneToMany(mappedBy = "trainingSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TrainingResult> results;
}