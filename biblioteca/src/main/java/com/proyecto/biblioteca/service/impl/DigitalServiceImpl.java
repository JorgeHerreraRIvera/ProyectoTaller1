package com.proyecto.biblioteca.service.impl;

import java.io.IOException;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.TipoTexE;

import com.proyecto.biblioteca.model.Dto.response.DigitalResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.DigitalPaginaDTO;

import com.proyecto.biblioteca.repository.TipoTexRepo;
import com.proyecto.biblioteca.repository.AreaRepo;
import com.proyecto.biblioteca.repository.EditorialRepo;
import com.proyecto.biblioteca.repository.TipoRepo;

import com.proyecto.biblioteca.service.IDigitalService;
import com.proyecto.biblioteca.service.IDocumentoService;

@Service
@Transactional(readOnly = true)
public class DigitalServiceImpl
        implements IDigitalService {

    private final TipoTexRepo tipoTexRepo;
    private final AreaRepo areaRepo;
    private final EditorialRepo editorialRepo;
    private final TipoRepo tipoRepo;
    private final IDocumentoService documentoService;

    private static final int TAMANIO_PAGINA = 10;

    public DigitalServiceImpl(
            TipoTexRepo tipoTexRepo,
            AreaRepo areaRepo,
            EditorialRepo editorialRepo,
            TipoRepo tipoRepo,
            IDocumentoService documentoService) {

        this.tipoTexRepo = tipoTexRepo;
        this.areaRepo = areaRepo;
        this.editorialRepo = editorialRepo;
        this.tipoRepo = tipoRepo;
        this.documentoService = documentoService;
    }

    // ==========================================
    // B-20: BUSQUEDA DE DOCUMENTOS DIGITALES
    // ==========================================

    @Override
    public DigitalPaginaDTO buscarDigitales(
            String titulo,
            String autor,
            Integer coda,
            Integer code,
            Integer codtipo,
            Integer pagina) {

        if (pagina == null || pagina < 0) {

            throw new IllegalArgumentException(
                "Número de página inválido."
            );
        }

        validarCodigo(coda);
        validarCodigo(code);
        validarCodigo(codtipo);

        String tituloBusqueda =
                titulo == null ? "" : titulo.trim();

        String autorBusqueda =
                autor == null ? "" : autor.trim();

        Page<TipoTexE> resultado =
                tipoTexRepo.buscarDigitales(
                    tituloBusqueda,
                    autorBusqueda,
                    coda,
                    code,
                    codtipo,
                    PageRequest.of(
                        pagina,
                        TAMANIO_PAGINA
                    )
                );

        List<DigitalResponseDTO> contenido =
                resultado.getContent()
                    .stream()
                    .map(this::convertirDTO)
                    .toList();

        return new DigitalPaginaDTO(
                contenido,
                resultado.getNumber(),
                resultado.getTotalPages(),
                resultado.getTotalElements(),
                resultado.getSize()
        );
    }

    // ==========================================
    // CONVERTIR RESULTADO A DTO
    // ==========================================

    private DigitalResponseDTO convertirDTO(
            TipoTexE relacion) {

        var texto = relacion.getTexto();

        List<String> listaAutores =
                tipoTexRepo.obtenerAutoresDigital(
                    texto.getCodt()
                );

        String autores = listaAutores.isEmpty()

                ? "Sin autor registrado"

                : String.join(", ", listaAutores);

        return new DigitalResponseDTO(

                texto.getCodt(),

                relacion.getTipo().getCodtipo(),

                texto.getTitulo(),

                autores,

                texto.getArea().getNombre(),

                texto.getEditorial().getNombre(),

                relacion.getTipo().getNombre(),

                texto.getFechapub()
        );
    }

    // ==========================================
    // B-20: CATALOGOS PARA LOS FILTROS
    // ==========================================

    @Override
    public Map<String, List<Map<String, Object>>>
            obtenerCatalogos() {

        List<Map<String, Object>> areas =
                areaRepo.findAll()
                    .stream()
                    .filter(a ->
                        Integer.valueOf(1)
                            .equals(a.getEstado())
                    )
                    .sorted(
                        Comparator.comparing(
                            a -> a.getNombre()
                        )
                    )
                    .map(a -> Map.<String, Object>of(
                        "codigo", a.getCoda(),
                        "nombre", a.getNombre()
                    ))
                    .toList();

        List<Map<String, Object>> editoriales =
                editorialRepo.findAll()
                    .stream()
                    .filter(e ->
                        Integer.valueOf(1)
                            .equals(e.getEstado())
                    )
                    .sorted(
                        Comparator.comparing(
                            e -> e.getNombre()
                        )
                    )
                    .map(e -> Map.<String, Object>of(
                        "codigo", e.getCode(),
                        "nombre", e.getNombre()
                    ))
                    .toList();

        List<Map<String, Object>> tipos =
                tipoRepo.findAll()
                    .stream()
                    .filter(t ->
                        Integer.valueOf(1)
                            .equals(t.getEstado())
                        &&
                        Integer.valueOf(1)
                            .equals(t.getSw())
                    )
                    .sorted(
                        Comparator.comparing(
                            t -> t.getNombre()
                        )
                    )
                    .map(t -> Map.<String, Object>of(
                        "codigo", t.getCodtipo(),
                        "nombre", t.getNombre()
                    ))
                    .toList();

        return Map.of(
                "areas", areas,
                "editoriales", editoriales,
                "tipos", tipos
        );
    }

    // ==========================================
    // B-20.1: OBTENER DOCUMENTO DIGITAL
    // ==========================================

    @Override
    public Resource obtenerDocumento(
            Integer codt,
            Integer codtipo) throws IOException {

        validarCodigo(codt);
        validarCodigo(codtipo);

        TipoTexE relacion =
                tipoTexRepo.buscarDocumentoDigital(
                    codt,
                    codtipo
                )
                .orElseThrow(() ->
                    new FileNotFoundException(
                        "Documento digital no encontrado."
                    )
                );

        return documentoService.obtenerDocumento(
                relacion.getDocum()
        );
    }

    // ==========================================
    // VALIDAR CODIGOS
    // ==========================================

    private void validarCodigo(Integer codigo) {

        if (codigo != null && codigo <= 0) {

            throw new IllegalArgumentException(
                "Código de búsqueda inválido."
            );
        }
    }
}