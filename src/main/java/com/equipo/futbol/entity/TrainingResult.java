package com.equipo.futbol.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Resultado individual de un jugador en una sesión de entrenamiento.
 * Contiene las métricas medidas y el puntaje calculado.
 */
@Entity
@Table(
    name = "training_results",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_session_player",
        columnNames = {"training_session_id", "player_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "training_session_id", nullable = false)
    private TrainingSession trainingSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    /**
     * Potencia de tiro en Km/h. Peso: 20%.
     */
    @Column(name = "shooting_power", nullable = false)
    private Double shootingPower;

    /**
     * Velocidad del jugador en Km/h. Peso: 30%.
     */
    @Column(name = "speed", nullable = false)
    private Double speed;

    /**
     * Número de pases efectivos. Peso: 50%.
     */
    @Column(name = "effective_passes", nullable = false)
    private Integer effectivePasses;

    /**
     * Puntaje calculado: (shootingPower * 0.20) + (speed * 0.30) + (effectivePasses * 0.50).
     */
    @Column(name = "score", nullable = false)
    private Double score;
}