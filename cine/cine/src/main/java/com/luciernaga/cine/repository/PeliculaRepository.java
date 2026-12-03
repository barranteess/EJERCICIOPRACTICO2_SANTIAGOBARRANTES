/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.luciernaga.cine.repository;

import com.luciernaga.cine.domain.Pelicula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    List<Pelicula> findAllByOrderByTituloAsc();

    @Query("SELECT DISTINCT p.genero FROM Pelicula p WHERE p.activa = true ORDER BY p.genero")
    List<String> listarGenerosActivos();
}