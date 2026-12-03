/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Funcion;

import java.time.LocalDate;
import java.util.List;

public interface FuncionService {

    List<Funcion> listarTodas();

    Funcion obtener(Long id);

    Funcion guardar(Funcion funcion);

    void desactivar(Long id);

    List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo);
}