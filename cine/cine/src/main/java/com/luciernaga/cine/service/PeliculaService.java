/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Pelicula;

import java.util.List;

public interface PeliculaService {

    List<Pelicula> listarTodas();

    Pelicula obtener(Long id);

    Pelicula guardar(Pelicula pelicula);

    void desactivar(Long id);

    List<String> listarGeneros();
}