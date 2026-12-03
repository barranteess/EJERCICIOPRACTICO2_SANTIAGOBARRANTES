/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Reserva;

import java.util.List;

public interface ReservaService {

    Reserva reservar(String emailUsuario, Long funcionId, Integer cantidad);

    List<Reserva> misReservas(String emailUsuario);

    Reserva obtenerPropia(String emailUsuario, Long reservaId);

    void cancelar(String emailUsuario, Long reservaId);

    int cuposDisponibles(Long funcionId);
}