package com.equipo.futbol.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.equipo.futbol.entity.Player;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
