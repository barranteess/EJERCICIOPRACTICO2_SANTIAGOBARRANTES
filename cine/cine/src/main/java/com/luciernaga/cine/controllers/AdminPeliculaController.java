/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Pelicula;
import com.luciernaga.cine.service.PeliculaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/peliculas")
public class AdminPeliculaController {

    private final PeliculaService peliculaService;

    public AdminPeliculaController(PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("peliculas", peliculaService.listarTodas());
        return "admin/peliculas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("pelicula", new Pelicula());
        return "admin/peliculas/form";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("pelicula", peliculaService.obtener(id));
            return "admin/peliculas/detalle";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/peliculas";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("pelicula", peliculaService.obtener(id));
            return "admin/peliculas/form";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/peliculas";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("pelicula") Pelicula pelicula,
                          BindingResult result, Model model,
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/peliculas/form";
        }
        try {
            peliculaService.guardar(pelicula);
            redirectAttributes.addFlashAttribute("todoOk", "Película guardada correctamente");
            return "redirect:/admin/peliculas";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "admin/peliculas/form";
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            peliculaService.desactivar(id);
            redirectAttributes.addFlashAttribute("todoOk", "Película desactivada");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/peliculas";
    }
}