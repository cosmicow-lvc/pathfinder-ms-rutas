package com.example.ms_rutas.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRepository extends JpaRepository<Outbox, Integer> {
}
