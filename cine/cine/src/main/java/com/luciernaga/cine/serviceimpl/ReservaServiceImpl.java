/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.domain.Reserva;
import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.repository.FuncionRepository;
import com.luciernaga.cine.repository.ReservaRepository;
import com.luciernaga.cine.repository.UsuarioRepository;
import com.luciernaga.cine.service.ReservaService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final FuncionRepository funcionRepository;
    private final UsuarioRepository usuarioRepository;

    public ReservaServiceImpl(ReservaRepository reservaRepository,
                              FuncionRepository funcionRepository,
                              UsuarioRepository usuarioRepository) {
        this.reservaRepository = reservaRepository;
        this.funcionRepository = funcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva reservar(String emailUsuario, Long funcionId, Integer cantidad) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        if (funcionId == null) {
            throw new IllegalArgumentException("La función no existe");
        }

        Funcion funcion = funcionRepository.bloquearPorId(funcionId)
                .orElseThrow(() -> new IllegalArgumentException("La función no existe"));

        if (!funcion.isActiva() || !funcion.getPelicula().isActiva()
                || !funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La función no está disponible");
        }

        long ocupados = reservaRepository.sumarConfirmadas(funcionId);
        long disponibles = funcion.getCapacidad() - ocupados;
        if (cantidad > disponibles) {
            throw new IllegalArgumentException(disponibles <= 0
                    ? "La función está agotada"
                    : "Solo quedan " + disponibles + " entradas disponibles");
        }

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe"));

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad);
        reserva.setEstado(Reserva.CONFIRMADA);
        return reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> misReservas(String emailUsuario) {
        return reservaRepository.findByUsuarioEmailOrderByFechaCreacionDesc(emailUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva obtenerPropia(String emailUsuario, Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("La reserva no existe"));
        if (!reserva.getUsuario().getEmail().equalsIgnoreCase(emailUsuario)) {
            throw new AccessDeniedException("La reserva no le pertenece");
        }
        return reserva;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelar(String emailUsuario, Long reservaId) {
        Reserva reserva = obtenerPropia(emailUsuario, reservaId);

        if (Reserva.CANCELADA.equals(reserva.getEstado())) {
            throw new IllegalArgumentException("La reserva ya estaba cancelada");
        }
        if (!reserva.getFuncion().getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se puede cancelar: la función ya comenzó");
        }
        reserva.setEstado(Reserva.CANCELADA);
        reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public int cuposDisponibles(Long funcionId) {
        Funcion funcion = funcionRepository.findById(funcionId)
                .orElseThrow(() -> new IllegalArgumentException("La función no existe"));
        return (int) (funcion.getCapacidad() - reservaRepository.sumarConfirmadas(funcionId));
    }
}