/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.service.FuncionService;
import com.luciernaga.cine.service.PeliculaService;
import com.luciernaga.cine.service.ReservaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CarteleraController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;
    private final ReservaService reservaService;

    public CarteleraController(FuncionService funcionService,
                               PeliculaService peliculaService,
                               ReservaService reservaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
        this.reservaService = reservaService;
    }

    @GetMapping("/cartelera")
    public String cartelera(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) String titulo,
            Model model) {

        List<Funcion> funciones = funcionService.buscarCartelera(desde, hasta, genero, titulo);

        Map<Long, Integer> cupos = new HashMap<>();
        for (Funcion funcion : funciones) {
            cupos.put(funcion.getId(), reservaService.cuposDisponibles(funcion.getId()));
        }

        model.addAttribute("funciones", funciones);
        model.addAttribute("cupos", cupos);
        model.addAttribute("generos", peliculaService.listarGeneros());
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("genero", genero);
        model.addAttribute("titulo", titulo);
        return "cartelera";
    }
}