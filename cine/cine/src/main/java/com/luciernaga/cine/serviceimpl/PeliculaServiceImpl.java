/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Pelicula;
import com.luciernaga.cine.repository.PeliculaRepository;
import com.luciernaga.cine.service.PeliculaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PeliculaServiceImpl implements PeliculaService {

    private final PeliculaRepository peliculaRepository;

    public PeliculaServiceImpl(PeliculaRepository peliculaRepository) {
        this.peliculaRepository = peliculaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> listarTodas() {
        return peliculaRepository.findAllByOrderByTituloAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Pelicula obtener(Long id) {
        return peliculaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La película no existe"));
    }

    @Override
    @Transactional
    public Pelicula guardar(Pelicula pelicula) {
        if (pelicula.getId() != null && !peliculaRepository.existsById(pelicula.getId())) {
            throw new IllegalArgumentException("La película no existe");
        }
        pelicula.setTitulo(pelicula.getTitulo().trim());
        pelicula.setGenero(pelicula.getGenero().trim());
        pelicula.setSinopsis(pelicula.getSinopsis().trim());
        return peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Pelicula pelicula = obtener(id);
        pelicula.setActiva(false);
        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listarGeneros() {
        return peliculaRepository.listarGenerosActivos();
    }
}