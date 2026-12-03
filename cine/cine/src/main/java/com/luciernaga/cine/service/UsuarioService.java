/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Rol;
import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.dto.UsuarioForm;

import java.util.List;

public interface UsuarioService {

    List<Usuario> listar();

    Usuario obtener(Long id);

    List<Rol> listarRoles();

    Usuario registrarPublico(String nombre, String email, String password);

    Usuario crear(UsuarioForm form);

    Usuario actualizar(UsuarioForm form, String emailActual);

    void desactivar(Long id, String emailActual);
}