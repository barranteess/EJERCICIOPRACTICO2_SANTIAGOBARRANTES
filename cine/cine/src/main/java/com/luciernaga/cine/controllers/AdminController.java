/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.service.FuncionService;
import com.luciernaga.cine.service.PeliculaService;
import com.luciernaga.cine.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final PeliculaService peliculaService;
    private final FuncionService funcionService;
    private final UsuarioService usuarioService;

    public AdminController(PeliculaService peliculaService,
                           FuncionService funcionService,
                           UsuarioService usuarioService) {
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/admin")
    public String panel(Model model) {
        model.addAttribute("totalPeliculas", peliculaService.listarTodas().size());
        model.addAttribute("totalFunciones", funcionService.listarTodas().size());
        model.addAttribute("totalUsuarios", usuarioService.listar().size());
        return "admin/panel";
    }
}