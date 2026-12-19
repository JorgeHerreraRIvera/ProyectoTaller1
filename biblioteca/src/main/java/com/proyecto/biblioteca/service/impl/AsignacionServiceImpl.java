package com.proyecto.biblioteca.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.*;
import com.proyecto.biblioteca.repository.*;
import com.proyecto.biblioteca.service.IAsignacionService;
import com.proyecto.biblioteca.model.Dto.response.AsignacionItemDTO;

@Service
@Transactional
public class AsignacionServiceImpl
        implements IAsignacionService {

    private final RolRepo rolRepo;
    private final MenuRepo menuRepo;
    private final RolMeRepo rolMeRepo;
    private final RolUsuRepo rolUsuRepo;
    private final UsuarioRepo usuarioRepo;
    private final PersonaRepo personaRepo;

    public AsignacionServiceImpl(
            RolRepo rolRepo,
            MenuRepo menuRepo,
            RolMeRepo rolMeRepo,
            RolUsuRepo rolUsuRepo,
            UsuarioRepo usuarioRepo,
            PersonaRepo personaRepo) {

        this.rolRepo = rolRepo;
        this.menuRepo = menuRepo;
        this.rolMeRepo = rolMeRepo;
        this.rolUsuRepo = rolUsuRepo;
        this.usuarioRepo = usuarioRepo;
        this.personaRepo = personaRepo;
    }

    // ==========================================
    // B-18: LISTAR ROLES ACTIVOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<AsignacionItemDTO> listarRoles() {

        return rolRepo.findByEstado(1)
                .stream()
                .map(rol -> new AsignacionItemDTO(
                        rol.getCodr().toString(),
                        rol.getNombre(),
                        false))
                .sorted(Comparator.comparing(
                        AsignacionItemDTO::getNombre,
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ==========================================
    // B-18: LISTAR MENUS PARA ASIGNACION
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<AsignacionItemDTO> listarMenus(
            Integer codr) {

        buscarRolActivo(codr);

        Set<Integer> asignados =
                rolMeRepo.findByCodr(codr)
                .stream()
                .map(RolMeE::getCodm)
                .collect(Collectors.toSet());

        return menuRepo.findAll()
                .stream()
                .filter(menu ->
                        Objects.equals(menu.getEstado(), 1)
                        || asignados.contains(menu.getCodm()))
                .map(menu -> new AsignacionItemDTO(
                        menu.getCodm().toString(),
                        menu.getNombre(),
                        asignados.contains(menu.getCodm())))
                .sorted(Comparator.comparing(
                        AsignacionItemDTO::getNombre,
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ==========================================
    // B-18: ASIGNAR O QUITAR MENU
    // ==========================================

    @Override
    public void cambiarMenu(
            Integer codr,
            Integer codm,
            boolean asignado) {

        buscarRolActivo(codr);

        MenuE menu = menuRepo.findById(codm)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El menú no existe."));

        RolMeId id = new RolMeId(codr, codm);

        if (asignado) {

            if (!Objects.equals(menu.getEstado(), 1)) {

                throw new IllegalArgumentException(
                        "El menú debe estar activo.");
            }

            if (!rolMeRepo.existsById(id)) {

                rolMeRepo.save(
                        new RolMeE(codr, codm));
            }

        } else {

            if (rolMeRepo.existsById(id)) {

                rolMeRepo.deleteById(id);
            }
        }
    }

    // ==========================================
    // B-19: LISTAR USUARIOS ACTIVOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<AsignacionItemDTO> listarUsuarios() {

        List<AsignacionItemDTO> resultado =
                new ArrayList<>();

        for (UsuarioE usuario : usuarioRepo.findAll()) {

            if (!Objects.equals(usuario.getEstado(), 1)) {
                continue;
            }

            personaRepo.findById(usuario.getCodper())
                    .ifPresent(persona -> {

                        if (!Objects.equals(
                                persona.getEstado(), 1)) {
                            return;
                        }

                        String nombre =
                                nombreCompleto(persona);

                        resultado.add(
                                new AsignacionItemDTO(
                                        usuario.getLogin(),
                                        nombre,
                                        false));
                    });
        }

        resultado.sort(Comparator.comparing(
                AsignacionItemDTO::getNombre,
                String.CASE_INSENSITIVE_ORDER));

        return resultado;
    }

    // ==========================================
    // B-19: LISTAR ROLES DEL USUARIO
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<AsignacionItemDTO> listarRolesUsuario(
            String login) {

        buscarUsuarioActivo(login);

        Set<Integer> asignados =
                rolUsuRepo.findByLogin(login)
                .stream()
                .map(RolUsuE::getCodr)
                .collect(Collectors.toSet());

        return rolRepo.findAll()
                .stream()
                .filter(rol ->
                        Objects.equals(rol.getEstado(), 1)
                        || asignados.contains(rol.getCodr()))
                .map(rol -> new AsignacionItemDTO(
                        rol.getCodr().toString(),
                        rol.getNombre(),
                        asignados.contains(rol.getCodr())))
                .sorted(Comparator.comparing(
                        AsignacionItemDTO::getNombre,
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ==========================================
    // B-19: ASIGNAR O QUITAR ROL
    // ==========================================

    @Override
    public void cambiarRol(
            String login,
            Integer codr,
            boolean asignado,
            String usuarioActual) {

        buscarUsuarioActivo(login);

        RolE rol = rolRepo.findById(codr)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El rol no existe."));

        RolUsuId id = new RolUsuId(codr, login);

        if (asignado) {

            if (!Objects.equals(rol.getEstado(), 1)) {

                throw new IllegalArgumentException(
                        "El rol debe estar activo.");
            }

            if (!rolUsuRepo.existsById(id)) {

                rolUsuRepo.save(
                        new RolUsuE(codr, login));
            }

        } else {

            if (login.equals(usuarioActual)
                    && rolUsuRepo.existsById(id)) {

                throw new IllegalArgumentException(
                        "No puede quitar sus propios roles "
                        + "desde la sesión actual.");
            }

            if (rolUsuRepo.existsById(id)) {

                rolUsuRepo.deleteById(id);
            }
        }
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private RolE buscarRolActivo(Integer codr) {

        RolE rol = rolRepo.findById(codr)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El rol no existe."));

        if (!Objects.equals(rol.getEstado(), 1)) {

            throw new IllegalArgumentException(
                    "El rol debe estar activo.");
        }

        return rol;
    }

    private UsuarioE buscarUsuarioActivo(String login) {

        UsuarioE usuario = usuarioRepo.findById(login)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El usuario no existe."));

        if (!Objects.equals(usuario.getEstado(), 1)) {

            throw new IllegalArgumentException(
                    "El usuario debe estar activo.");
        }

        return usuario;
    }

    private String nombreCompleto(PersonaE persona) {

        return java.util.stream.Stream.of(
                        persona.getNombre(),
                        persona.getAp(),
                        persona.getAm())
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(valor -> !valor.isEmpty())
                .collect(Collectors.joining(" "));
    }
}