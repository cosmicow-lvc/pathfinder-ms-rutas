package com.example.ms_rutas.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface OutboxRepository extends JpaRepository<Outbox, Integer> {
    @Query("select o from Outbox o where o.publicado = false order by o.createdAt asc")
    List<Outbox> findPending();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Outbox o where o.id = :id")
    Outbox findPendingForUpdate(@Param("id") Integer id);
}
