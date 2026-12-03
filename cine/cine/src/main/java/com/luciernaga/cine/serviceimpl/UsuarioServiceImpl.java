/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Rol;
import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.dto.UsuarioForm;
import com.luciernaga.cine.repository.RolRepository;
import com.luciernaga.cine.repository.UsuarioRepository;
import com.luciernaga.cine.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final String ROL_USUARIO = "USUARIO";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              RolRepository rolRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional
    public Usuario registrarPublico(String nombre, String email, String password) {
        Rol rol = rolRepository.findByNombre(ROL_USUARIO)
                .orElseThrow(() -> new IllegalStateException("Falta el rol USUARIO en la base de datos"));
        validarPassword(password, true);
        return guardarNuevo(nombre, email, password, rol, true);
    }

    @Override
    @Transactional
    public Usuario crear(UsuarioForm form) {
        validarPassword(form.getPassword(), true);
        Rol rol = rolRepository.findById(form.getRolId())
                .orElseThrow(() -> new IllegalArgumentException("El rol no existe"));
        return guardarNuevo(form.getNombre(), form.getEmail(), form.getPassword(), rol, form.isActivo());
    }

    @Override
    @Transactional
    public Usuario actualizar(UsuarioForm form, String emailActual) {
        Usuario usuario = obtener(form.getId());
        String correo = normalizar(form.getEmail());
        if (usuarioRepository.existsByEmailAndIdNot(correo, usuario.getId())) {
            throw new IllegalArgumentException("Ya existe otra cuenta con ese correo");
        }
        Rol rol = rolRepository.findById(form.getRolId())
                .orElseThrow(() -> new IllegalArgumentException("El rol no existe"));

        boolean esMismaCuenta = usuario.getEmail().equalsIgnoreCase(emailActual);
        if (esMismaCuenta && !form.isActivo()) {
            throw new IllegalArgumentException("No puede desactivar su propia cuenta");
        }
        if (esMismaCuenta && !rol.getId().equals(usuario.getRol().getId())) {
            throw new IllegalArgumentException("No puede cambiar su propio rol");
        }

        usuario.setNombre(form.getNombre().trim());
        usuario.setEmail(correo);
        usuario.setRol(rol);
        usuario.setActivo(form.isActivo());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            validarPassword(form.getPassword(), false);
            usuario.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void desactivar(Long id, String emailActual) {
        Usuario usuario = obtener(id);
        if (usuario.getEmail().equalsIgnoreCase(emailActual)) {
            throw new IllegalArgumentException("No puede desactivar su propia cuenta");
        }
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    private Usuario guardarNuevo(String nombre, String email, String password, Rol rol, boolean activo) {
        String correo = normalizar(email);
        if (usuarioRepository.existsByEmail(correo)) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setEmail(correo);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuario.setActivo(activo);
        return usuarioRepository.save(usuario);
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }

    private void validarPassword(String password, boolean obligatoria) {
        boolean vacia = password == null || password.isBlank();
        if (vacia && obligatoria) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        if (!vacia && password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
    }
}