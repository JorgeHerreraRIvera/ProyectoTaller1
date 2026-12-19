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

import com.proyecto.biblioteca.model.Dto.request.PrestamoRequestDTO;

import com.proyecto.biblioteca.model.Dto.response.PrestamoResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoDetalleDTO;
import com.proyecto.biblioteca.model.Dto.response.PrestamoPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.EstudiantePrestamoDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarDisponibleDTO;

import com.proyecto.biblioteca.repository.DatoRepo;
import com.proyecto.biblioteca.repository.PersonaRepo;
import com.proyecto.biblioteca.repository.UsuarioRepo;
import com.proyecto.biblioteca.repository.EjemplarRepo;
import com.proyecto.biblioteca.repository.MPrestamoRepo;
import com.proyecto.biblioteca.repository.DPrestamoRepo;

import com.proyecto.biblioteca.service.IPrestamoService;

@Service
@Transactional
public class PrestamoServiceImpl
        implements IPrestamoService {

    private static final int TAMANIO_PAGINA = 15;

    private final MPrestamoRepo mPrestamoRepo;
    private final DPrestamoRepo dPrestamoRepo;
    private final DatoRepo datoRepo;
    private final PersonaRepo personaRepo;
    private final UsuarioRepo usuarioRepo;
    private final EjemplarRepo ejemplarRepo;

    public PrestamoServiceImpl(
            MPrestamoRepo mPrestamoRepo,
            DPrestamoRepo dPrestamoRepo,
            DatoRepo datoRepo,
            PersonaRepo personaRepo,
            UsuarioRepo usuarioRepo,
            EjemplarRepo ejemplarRepo) {

        this.mPrestamoRepo = mPrestamoRepo;
        this.dPrestamoRepo = dPrestamoRepo;
        this.datoRepo = datoRepo;
        this.personaRepo = personaRepo;
        this.usuarioRepo = usuarioRepo;
        this.ejemplarRepo = ejemplarRepo;
    }
    
    // ==========================================
    // 8.2: LISTAR MIS PRESTAMOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoResponseDTO> listarMisPrestamos(
            String login) {

        UsuarioE usuario = buscarUsuarioActivo(login);

        PersonaE persona =
                buscarPersona(usuario.getCodper());

        if (!Objects.equals(persona.getEstado(), 1)) {

            throw new IllegalStateException(
                    "La persona no está activa.");
        }

        return mPrestamoRepo
                .listarMisPrestamos(usuario.getCodper())
                .stream()
                .map(p -> convertirPrestamoDTO(p, true))
                .toList();
    }

    // ==========================================
    // B-12: LISTAR PRESTAMOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public PrestamoPaginaDTO listarPrestamos(
            LocalDate desde,
            LocalDate hasta,
            String estudiante,
            Integer estado,
            Integer pagina) {

        if (pagina == null || pagina < 0) {
            throw new IllegalArgumentException(
                    "Número de página inválido.");
        }

        if (estado != null
                && estado != 0
                && estado != 1) {

            throw new IllegalArgumentException(
                    "Estado del préstamo inválido.");
        }

        if (desde != null
                && hasta != null
                && hasta.isBefore(desde)) {

            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior "
                    + "a la fecha inicial.");
        }

        String filtro = estudiante == null
                ? null
                : estudiante.trim();

        if (filtro != null && filtro.isEmpty()) {
            filtro = null;
        }

        Page<MPrestamoE> resultado =
                mPrestamoRepo.listarPrestamos(
                        desde,
                        hasta,
                        filtro,
                        estado,
                        PageRequest.of(
                                pagina,
                                TAMANIO_PAGINA)
                );

        List<PrestamoResponseDTO> contenido =
                resultado.getContent()
                        .stream()
                        .map(p -> convertirPrestamoDTO(
                                p, false))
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
    // B-12: OBTENER PRESTAMO COMPLETO
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public PrestamoResponseDTO obtenerPrestamo(
            Integer codp) {

        MPrestamoE prestamo = buscarPrestamo(codp);

        return convertirPrestamoDTO(
                prestamo, true);
    }

    // ==========================================
    // B-12: OBTENER DETALLE
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoDetalleDTO> obtenerDetalle(
            Integer codp) {

        buscarPrestamo(codp);

        return dPrestamoRepo.listarDetalle(codp)
                .stream()
                .map(this::convertirDetalleDTO)
                .toList();
    }

    // ==========================================
    // B-12.1: LISTAR ESTUDIANTES
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<EstudiantePrestamoDTO>
            listarEstudiantes() {

        return datoRepo.listarEstudiantesActivos()
                .stream()
                .map(dato -> {

                    PersonaE persona =
                            buscarPersona(
                                    dato.getCodper());

                    return new EstudiantePrestamoDTO(
                            dato.getCi(),
                            persona.getCodper(),
                            persona.getNombre(),
                            persona.getAp(),
                            persona.getAm(),
                            nombreCompleto(persona)
                    );
                })
                .toList();
    }

    // ==========================================
    // B-12.1: EJEMPLARES DISPONIBLES
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<EjemplarDisponibleDTO>
            listarEjemplaresDisponibles() {

        return ejemplarRepo
                .listarEjemplaresDisponibles()
                .stream()
                .map(e -> new EjemplarDisponibleDTO(
                        e.getCodinv(),
                        e.getTexto().getCodt(),
                        e.getTexto().getTitulo(),
                        e.getDisponible()
                ))
                .toList();
    }

    // ==========================================
    // B-12.1: ADICIONAR NUEVO PRESTAMO
    // ==========================================

    @Override
    public PrestamoResponseDTO adicionarPrestamo(
            PrestamoRequestDTO datos,
            String login) {

        validarDatosPrestamo(datos);

        DatoE estudiante =
                datoRepo.findById(datos.getCi())
                        .orElseThrow(() ->
                            new IllegalArgumentException(
                                "El estudiante no existe."));

        PersonaE persona =
                buscarPersona(estudiante.getCodper());

        if (!Objects.equals(
                persona.getEstado(), 1)) {

            throw new IllegalStateException(
                    "El estudiante no está activo.");
        }

        if (!"A".equals(persona.getTipoper())) {

            throw new IllegalArgumentException(
                    "La persona seleccionada "
                    + "no es un estudiante.");
        }

        UsuarioE responsable =
                buscarUsuarioActivo(login);

        // Ordenar códigos antes de bloquearlos.

        List<Integer> codigos =
                datos.getEjemplares()
                        .stream()
                        .sorted()
                        .toList();

        List<EjemplarE> ejemplares =
                new ArrayList<>();

        // Bloquear y validar todos los ejemplares.

        for (Integer codinv : codigos) {

            EjemplarE ejemplar =
                    buscarEjemplarBloqueado(codinv);

            if (!Objects.equals(
                    ejemplar.getEstado(), 1)) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " está dado de baja.");
            }

            if (!Objects.equals(
                    ejemplar.getDisponible(), 1)) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " no está disponible.");
            }

            if (!Objects.equals(
                    ejemplar.getTexto()
                            .getEstado(), 1)) {

                throw new IllegalStateException(
                        "El texto del ejemplar "
                        + codinv
                        + " está dado de baja.");
            }

            ejemplares.add(ejemplar);
        }

        // Registrar cabecera del préstamo.

        MPrestamoE prestamo = new MPrestamoE();

        prestamo.setFecha(datos.getFecha());
        prestamo.setFini(datos.getFini());
        prestamo.setFfin(datos.getFfin());
        prestamo.setTipopres(datos.getTipopres());
        prestamo.setEstado(1);
        prestamo.setEstudiante(estudiante);
        prestamo.setResponsable(responsable);

        prestamo = mPrestamoRepo.saveAndFlush(
                prestamo);

        // Registrar detalles y ocupar ejemplares.

        for (EjemplarE ejemplar : ejemplares) {

            DPrestamoId id = new DPrestamoId(
                    prestamo.getCodp(),
                    ejemplar.getCodinv()
            );

            DPrestamoE detalle = new DPrestamoE();

            detalle.setId(id);
            detalle.setPrestamo(prestamo);
            detalle.setEjemplar(ejemplar);
            detalle.setEstado(1);

            dPrestamoRepo.save(detalle);

            ejemplar.setDisponible(0);

            ejemplarRepo.save(ejemplar);
        }

        dPrestamoRepo.flush();

        return convertirPrestamoDTO(
                prestamo, true);
    }

    // ==========================================
    // B-12.2: ELIMINAR PRESTAMO LOGICAMENTE
    // ==========================================

    @Override
    public void eliminarPrestamo(Integer codp) {

        if (codp == null || codp <= 0) {

            throw new IllegalArgumentException(
                    "Código de préstamo inválido.");
        }

        MPrestamoE prestamo =
                mPrestamoRepo.buscarParaActualizar(codp)
                        .orElseThrow(() ->
                            new IllegalArgumentException(
                                "El préstamo no existe."));

        if (!Objects.equals(
                prestamo.getEstado(), 1)) {

            throw new IllegalStateException(
                    "El préstamo ya fue dado de baja.");
        }

        // Impedir anulación si existen devoluciones.

        if (mPrestamoRepo.tieneDevoluciones(codp)) {

            throw new IllegalStateException(
                    "No se puede eliminar el préstamo "
                    + "porque tiene devoluciones registradas.");
        }

        List<DPrestamoE> detalles =
                dPrestamoRepo.listarDetalle(codp);

        if (detalles.isEmpty()) {

            throw new IllegalStateException(
                    "El préstamo no tiene ejemplares asociados.");
        }

        List<Integer> codigos = detalles.stream()
                .map(d -> d.getId().getCodinv())
                .sorted()
                .toList();

        for (DPrestamoE detalle : detalles) {

            if (!Objects.equals(
                    detalle.getEstado(), 1)) {

                throw new IllegalStateException(
                        "El préstamo contiene ejemplares "
                        + "que ya no están en estado prestado.");
            }
        }

        // Bloquear y liberar ejemplares.

        for (Integer codinv : codigos) {

            EjemplarE ejemplar =
                    buscarEjemplarBloqueado(codinv);

            if (!Objects.equals(
                    ejemplar.getDisponible(), 0)) {

                throw new IllegalStateException(
                        "El ejemplar " + codinv
                        + " presenta una inconsistencia "
                        + "en su disponibilidad.");
            }

            ejemplar.setDisponible(1);

            ejemplarRepo.save(ejemplar);
        }

        // Baja lógica del maestro.

        prestamo.setEstado(0);

        mPrestamoRepo.save(prestamo);

        // Los detalles se conservan como historial.
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================

    private void validarDatosPrestamo(
            PrestamoRequestDTO datos) {

        if (datos == null) {

            throw new IllegalArgumentException(
                    "Debe ingresar los datos del préstamo.");
        }

        if (datos.getFecha() == null
                || datos.getFini() == null
                || datos.getFfin() == null) {

            throw new IllegalArgumentException(
                    "Debe ingresar todas las fechas.");
        }

        if (datos.getFfin()
                .isBefore(datos.getFini())) {

            throw new IllegalArgumentException(
                    "La fecha fin no puede ser anterior "
                    + "a la fecha inicio.");
        }

        if (!Objects.equals(datos.getTipopres(), 1)
                && !Objects.equals(
                        datos.getTipopres(), 2)) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un tipo de préstamo.");
        }

        if (datos.getCi() == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un estudiante.");
        }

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
                    "No se permite repetir ejemplares "
                    + "en un mismo préstamo.");
        }
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private MPrestamoE buscarPrestamo(Integer codp) {

        if (codp == null || codp <= 0) {

            throw new IllegalArgumentException(
                    "Código de préstamo inválido.");
        }

        return mPrestamoRepo.findById(codp)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "El préstamo no existe."));
    }

    private PersonaE buscarPersona(Integer codper) {

        return personaRepo.findById(codper)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "La persona no existe."));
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

    private EjemplarE buscarEjemplarBloqueado(
            Integer codinv) {

        return ejemplarRepo
                .buscarParaActualizar(codinv)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "El ejemplar " + codinv
                        + " no existe."));
    }

    private String nombreCompleto(PersonaE persona) {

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

    private PrestamoDetalleDTO convertirDetalleDTO(
            DPrestamoE detalle) {

        return new PrestamoDetalleDTO(
                detalle.getEjemplar().getCodinv(),
                detalle.getEjemplar()
                        .getTexto().getTitulo(),
                detalle.getEstado()
        );
    }

    private PrestamoResponseDTO convertirPrestamoDTO(
            MPrestamoE prestamo,
            boolean incluirDetalles) {

        DatoE estudiante = prestamo.getEstudiante();

        PersonaE persona =
                buscarPersona(estudiante.getCodper());

        List<PrestamoDetalleDTO> detalles =
                List.of();

        if (incluirDetalles) {

            detalles = dPrestamoRepo
                    .listarDetalle(prestamo.getCodp())
                    .stream()
                    .map(this::convertirDetalleDTO)
                    .toList();
        }

        return new PrestamoResponseDTO(
                prestamo.getCodp(),
                prestamo.getFecha(),
                prestamo.getFini(),
                prestamo.getFfin(),
                prestamo.getTipopres(),
                prestamo.getEstado(),
                estudiante.getCi(),
                nombreCompleto(persona),
                prestamo.getResponsable().getLogin(),
                detalles
        );
    }
}