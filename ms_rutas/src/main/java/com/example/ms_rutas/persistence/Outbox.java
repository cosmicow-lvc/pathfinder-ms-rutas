package com.example.ms_rutas.persistence;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "outbox")
@EntityListeners(AuditingEntityListener.class)
public class Outbox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String evento;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(nullable = false)
    private Boolean publicado;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Outbox() {
    }

    public Outbox(String evento, String payload) {
        this.evento = evento;
        this.payload = payload;
        this.publicado = false;
    }

    public Integer getId() {
        return id;
    }

    public String getEvento() {
        return evento;
    }

    public String getPayload() {
        return payload;
    }

    public Boolean getPublicado() {
        return publicado;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void markPublished() {
        this.publicado = true;
    }
}
