/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.dto.ContactoForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactoController {

    @GetMapping("/contacto")
    public String contacto(Model model) {
        model.addAttribute("contactoForm", new ContactoForm());
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviar(@Valid @ModelAttribute("contactoForm") ContactoForm form,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "contacto";
        }
        redirectAttributes.addFlashAttribute("todoOk",
                "¡Gracias, " + form.getNombre() + "! Recibimos su mensaje y le responderemos a "
                        + form.getCorreo() + ".");
        return "redirect:/contacto";
    }
}