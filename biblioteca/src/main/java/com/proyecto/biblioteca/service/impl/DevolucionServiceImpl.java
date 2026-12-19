
package com.proyecto.biblioteca.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.DatoE;
import com.proyecto.biblioteca.model.PersonaE;
import com.proyecto.biblioteca.model.UsuarioE;
import com.proyecto.biblioteca.model.EjemplarE;
import com.proyecto.biblioteca.model.MPrestamoE;
import com.proyecto.biblioteca.model.DPrestamoE;
import com.proyecto.biblioteca.model.DPrestamoId;
import com.proyecto.biblioteca.model.MDevolE;
import com.proyecto.biblioteca.model.DDevolE;
import com.proyecto.biblioteca.model.DDevolId;

import com.proyecto.biblioteca.model.Dto.request.DevolucionRequestDTO;

import com.proyecto.biblioteca.model.Dto.response.PrestamoResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoDetalleDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoPaginaDTO;

import com.proyecto.biblioteca.model.Dto.response.DevolucionResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.DevolucionDetalleDTO;
import com.proyecto.biblioteca.model.Dto.response.DevolucionPaginaDTO;

import com.proyecto.biblioteca.repository.MPrestamoRepo;
import com.proyecto.biblioteca.repository.DPrestamoRepo;
import com.proyecto.biblioteca.repository.MDevolRepo;
import com.proyecto.biblioteca.repository.DDevolRepo;
import com.proyecto.biblioteca.repository.EjemplarRepo;
import com.proyecto.biblioteca.repository.PersonaRepo;
import com.proyecto.biblioteca.repository.UsuarioRepo;

import com.proyecto.biblioteca.service.IDevolucionService;

@Service
@Transactional
public class DevolucionServiceImpl
        implements IDevolucionService {

    private static final int TAMANIO_PAGINA = 15;

    private final MPrestamoRepo mPrestamoRepo;
    private final DPrestamoRepo dPrestamoRepo;
    private final MDevolRepo mDevolRepo;
    private final DDevolRepo dDevolRepo;
    private final EjemplarRepo ejemplarRepo;
    private final PersonaRepo personaRepo;
    private final UsuarioRepo usuarioRepo;

    public DevolucionServiceImpl(
            MPrestamoRepo mPrestamoRepo,
            DPrestamoRepo dPrestamoRepo,
            MDevolRepo mDevolRepo,
            DDevolRepo dDevolRepo,
            EjemplarRepo ejemplarRepo,
            PersonaRepo personaRepo,
            UsuarioRepo usuarioRepo) {

        this.mPrestamoRepo = mPrestamoRepo;
        this.dPrestamoRepo = dPrestamoRepo;
        this.mDevolRepo = mDevolRepo;
        this.dDevolRepo = dDevolRepo;
        this.ejemplarRepo = ejemplarRepo;
        this.personaRepo = personaRepo;
        this.usuarioRepo = usuarioRepo;
    }

    // ==========================================
    // B-13: LISTAR PRESTAMOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public PrestamoPaginaDTO listarPrestamos(
            LocalDate desde,
            LocalDate hasta,
            String estudiante,
            Integer codinv,
            Integer estadoDetalle,
            Integer pagina) {

        validarFiltros(desde, hasta, pagina);

        if (!Objects.equals(estadoDetalle, 1)
                && !Objects.equals(estadoDetalle, 0)) {

            throw new IllegalArgumentException(
                    "Estado del detalle inválido.");
        }

        if (codinv != null && codinv <= 0) {

            throw new IllegalArgumentException(
                    "Número de inventario inválido.");
        }

        Page<MPrestamoE> resultado =
                mPrestamoRepo.listarParaDevoluciones(
                        desde,
                        hasta,
                        normalizarFiltro(estudiante),
                        codinv,
                        estadoDetalle,
                        PageRequest.of(
                                pagina,
                                TAMANIO_PAGINA)
                );

        List<PrestamoResponseDTO> contenido =
                resultado.getContent()
                        .stream()
                        .map(this::convertirPrestamoDTO)
                        .toList();

        return new PrestamoPaginaDTO(
                contenido,
                resultado.getNumber(),
                resultado.getTotalPages(),
                resultado.getTotalElements(),
                resultado.getSize()
        );
    }

    // ==========================================
    // B-13: DETALLE DEL PRESTAMO
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoDetalleDTO>
            obtenerDetallePrestamo(Integer codp) {

        validarCodigo(codp, "préstamo");

        MPrestamoE prestamo =
                mPrestamoRepo.findById(codp)
                        .orElseThrow(() ->
                            new IllegalArgumentException(
                                "El préstamo no existe."));

        if (!Objects.equals(prestamo.getEstado(), 1)) {

            throw new IllegalStateException(
                    "El préstamo está dado de baja.");
        }

        return dPrestamoRepo.listarDetalle(codp)
                .stream()
                .map(d -> new PrestamoDetalleDTO(
                        d.getEjemplar().getCodinv(),
                        d.getEjemplar()
                                .getTexto().getTitulo(),
                        d.getEstado()
                ))
                .toList();
    }

    // ==========================================
    // B-13: REGISTRAR DEVOLUCION
    // ==========================================

    @Override
    public DevolucionResponseDTO registrarDevolucion(
            DevolucionRequestDTO datos,
            String login) {

        validarDatosDevolucion(datos);

        UsuarioE responsable =
                buscarUsuarioActivo(login);

        // Bloquear préstamo.

        MPrestamoE prestamo =
                buscarPrestamoBloqueado(datos.getCodp());

        if (!Objects.equals(prestamo.getEstado(), 1)) {

            throw new IllegalStateException(
                    "El préstamo está dado de baja.");
        }

        // Ordenar códigos antes de bloquear ejemplares.

        List<Integer> codigos =
                datos.getEjemplares()
                        .stream()
                        .sorted()
                        .toList();

        List<DPrestamoE> detallesPrestamo =
                new ArrayList<>();

        List<EjemplarE> ejemplares =
                new ArrayList<>();

        // Validar todos los ejemplares.

        for (Integer codinv : codigos) {

            EjemplarE ejemplar =
                    buscarEjemplarBloqueado(codinv);

            DPrestamoId id = new DPrestamoId(
                    prestamo.getCodp(),
                    codinv
            );

            DPrestamoE detalle =
                    dPrestamoRepo.findById(id)
                            .orElseThrow(() ->
                                new IllegalArgumentException(
                                    "El ejemplar " + codinv
                                    + " no pertenece al préstamo."));

            if (!Objects.equals(detalle.getEstado(), 1)) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " ya fue devuelto.");
            }

            if (!Objects.equals(ejemplar.getEstado(), 1)
                    || !Objects.equals(
                            ejemplar.getDisponible(), 0)) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " presenta una inconsistencia "
                        + "en su estado o disponibilidad.");
            }

            if (dPrestamoRepo
                    .contarOtrosPrestamosPendientes(
                            codinv,
                            prestamo.getCodp()) > 0) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " tiene otro préstamo pendiente.");
            }

            detallesPrestamo.add(detalle);
            ejemplares.add(ejemplar);
        }

        // Registrar maestro de devolución.

        MDevolE devolucion = new MDevolE();

        devolucion.setFecha(LocalDate.now());
        devolucion.setEstado(1);
        devolucion.setResponsable(responsable);
        devolucion.setPrestamo(prestamo);

        devolucion = mDevolRepo.saveAndFlush(
                devolucion);

        // Registrar detalle de devolución.

        for (int i = 0; i < ejemplares.size(); i++) {

            EjemplarE ejemplar = ejemplares.get(i);

            DPrestamoE detallePrestamo =
                    detallesPrestamo.get(i);

            DDevolId id = new DDevolId(
                    devolucion.getCodd(),
                    ejemplar.getCodinv()
            );

            DDevolE detalleDevolucion =
                    new DDevolE();

            detalleDevolucion.setId(id);
            detalleDevolucion.setDevolucion(devolucion);
            detalleDevolucion.setEjemplar(ejemplar);

            dDevolRepo.save(detalleDevolucion);

            // Marcar detalle como devuelto.

            detallePrestamo.setEstado(0);

            dPrestamoRepo.save(detallePrestamo);

            // Liberar ejemplar.

            ejemplar.setDisponible(1);

            ejemplarRepo.save(ejemplar);
        }

        dDevolRepo.flush();

        return convertirDevolucionDTO(
                devolucion, true);
    }

    // ==========================================
    // B-14: LISTAR DEVOLUCIONES
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public DevolucionPaginaDTO listarDevoluciones(
            LocalDate desde,
            LocalDate hasta,
            String estudiante,
            Integer estado,
            Integer pagina) {

        validarFiltros(desde, hasta, pagina);

        if (estado != null
                && estado != 0
                && estado != 1) {

            throw new IllegalArgumentException(
                    "Estado de devolución inválido.");
        }

        Page<MDevolE> resultado =
                mDevolRepo.listarDevoluciones(
                        desde,
                        hasta,
                        normalizarFiltro(estudiante),
                        estado,
                        PageRequest.of(
                                pagina,
                                TAMANIO_PAGINA)
                );

        List<DevolucionResponseDTO> contenido =
                resultado.getContent()
                        .stream()
                        .map(d -> convertirDevolucionDTO(
                                d, false))
                        .toList();

        return new DevolucionPaginaDTO(
                contenido,
                resultado.getNumber(),
                resultado.getTotalPages(),
                resultado.getTotalElements(),
                resultado.getSize()
        );
    }

    // ==========================================
    // B-14: DETALLE DE DEVOLUCION
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<DevolucionDetalleDTO>
            obtenerDetalleDevolucion(Integer codd) {

        validarCodigo(codd, "devolución");

        if (!mDevolRepo.existsById(codd)) {

            throw new IllegalArgumentException(
                    "La devolución no existe.");
        }

        return dDevolRepo.listarDetalle(codd)
                .stream()
                .map(this::convertirDetalleDevolucionDTO)
                .toList();
    }

    // ==========================================
    // B-14: ANULAR DEVOLUCION
    // ==========================================

    @Override
    public void anularDevolucion(
            Integer codd,
            String login) {

        validarCodigo(codd, "devolución");

        buscarUsuarioActivo(login);

        // Bloquear devolución.

        MDevolE devolucion =
                mDevolRepo.buscarParaActualizar(codd)
                        .orElseThrow(() ->
                            new IllegalArgumentException(
                                "La devolución no existe."));

        if (!Objects.equals(devolucion.getEstado(), 1)) {

            throw new IllegalStateException(
                    "La devolución ya fue anulada.");
        }

        Integer codp =
                devolucion.getPrestamo().getCodp();

        // Bloquear préstamo original.

        MPrestamoE prestamo =
                buscarPrestamoBloqueado(codp);

        if (!Objects.equals(prestamo.getEstado(), 1)) {

            throw new IllegalStateException(
                    "El préstamo original está dado de baja.");
        }

        List<DDevolE> detalles =
                dDevolRepo.listarDetalle(codd);

        if (detalles.isEmpty()) {

            throw new IllegalStateException(
                    "La devolución no tiene ejemplares.");
        }

        List<Integer> codigos =
                detalles.stream()
                        .map(d -> d.getId().getCodinv())
                        .sorted()
                        .toList();

        List<EjemplarE> ejemplares =
                new ArrayList<>();

        List<DPrestamoE> detallesPrestamo =
                new ArrayList<>();

        // Validar antes de realizar modificaciones.

        for (Integer codinv : codigos) {

            EjemplarE ejemplar =
                    buscarEjemplarBloqueado(codinv);

            if (!Objects.equals(ejemplar.getEstado(), 1)) {

                throw new IllegalStateException(
                        "No se puede anular. El ejemplar "
                        + codinv + " está dado de baja.");
            }

            if (dPrestamoRepo
                    .contarOtrosPrestamosPendientes(
                            codinv, codp) > 0) {

                throw new IllegalStateException(
                        "No se puede anular. El ejemplar "
                        + codinv
                        + " tiene otro préstamo pendiente.");
            }

            if (!Objects.equals(
                    ejemplar.getDisponible(), 1)) {

                throw new IllegalStateException(
                        "No se puede anular. El ejemplar "
                        + codinv + " no está disponible.");
            }

            DPrestamoId id = new DPrestamoId(
                    codp, codinv);

            DPrestamoE detallePrestamo =
                    dPrestamoRepo.findById(id)
                            .orElseThrow(() ->
                                new IllegalStateException(
                                    "No existe el detalle "
                                    + "del préstamo original."));

            if (!Objects.equals(
                    detallePrestamo.getEstado(), 0)) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " no está en estado devuelto.");
            }

            if (dDevolRepo
                    .contarOtrasDevolucionesActivas(
                            codp, codinv, codd) > 0) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " tiene otra devolución activa.");
            }

            ejemplares.add(ejemplar);

            detallesPrestamo.add(detallePrestamo);
        }

        // Revertir estados.

        for (int i = 0; i < ejemplares.size(); i++) {

            EjemplarE ejemplar = ejemplares.get(i);

            DPrestamoE detallePrestamo =
                    detallesPrestamo.get(i);

            // Volver al estado prestado.

            detallePrestamo.setEstado(1);

            dPrestamoRepo.save(detallePrestamo);

            // Volver al estado ocupado.

            ejemplar.setDisponible(0);

            ejemplarRepo.save(ejemplar);
        }

        // Baja lógica de la devolución.

        devolucion.setEstado(0);

        mDevolRepo.save(devolucion);

        // DDEVOL se conserva como historial.
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================

    private void validarDatosDevolucion(
            DevolucionRequestDTO datos) {

        if (datos == null) {

            throw new IllegalArgumentException(
                    "Debe ingresar los datos de devolución.");
        }

        validarCodigo(datos.getCodp(), "préstamo");

        if (datos.getEjemplares() == null
                || datos.getEjemplares().isEmpty()) {

            throw new IllegalArgumentException(
                    "Debe seleccionar al menos un ejemplar.");
        }

        for (Integer codinv : datos.getEjemplares()) {

            if (codinv == null || codinv <= 0) {

                throw new IllegalArgumentException(
                        "Número de inventario inválido.");
            }
        }

        if (new HashSet<>(datos.getEjemplares()).size()
                != datos.getEjemplares().size()) {

            throw new IllegalArgumentException(
                    "No se permite repetir ejemplares.");
        }
    }

    private void validarFiltros(
            LocalDate desde,
            LocalDate hasta,
            Integer pagina) {

        if (pagina == null || pagina < 0) {

            throw new IllegalArgumentException(
                    "Número de página inválido.");
        }

        if (desde != null
                && hasta != null
                && hasta.isBefore(desde)) {

            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior "
                    + "a la fecha inicial.");
        }
    }

    private void validarCodigo(
            Integer codigo,
            String entidad) {

        if (codigo == null || codigo <= 0) {

            throw new IllegalArgumentException(
                    "Código de " + entidad + " inválido.");
        }
    }

    private String normalizarFiltro(String filtro) {

        if (filtro == null || filtro.isBlank()) {
            return null;
        }

        return filtro.trim();
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private MPrestamoE buscarPrestamoBloqueado(
            Integer codp) {

        return mPrestamoRepo
                .buscarParaActualizar(codp)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "El préstamo no existe."));
    }

    private EjemplarE buscarEjemplarBloqueado(
            Integer codinv) {

        return ejemplarRepo
                .buscarParaActualizar(codinv)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "El ejemplar " + codinv
                        + " no existe."));
    }

    private UsuarioE buscarUsuarioActivo(
            String login) {

        if (login == null || login.isBlank()) {

            throw new IllegalArgumentException(
                    "Usuario responsable inválido.");
        }

        UsuarioE usuario =
                usuarioRepo.findById(login)
                        .orElseThrow(() ->
                            new IllegalArgumentException(
                                "El usuario no existe."));

        if (!Objects.equals(usuario.getEstado(), 1)) {

            throw new IllegalStateException(
                    "El usuario no está activo.");
        }

        return usuario;
    }

    private String nombreEstudiante(DatoE dato) {

        PersonaE persona =
                personaRepo.findById(dato.getCodper())
                        .orElseThrow(() ->
                            new IllegalArgumentException(
                                "El estudiante no existe."));

        return Stream.of(
                    persona.getNombre(),
                    persona.getAp(),
                    persona.getAm()
                )
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(" "));
    }

    // ==========================================
    // CONVERSION A DTO
    // ==========================================

    private PrestamoResponseDTO convertirPrestamoDTO(
            MPrestamoE prestamo) {

        DatoE estudiante = prestamo.getEstudiante();

        return new PrestamoResponseDTO(
                prestamo.getCodp(),
                prestamo.getFecha(),
                prestamo.getFini(),
                prestamo.getFfin(),
                prestamo.getTipopres(),
                prestamo.getEstado(),
                estudiante.getCi(),
                nombreEstudiante(estudiante),
                prestamo.getResponsable().getLogin(),
                List.of()
        );
    }

    private DevolucionDetalleDTO
            convertirDetalleDevolucionDTO(
                    DDevolE detalle) {

        return new DevolucionDetalleDTO(
                detalle.getEjemplar().getCodinv(),
                detalle.getEjemplar()
                        .getTexto().getTitulo()
        );
    }

    private DevolucionResponseDTO
            convertirDevolucionDTO(
                    MDevolE devolucion,
                    boolean incluirDetalles) {

        MPrestamoE prestamo =
                devolucion.getPrestamo();

        DatoE estudiante =
                prestamo.getEstudiante();

        List<DevolucionDetalleDTO> detalles =
                List.of();

        if (incluirDetalles) {

            detalles = dDevolRepo
                    .listarDetalle(devolucion.getCodd())
                    .stream()
                    .map(this::convertirDetalleDevolucionDTO)
                    .toList();
        }

        return new DevolucionResponseDTO(
                devolucion.getCodd(),
                devolucion.getFecha(),
                prestamo.getCodp(),
                estudiante.getCi(),
                nombreEstudiante(estudiante),
                devolucion.getResponsable().getLogin(),
                devolucion.getEstado(),
                detalles
        );
    }
}
