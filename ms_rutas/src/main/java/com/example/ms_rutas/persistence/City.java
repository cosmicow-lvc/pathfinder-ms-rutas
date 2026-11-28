package com.example.ms_rutas.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cities")
public class City {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String pais;

    @Column(nullable = false)
    private String region;

    protected City() {
    }

    public City(String nombre, String pais, String region) {
        this.nombre = nombre;
        this.pais = pais;
        this.region = region;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPais() {
        return pais;
    }

    public String getRegion() {
        return region;
    }

    public void update(String nombre, String pais, String region) {
        this.nombre = nombre;
        this.pais = pais;
        this.region = region;
    }
}
