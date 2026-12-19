
package com.proyecto.biblioteca.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.MenuE;
import com.proyecto.biblioteca.model.ProcesoE;
import com.proyecto.biblioteca.model.MeProE;
import com.proyecto.biblioteca.model.MeProId;
import com.proyecto.biblioteca.model.RolMeE;

import com.proyecto.biblioteca.model.Dto.request.MenuRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.MenuPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.ProcesoAsignacionDTO;
import com.proyecto.biblioteca.model.Dto.response.ProcesoPaginaDTO;

import com.proyecto.biblioteca.repository.MenuRepo;
import com.proyecto.biblioteca.repository.RolMeRepo;
import com.proyecto.biblioteca.repository.ProcesoRepo;
import com.proyecto.biblioteca.repository.MeProRepo;

import com.proyecto.biblioteca.service.IMenuService;

@Service
@Transactional
public class MenuServiceImpl implements IMenuService {

    private final RolMeRepo rolMeRepo;
    private final MenuRepo menuRepo;
    private final ProcesoRepo procesoRepo;
    private final MeProRepo meProRepo;

    private static final int TAMANIO_PAGINA = 10;

    // Codigo existente del menu Sistema

    private static final int MENU_SISTEMA = 1;

    public MenuServiceImpl(
            RolMeRepo rolMeRepo,
            MenuRepo menuRepo,
            ProcesoRepo procesoRepo,
            MeProRepo meProRepo) {

        this.rolMeRepo = rolMeRepo;
        this.menuRepo = menuRepo;
        this.procesoRepo = procesoRepo;
        this.meProRepo = meProRepo;
    }

    // ==========================================
    // METODO EXISTENTE: MENUS DEL ROL
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<MenuE> obtenerMenusPorRol(
            Integer codr) {

        List<RolMeE> relaciones =
                rolMeRepo.findByCodr(codr);

        List<MenuE> menus = new ArrayList<>();

        for (RolMeE relacion : relaciones) {

            menuRepo.findById(relacion.getCodm())
                    .filter(menu -> Integer.valueOf(1)
                            .equals(menu.getEstado()))
                    .ifPresent(menus::add);
        }

        return menus;
    }

    // ==========================================
    // B-16: LISTAR MENUS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public MenuPaginaDTO listarMenus(
            String filtro,
            Integer estado,
            Integer pagina) {

        validarPagina(pagina);

        if (estado != null &&
                estado != 0 && estado != 1) {

            throw new IllegalArgumentException(
                    "Estado del menú inválido.");
        }

        Page<MenuE> resultado =
                menuRepo.listarMenus(
                        normalizarFiltro(filtro),
                        estado,
                        PageRequest.of(
                                pagina,
                                TAMANIO_PAGINA));

        return new MenuPaginaDTO(
                resultado.getContent(),
                resultado.getNumber(),
                resultado.getTotalPages(),
                resultado.getTotalElements(),
                resultado.getSize());
    }

    // ==========================================
    // B-16.1: ADICIONAR
    // ==========================================

    @Override
    public MenuE adicionarMenu(
            MenuRequestDTO datos) {

        String nombre = validarNombre(datos);

        if (menuRepo.contarNombre(nombre) > 0) {

            throw new IllegalArgumentException(
                    "Ya existe un menú con ese nombre.");
        }

        MenuE menu = new MenuE();

        menu.setNombre(nombre);
        menu.setEstado(1);

        return menuRepo.save(menu);
    }

    // ==========================================
    // B-16.2: MODIFICAR
    // ==========================================

    @Override
    public MenuE modificarMenu(
            Integer codm,
            MenuRequestDTO datos) {

        MenuE menu = buscarMenu(codm);

        validarMenuActivo(menu);

        String nombre = validarNombre(datos);

        if (menuRepo.contarOtroNombre(
                nombre, codm) > 0) {

            throw new IllegalArgumentException(
                    "Ya existe otro menú con ese nombre.");
        }

        menu.setNombre(nombre);

        return menuRepo.save(menu);
    }

    // ==========================================
    // B-16.3: BAJA LOGICA
    // ==========================================

    @Override
    public void eliminarMenu(Integer codm) {

        MenuE menu = buscarMenu(codm);

        validarMenuActivo(menu);

        if (codm == MENU_SISTEMA) {

            throw new IllegalStateException(
                    "No se puede dar de baja el menú principal del sistema.");
        }

        menu.setEstado(0);

        menuRepo.save(menu);
    }

    // ==========================================
    // B-16.4: HABILITAR
    // ==========================================

    @Override
    public void habilitarMenu(Integer codm) {

        MenuE menu = buscarMenu(codm);

        if (!Integer.valueOf(0)
                .equals(menu.getEstado())) {

            throw new IllegalStateException(
                    "El menú ya se encuentra activo. (mensajeDelBACK)");
        }

        menu.setEstado(1);

        menuRepo.save(menu);
    }

    // ==========================================
    // B-17: LISTAR PROCESOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public ProcesoPaginaDTO listarProcesos(
            Integer codm,
            String filtro,
            Integer tipo,
            Integer pagina) {

        validarPagina(pagina);

        if (tipo == null || tipo < 0 || tipo > 2) {

            throw new IllegalArgumentException(
                    "Filtro de asignación inválido.");
        }

        MenuE menu = menuRepo.findById(codm)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                            "El menú no existe."));

        validarMenuActivo(menu);

        Page<ProcesoE> resultado =
                procesoRepo.listarParaAsignacion(
                        codm,
                        normalizarFiltro(filtro),
                        tipo,
                        PageRequest.of(
                                pagina,
                                TAMANIO_PAGINA));

        Set<Integer> asignados =
                meProRepo.findByCodm(codm)
                        .stream()
                        .map(MeProE::getCodp)
                        .collect(Collectors.toSet());

        List<ProcesoAsignacionDTO> contenido =
                resultado.getContent()
                        .stream()
                        .map(proceso ->
                            new ProcesoAsignacionDTO(
                                proceso.getCodp(),
                                proceso.getNombre(),
                                asignados.contains(
                                        proceso.getCodp())))
                        .toList();

        return new ProcesoPaginaDTO(
                contenido,
                resultado.getNumber(),
                resultado.getTotalPages(),
                resultado.getTotalElements(),
                resultado.getSize());
    }

    // ==========================================
    // B-17: ASIGNAR PROCESO
    // ==========================================

    @Override
    public void asignarProceso(
            Integer codm,
            Integer codp) {

        MenuE menu = buscarMenu(codm);

        validarMenuActivo(menu);

        ProcesoE proceso = buscarProceso(codp);

        if (!Integer.valueOf(1)
                .equals(proceso.getEstado())) {

            throw new IllegalStateException(
                    "El proceso se encuentra dado de baja.");
        }

        MeProId id = new MeProId(codm, codp);

        if (!meProRepo.existsById(id)) {

            MeProE relacion =
                    new MeProE(codm, codp);

            meProRepo.save(relacion);
        }
    }

    // ==========================================
    // B-17: QUITAR ASIGNACION
    // ==========================================

    @Override
    public void quitarProceso(
            Integer codm,
            Integer codp) {

        MenuE menu = buscarMenu(codm);

        validarMenuActivo(menu);

        ProcesoE proceso = buscarProceso(codp);

        if (codm == MENU_SISTEMA &&
                (
                    "/menus".equals(proceso.getEnlace())
                    || "/asignacion-procesos"
                            .equals(proceso.getEnlace())
                )) {

            throw new IllegalStateException(
                    "No se puede quitar este proceso del menú Sistema.");
        }

        MeProId id = new MeProId(codm, codp);

        if (meProRepo.existsById(id)) {

            meProRepo.deleteById(id);
        }
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private MenuE buscarMenu(Integer codm) {

        if (codm == null || codm <= 0) {

            throw new IllegalArgumentException(
                    "Código de menú inválido.");
        }

        return menuRepo.buscarParaActualizar(codm)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                            "El menú no existe."));
    }

    private ProcesoE buscarProceso(Integer codp) {

        if (codp == null || codp <= 0) {

            throw new IllegalArgumentException(
                    "Código de proceso inválido.");
        }

        return procesoRepo.findById(codp)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                            "El proceso no existe."));
    }

    private void validarMenuActivo(MenuE menu) {

        if (!Integer.valueOf(1)
                .equals(menu.getEstado())) {

            throw new IllegalStateException(
                    "El menú se encuentra dado de baja.");
        }
    }

    private void validarPagina(Integer pagina) {

        if (pagina == null || pagina < 0) {

            throw new IllegalArgumentException(
                    "Número de página inválido.");
        }
    }

    private String normalizarFiltro(String filtro) {

        return filtro == null
                ? ""
                : filtro.trim();
    }

    private String validarNombre(
            MenuRequestDTO datos) {

        if (datos == null ||
                datos.getNombre() == null ||
                datos.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "Ingrese el nombre del menú.");
        }

        String nombre = datos.getNombre().trim();

        if (nombre.length() > 40) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar los 40 caracteres.");
        }

        return nombre;
    }
}