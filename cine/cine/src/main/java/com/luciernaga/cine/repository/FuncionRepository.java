/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.luciernaga.cine.repository;

import com.luciernaga.cine.domain.Funcion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    @Query("""
            SELECT f FROM Funcion f
            WHERE f.activa = true AND f.pelicula.activa = true
              AND f.fechaHora > :ahora
              AND f.fechaHora BETWEEN :desde AND :hasta
            ORDER BY f.fechaHora ASC
            """)
    List<Funcion> buscarPorRangoFechas(@Param("ahora") LocalDateTime ahora,
                                       @Param("desde") LocalDateTime desde,
                                       @Param("hasta") LocalDateTime hasta);

    @Query("""
            SELECT f FROM Funcion f
            WHERE f.activa = true AND f.pelicula.activa = true
              AND f.fechaHora > :ahora
              AND LOWER(f.pelicula.genero) = LOWER(:genero)
            ORDER BY f.fechaHora ASC
            """)
    List<Funcion> buscarPorGenero(@Param("ahora") LocalDateTime ahora,
                                  @Param("genero") String genero);

    @Query("""
            SELECT f FROM Funcion f
            WHERE f.activa = true AND f.pelicula.activa = true
              AND f.fechaHora > :ahora
              AND LOWER(f.pelicula.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))
            ORDER BY f.fechaHora ASC
            """)
    List<Funcion> buscarPorTitulo(@Param("ahora") LocalDateTime ahora,
                                  @Param("titulo") String titulo);

    Optional<Funcion> findBySalaAndFechaHora(String sala, LocalDateTime fechaHora);

    List<Funcion> findAllByOrderByFechaHoraDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Funcion f WHERE f.id = :id")
    Optional<Funcion> bloquearPorId(@Param("id") Long id);
}