/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.controllers;

import com.luciernaga.cine.service.ReservaService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public String misReservas(Principal principal, Model model) {
        model.addAttribute("reservas", reservaService.misReservas(principal.getName()));
        model.addAttribute("ahora", LocalDateTime.now());
        return "reservas/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Principal principal,
                          Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("reserva", reservaService.obtenerPropia(principal.getName(), id));
            model.addAttribute("ahora", LocalDateTime.now());
            return "reservas/detalle";
        } catch (AccessDeniedException e) {
            return "redirect:/acceso-denegado";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/reservas";
        }
    }

    @PostMapping("/crear")
    public String crear(@RequestParam Long funcionId,
                        @RequestParam Integer cantidad,
                        Principal principal,
                        RedirectAttributes redirectAttributes) {
        try {
            reservaService.reservar(principal.getName(), funcionId, cantidad);
            redirectAttributes.addFlashAttribute("todoOk", "¡Reserva confirmada!");
            return "redirect:/reservas";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cartelera";
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal,
                           RedirectAttributes redirectAttributes) {
        try {
            reservaService.cancelar(principal.getName(), id);
            redirectAttributes.addFlashAttribute("todoOk", "Reserva cancelada. El cupo fue liberado.");
        } catch (AccessDeniedException e) {
            return "redirect:/acceso-denegado";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas";
    }
}