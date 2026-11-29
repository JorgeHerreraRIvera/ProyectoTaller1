package com.proyecto.biblioteca.service.impl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.EjemplarE;
import com.proyecto.biblioteca.model.TextoE;
import com.proyecto.biblioteca.model.UsuarioE;

import com.proyecto.biblioteca.model.Dto.request.EjemplarRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarPaginaDTO;
import com.proyecto.biblioteca.model.Dto.response.EjemplarResponseDTO;

import com.proyecto.biblioteca.repository.EjemplarRepo;
import com.proyecto.biblioteca.repository.TextoRepo;
import com.proyecto.biblioteca.repository.UsuarioRepo;

import com.proyecto.biblioteca.service.IEjemplarService;

@Service
@Transactional
public class EjemplarServiceImpl
        implements IEjemplarService {

    private static final int TAMANIO_PAGINA = 10;

    private final EjemplarRepo ejemplarRepo;
    private final TextoRepo textoRepo;
    private final UsuarioRepo usuarioRepo;

    public EjemplarServiceImpl(
            EjemplarRepo ejemplarRepo,
            TextoRepo textoRepo,
            UsuarioRepo usuarioRepo) {

        this.ejemplarRepo = ejemplarRepo;
        this.textoRepo = textoRepo;
        this.usuarioRepo = usuarioRepo;
    }

    // ==========================================
    // B-11: LISTAR EJEMPLARES
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public EjemplarPaginaDTO listarEjemplares(
            Integer codt,
            Integer estado,
            Integer pagina) {

        buscarTexto(codt);

        if (estado == null ||
                (estado != 0 && estado != 1)) {

            throw new IllegalArgumentException(
                "Estado de ejemplar inválido."
            );
        }

        if (pagina == null || pagina < 0) {

            throw new IllegalArgumentException(
                "Número de página inválido."
            );
        }

        Page<EjemplarE> resultado =
                ejemplarRepo.listarEjemplares(
                    codt,
                    estado,
                    PageRequest.of(
                        pagina,
                        TAMANIO_PAGINA
                    )
                );

        List<EjemplarResponseDTO> contenido =
                resultado.getContent()
                    .stream()
                    .map(this::convertirDTO)
                    .toList();

        return new EjemplarPaginaDTO(
            contenido,
            resultado.getNumber(),
            resultado.getTotalPages(),
            resultado.getTotalElements(),
            resultado.getSize()
        );
    }

    // ==========================================
    // OBTENER EJEMPLAR
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public EjemplarResponseDTO obtenerEjemplar(
            Integer codinv) {

        return convertirDTO(
            buscarEjemplar(codinv)
        );
    }

    // ==========================================
    // B-11.1: ADICIONAR NUEVO EJEMPLAR
    // ==========================================

    @Override
    public EjemplarResponseDTO adicionarEjemplar(
            EjemplarRequestDTO datos,
            String login) {

        if (datos == null) {
            throw new IllegalArgumentException(
                "Debe ingresar los datos del ejemplar."
            );
        }

        validarNumeroInventario(datos.getCodinv());

        TextoE texto = buscarTexto(datos.getCodt());

        if (!Integer.valueOf(1).equals(
                texto.getEstado())) {

            throw new IllegalStateException(
                "No se pueden adicionar ejemplares "
                + "a un texto dado de baja."
            );
        }

        UsuarioE usuario = buscarUsuario(login);

        if (ejemplarRepo.existsById(datos.getCodinv())) {

            throw new IllegalArgumentException(
                "El número de inventario ya existe."
            );
        }

        try {

            ejemplarRepo.insertarEjemplar(
                datos.getCodinv(),
                texto.getCodt(),
                usuario.getLogin()
            );

        } catch (DataIntegrityViolationException error) {

            throw new IllegalStateException(
                "No se pudo registrar el ejemplar. "
                + "Verifique que el número de inventario "
                + "no esté repetido.",
                error
            );
        }

        return convertirDTO(
            buscarEjemplar(datos.getCodinv())
        );
    }

    // ==========================================
    // B-11.2: MODIFICAR EJEMPLAR
    // ==========================================

    @Override
    public EjemplarResponseDTO modificarEjemplar(
            Integer codinv,
            EjemplarRequestDTO datos) {

        if (datos == null) {

            throw new IllegalArgumentException(
                "Debe ingresar el nuevo número "
                + "de inventario."
            );
        }

        Integer nuevo = datos.getCodinv();

        validarNumeroInventario(nuevo);

        EjemplarE ejemplar =
                buscarEjemplar(codinv);

        if (!Integer.valueOf(1).equals(
                ejemplar.getEstado())) {

            throw new IllegalStateException(
                "No se puede modificar un ejemplar "
                + "dado de baja."
            );
        }

        if (codinv.equals(nuevo)) {

            return convertirDTO(ejemplar);
        }

        if (ejemplarRepo.existsById(nuevo)) {

            throw new IllegalArgumentException(
                "El número de inventario ya existe."
            );
        }

        try {

            int modificados =
                ejemplarRepo.modificarNumeroInventario(
                    codinv,
                    nuevo
                );

            if (modificados != 1) {

                throw new IllegalStateException(
                    "No se pudo modificar el ejemplar."
                );
            }

        } catch (DataIntegrityViolationException error) {

            throw new IllegalStateException(
                "No se pudo modificar el número "
                + "de inventario. Verifique que "
                + "no esté repetido.",
                error
            );
        }

        return convertirDTO(
            buscarEjemplar(nuevo)
        );
    }

    // ==========================================
    // B-11.3: ELIMINAR LÓGICAMENTE
    // ==========================================

    @Override
    public void eliminarEjemplar(
            Integer codinv,
            String login) {

        EjemplarE ejemplar =
                buscarEjemplar(codinv);

        if (!Integer.valueOf(1).equals(
                ejemplar.getEstado())) {

            throw new IllegalStateException(
                "El ejemplar ya está dado de baja."
            );
        }

        if (!Integer.valueOf(1).equals(
                ejemplar.getDisponible())) {

            throw new IllegalStateException(
                "No se puede dar de baja "
                + "un ejemplar ocupado."
            );
        }

        UsuarioE usuario = buscarUsuario(login);

        int modificados =
                ejemplarRepo.darDeBaja(
                    codinv,
                    usuario.getLogin()
                );

        if (modificados != 1) {

            throw new IllegalStateException(
                "No se pudo dar de baja el ejemplar."
            );
        }
    }

    // ==========================================
    // B-11.4: HABILITAR EJEMPLAR
    // ==========================================

    @Override
    public void habilitarEjemplar(
            Integer codinv) {

        EjemplarE ejemplar =
                buscarEjemplar(codinv);

        if (!Integer.valueOf(0).equals(
                ejemplar.getEstado())) {

            throw new IllegalStateException(
                "El ejemplar ya está habilitado."
            );
        }

        if (!Integer.valueOf(1).equals(
                ejemplar.getTexto().getEstado())) {

            throw new IllegalStateException(
                "Debe habilitar primero el texto "
                + "al que pertenece el ejemplar."
            );
        }

        int modificados =
                ejemplarRepo.habilitarEjemplar(
                    codinv
                );

        if (modificados != 1) {

            throw new IllegalStateException(
                "No se pudo habilitar el ejemplar."
            );
        }
    }

    // ==========================================
    // VALIDAR NÚMERO DE INVENTARIO
    // ==========================================

    private void validarNumeroInventario(
            Integer codinv) {

        if (codinv == null || codinv <= 0) {

            throw new IllegalArgumentException(
                "Debe ingresar un número de "
                + "inventario entero y positivo."
            );
        }
    }

    // ==========================================
    // BUSCAR TEXTO
    // ==========================================

    private TextoE buscarTexto(Integer codt) {

        if (codt == null) {

            throw new IllegalArgumentException(
                "Debe seleccionar un texto."
            );
        }

        return textoRepo.findById(codt)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "El texto no existe."
                )
            );
    }

    // ==========================================
    // BUSCAR EJEMPLAR
    // ==========================================

    private EjemplarE buscarEjemplar(
            Integer codinv) {

        validarNumeroInventario(codinv);

        return ejemplarRepo.findById(codinv)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "El ejemplar no existe."
                )
            );
    }

    // ==========================================
    // BUSCAR USUARIO AUTENTICADO
    // ==========================================

    private UsuarioE buscarUsuario(String login) {

        if (login == null || login.isBlank()) {

            throw new IllegalArgumentException(
                "No se encontró el usuario autenticado."
            );
        }

        UsuarioE usuario =
            usuarioRepo.findByLogin(login)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "El usuario no existe."
                    )
                );

        if (!Integer.valueOf(1).equals(
                usuario.getEstado())) {

            throw new IllegalStateException(
                "El usuario está dado de baja."
            );
        }

        return usuario;
    }

    // ==========================================
    // CONVERTIR ENTIDAD A DTO
    // ==========================================

    private EjemplarResponseDTO convertirDTO(
            EjemplarE ejemplar) {

        return new EjemplarResponseDTO(

            ejemplar.getCodinv(),

            ejemplar.getDisponible(),

            ejemplar.getEstado(),

            ejemplar.getTexto().getCodt(),

            ejemplar.getTexto().getTitulo(),

            ejemplar.getResponsable().getLogin(),

            ejemplar.getAnulador() == null
                ? null
                : ejemplar.getAnulador().getLogin()
        );
    }
}