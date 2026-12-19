
package com.proyecto.biblioteca.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.RolE;
import com.proyecto.biblioteca.model.RolUsuE;
import com.proyecto.biblioteca.model.Dto.request.RolRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.RolPaginaDTO;
import com.proyecto.biblioteca.repository.RolRepo;
import com.proyecto.biblioteca.repository.RolUsuRepo;
import com.proyecto.biblioteca.service.IRolService;

@Service
@Transactional
public class RolServiceImpl implements IRolService {

    private final RolUsuRepo rolUsuRepo;
    private final RolRepo rolRepo;

    private static final int TAMANIO_PAGINA = 15;

    public RolServiceImpl(
            RolUsuRepo rolUsuRepo,
            RolRepo rolRepo) {

        this.rolUsuRepo = rolUsuRepo;
        this.rolRepo = rolRepo;
    }

    // ==========================================
    // CONSULTAR ROLES DEL USUARIO
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<RolE> obtenerRolesPorLogin(
            String login) {

        List<RolUsuE> relaciones =
                rolUsuRepo.findByLogin(login);

        List<RolE> roles = new ArrayList<>();

        for (RolUsuE relacion : relaciones) {

            rolRepo.findById(relacion.getCodr())
                    .filter(rol -> Integer.valueOf(1)
                            .equals(rol.getEstado()))
                    .ifPresent(roles::add);
        }

        return roles;
    }

    // ==========================================
    // B-15: LISTAR ROLES
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public RolPaginaDTO listarRoles(
            String filtro,
            Integer estado,
            Integer pagina) {

        if (pagina == null || pagina < 0) {

            throw new IllegalArgumentException(
                    "Número de página inválido.");
        }

        if (estado != null &&
                estado != 0 && estado != 1) {

            throw new IllegalArgumentException(
                    "Estado del rol inválido.");
        }

        String nombre = filtro == null
                ? ""
                : filtro.trim();

        Page<RolE> resultado =
                rolRepo.listarRoles(
                        nombre,
                        estado,
                        PageRequest.of(
                                pagina,
                                TAMANIO_PAGINA));

        return new RolPaginaDTO(
                resultado.getContent(),
                resultado.getNumber(),
                resultado.getTotalPages(),
                resultado.getTotalElements(),
                resultado.getSize());
    }

    // ==========================================
    // B-15.1: ADICIONAR NUEVO ROL
    // ==========================================

    @Override
    public RolE adicionarRol(
            RolRequestDTO datos) {

        String nombre = validarNombre(datos);

        if (rolRepo.contarNombre(nombre) > 0) {

            throw new IllegalArgumentException(
                    "Ya existe un rol con ese nombre. (mensajeDelBACK)");
        }

        RolE rol = new RolE();

        rol.setNombre(nombre);
        rol.setEstado(1);

        return rolRepo.save(rol);
    }

    // ==========================================
    // B-15.2: MODIFICAR ROL
    // ==========================================

    @Override
    public RolE modificarRol(
            Integer codr,
            RolRequestDTO datos) {

        RolE rol = buscarRol(codr);

        if (!Integer.valueOf(1)
                .equals(rol.getEstado())) {

            throw new IllegalStateException(
                    "No se puede modificar un rol dado de baja.");
        }

        String nombre = validarNombre(datos);

        if (rolRepo.contarOtroNombre(
                nombre, codr) > 0) {

            throw new IllegalArgumentException(
                    "Ya existe otro rol con ese nombre.");
        }

        rol.setNombre(nombre);

        return rolRepo.save(rol);
    }

    // ==========================================
    // B-15.3: ELIMINAR LOGICAMENTE
    // ==========================================

    @Override
    public void eliminarRol(Integer codr) {

        RolE rol = buscarRol(codr);

        if (!Integer.valueOf(1)
                .equals(rol.getEstado())) {

            throw new IllegalStateException(
                    "El rol ya se encuentra dado de baja.");
        }

        // Proteger el rol principal del sistema

        if ("Administrador".equalsIgnoreCase(
                rol.getNombre().trim())) {

            throw new IllegalStateException(
                    "No se puede dar de baja el rol Administrador.");
        }

        rol.setEstado(0);

        rolRepo.save(rol);
    }

    // ==========================================
    // B-15.4: HABILITAR ROL
    // ==========================================

    @Override
    public void habilitarRol(Integer codr) {

        RolE rol = buscarRol(codr);

        if (!Integer.valueOf(0)
                .equals(rol.getEstado())) {

            throw new IllegalStateException(
                    "El rol ya se encuentra activo.");
        }

        rol.setEstado(1);

        rolRepo.save(rol);
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private RolE buscarRol(Integer codr) {

        if (codr == null || codr <= 0) {

            throw new IllegalArgumentException(
                    "Código de rol inválido.");
        }

        return rolRepo.findById(codr)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                            "El rol no existe."));
    }

    private String validarNombre(
            RolRequestDTO datos) {

        if (datos == null ||
                datos.getNombre() == null ||
                datos.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el nombre del rol.");
        }

        String nombre =
                datos.getNombre().trim();

        if (nombre.length() > 40) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar los 40 caracteres.");
        }

        return nombre;
    }
}
