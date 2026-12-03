/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.luciernaga.cine.repository;

import com.luciernaga.cine.domain.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioEmailOrderByFechaCreacionDesc(String email);

    @Query("""
            SELECT COALESCE(SUM(r.cantidad), 0L) FROM Reserva r
            WHERE r.funcion.id = :funcionId AND r.estado = 'CONFIRMADA'
            """)
    Long sumarConfirmadas(@Param("funcionId") Long funcionId);
}