package com.example.ms_rutas.persistence;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "travels")
@EntityListeners(AuditingEntityListener.class)
public class Travel {

    @Id
    @UuidGenerator
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rute_id", nullable = false)
    private Route route;

    @Column(name = "bus_id", nullable = false, columnDefinition = "uuid")
    private UUID busId;

    @Column(nullable = false)
    private Integer costo;

    @Column(nullable = false)
    private String divisa;

    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    @Column(name = "hora_salida", nullable = false)
    private LocalTime horaSalida;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "dias_operacion", nullable = false, columnDefinition = "integer[]")
    private Integer[] diasOperacion;

    @Column(nullable = false)
    private Boolean activo;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Travel() {
    }

    public Travel(Route route, UUID busId, Integer costo, String divisa,
                  Integer duracionMinutos, LocalTime horaSalida,
                  Integer[] diasOperacion) {
        this.route = route;
        this.busId = busId;
        this.costo = costo;
        this.divisa = divisa;
        this.duracionMinutos = duracionMinutos;
        this.horaSalida = horaSalida;
        this.diasOperacion = diasOperacion;
        this.activo = true;
    }

    public UUID getId() {
        return id;
    }

    public Route getRoute() {
        return route;
    }

    public UUID getBusId() {
        return busId;
    }

    public Integer getCosto() {
        return costo;
    }

    public String getDivisa() {
        return divisa;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public Integer[] getDiasOperacion() {
        return diasOperacion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void update(Integer costo, String divisa, Integer duracionMinutos,
                       LocalTime horaSalida, Integer[] diasOperacion, Boolean activo) {
        if (costo != null) {
            this.costo = costo;
        }
        if (divisa != null) {
            this.divisa = divisa;
        }
        if (duracionMinutos != null) {
            this.duracionMinutos = duracionMinutos;
        }
        if (horaSalida != null) {
            this.horaSalida = horaSalida;
        }
        if (diasOperacion != null) {
            this.diasOperacion = diasOperacion;
        }
        if (activo != null) {
            this.activo = activo;
        }
    }

    public void deactivate() {
        this.activo = false;
    }
}
