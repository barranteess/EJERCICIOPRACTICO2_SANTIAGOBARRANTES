/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity
@Table(name = "pelicula")
public class Pelicula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "El género es obligatorio")
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String genero;

    @NotNull(message = "La duración es obligatoria")
    @Min(value = 1, message = "La duración debe ser mayor a 0")
    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "duracion_min", nullable = false)
    private Integer duracionMin;

    @NotBlank(message = "La sinopsis es obligatoria")
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    private String sinopsis;

    @Column(nullable = false)
    private boolean activa = true;
}