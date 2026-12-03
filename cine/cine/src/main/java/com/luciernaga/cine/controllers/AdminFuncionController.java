/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Funcion;
import com.luciernaga.cine.domain.Pelicula;
import com.luciernaga.cine.service.FuncionService;
import com.luciernaga.cine.service.PeliculaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/funciones")
public class AdminFuncionController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;

    public AdminFuncionController(FuncionService funcionService, PeliculaService peliculaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("funciones", funcionService.listarTodas());
        return "admin/funciones/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        Funcion funcion = new Funcion();
        funcion.setPelicula(new Pelicula());
        return formulario(model, funcion);
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("funcion", funcionService.obtener(id));
            return "admin/funciones/detalle";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/funciones";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            return formulario(model, funcionService.obtener(id));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/funciones";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("funcion") Funcion funcion,
                          BindingResult result, Model model,
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return formulario(model, funcion);
        }
        try {
            funcionService.guardar(funcion);
            redirectAttributes.addFlashAttribute("todoOk", "Función guardada correctamente");
            return "redirect:/admin/funciones";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, funcion);
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            funcionService.desactivar(id);
            redirectAttributes.addFlashAttribute("todoOk", "Función desactivada");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/funciones";
    }

    private String formulario(Model model, Funcion funcion) {
        model.addAttribute("funcion", funcion);
        model.addAttribute("peliculas", peliculaService.listarTodas());
        return "admin/funciones/form";
    }
}