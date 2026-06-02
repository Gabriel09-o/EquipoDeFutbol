package com.equipo.futbol.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/**
 * Propiedades configurables de las reglas de negocio.
 * Cargadas desde application.properties bajo el prefijo "training".
 */
@Component
@ConfigurationProperties(prefix = "training")
@Getter
@Setter
public class TrainingProperties {

    /** Número de entrenamientos requeridos por semana para calcular el titular. */
    private int requiredPerWeek = 3;

    /** Número de jugadores titulares por partido. */
    private int startersCount = 5;

    /** Pesos para el cálculo del puntaje. */
    private Weight weight = new Weight();

    @Getter
    @Setter
    public static class Weight {
        private double shootingPower = 0.20;
        private double speed = 0.30;
        private double effectivePasses = 0.50;
    }
}
