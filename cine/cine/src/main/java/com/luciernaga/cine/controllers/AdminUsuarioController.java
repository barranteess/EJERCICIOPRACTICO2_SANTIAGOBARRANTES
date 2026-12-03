/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.dto.UsuarioForm;
import com.luciernaga.cine.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    public AdminUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "admin/usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return formulario(model, new UsuarioForm());
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("usuario", usuarioService.obtener(id));
            return "admin/usuarios/detalle";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/usuarios";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.obtener(id);
            UsuarioForm form = new UsuarioForm();
            form.setId(usuario.getId());
            form.setNombre(usuario.getNombre());
            form.setEmail(usuario.getEmail());
            form.setRolId(usuario.getRol().getId());
            form.setActivo(usuario.isActivo());
            return formulario(model, form);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/usuarios";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                          BindingResult result, Model model,
                          Principal principal, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return formulario(model, form);
        }
        try {
            if (form.getId() == null) {
                usuarioService.crear(form);
            } else {
                usuarioService.actualizar(form, principal.getName());
            }
            redirectAttributes.addFlashAttribute("todoOk", "Usuario guardado correctamente");
            return "redirect:/admin/usuarios";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form);
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, Principal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            usuarioService.desactivar(id, principal.getName());
            redirectAttributes.addFlashAttribute("todoOk", "Usuario desactivado");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    private String formulario(Model model, UsuarioForm form) {
        model.addAttribute("usuarioForm", form);
        model.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/form";
    }
}