/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.dto.RegistroForm;
import com.luciernaga.cine.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("registroForm", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroForm form,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        if (!Objects.equals(form.getPassword(), form.getConfirmar())) {
            result.rejectValue("confirmar", "confirmar.noCoincide", "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            return "registro";
        }
        try {
            usuarioService.registrarPublico(form.getNombre(), form.getEmail(), form.getPassword());
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "email.repetido", e.getMessage());
            return "registro";
        }
        redirectAttributes.addFlashAttribute("todoOk", "Cuenta creada. Ya puede iniciar sesión.");
        return "redirect:/login";
    }
}