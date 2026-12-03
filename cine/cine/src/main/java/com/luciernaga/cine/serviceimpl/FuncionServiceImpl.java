/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.domain.Pelicula;
import com.luciernaga.cine.repository.FuncionRepository;
import com.luciernaga.cine.repository.PeliculaRepository;
import com.luciernaga.cine.repository.ReservaRepository;
import com.luciernaga.cine.service.FuncionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FuncionServiceImpl implements FuncionService {

    private final FuncionRepository funcionRepository;
    private final PeliculaRepository peliculaRepository;
    private final ReservaRepository reservaRepository;

    public FuncionServiceImpl(FuncionRepository funcionRepository,
                              PeliculaRepository peliculaRepository,
                              ReservaRepository reservaRepository) {
        this.funcionRepository = funcionRepository;
        this.peliculaRepository = peliculaRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> listarTodas() {
        return funcionRepository.findAllByOrderByFechaHoraDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion obtener(Long id) {
        return funcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La función no existe"));
    }

    @Override
    @Transactional
    public Funcion guardar(Funcion datos) {
        if (datos.getPelicula() == null || datos.getPelicula().getId() == null) {
            throw new IllegalArgumentException("Seleccione una película");
        }
        Pelicula pelicula = peliculaRepository.findById(datos.getPelicula().getId())
                .orElseThrow(() -> new IllegalArgumentException("La película no existe"));

        String sala = datos.getSala().trim();
        Optional<Funcion> repetida = funcionRepository.findBySalaAndFechaHora(sala, datos.getFechaHora());
        if (repetida.isPresent() && !repetida.get().getId().equals(datos.getId())) {
            throw new IllegalArgumentException("Ya existe una función en esa sala a esa fecha y hora");
        }

        Funcion funcion;
        if (datos.getId() == null) {
            if (!datos.getFechaHora().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("La nueva función debe ser en una fecha futura");
            }
            if (!pelicula.isActiva()) {
                throw new IllegalArgumentException("No se pueden crear funciones de una película inactiva");
            }
            funcion = new Funcion();
        } else {
            funcion = funcionRepository.bloquearPorId(datos.getId())
                    .orElseThrow(() -> new IllegalArgumentException("La función no existe"));
            long confirmadas = reservaRepository.sumarConfirmadas(funcion.getId());
            if (datos.getCapacidad() < confirmadas) {
                throw new IllegalArgumentException(
                        "La capacidad no puede ser menor a las entradas ya reservadas (" + confirmadas + ")");
            }
        }

        funcion.setPelicula(pelicula);
        funcion.setSala(sala);
        funcion.setFechaHora(datos.getFechaHora());
        funcion.setPrecio(datos.getPrecio());
        funcion.setCapacidad(datos.getCapacidad());
        funcion.setActiva(datos.isActiva());
        return funcionRepository.save(funcion);
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Funcion funcion = obtener(id);
        funcion.setActiva(false);
        funcionRepository.save(funcion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> buscarCartelera(LocalDate desde, LocalDate hasta, String genero, String titulo) {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicio = (desde != null) ? desde.atStartOfDay() : ahora;
        LocalDateTime fin = (hasta != null) ? hasta.atTime(23, 59, 59) : ahora.plusYears(50);

        List<Funcion> resultado = funcionRepository.buscarPorRangoFechas(ahora, inicio, fin);

        if (genero != null && !genero.isBlank()) {
            Set<Long> ids = identificadores(funcionRepository.buscarPorGenero(ahora, genero.trim()));
            resultado = resultado.stream().filter(f -> ids.contains(f.getId())).toList();
        }
        if (titulo != null && !titulo.isBlank()) {
            Set<Long> ids = identificadores(funcionRepository.buscarPorTitulo(ahora, titulo.trim()));
            resultado = resultado.stream().filter(f -> ids.contains(f.getId())).toList();
        }
        return resultado;
    }

    private Set<Long> identificadores(List<Funcion> funciones) {
        return funciones.stream().map(Funcion::getId).collect(Collectors.toSet());
    }
}