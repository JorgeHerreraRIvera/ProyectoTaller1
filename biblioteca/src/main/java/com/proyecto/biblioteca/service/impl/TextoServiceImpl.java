package com.proyecto.biblioteca.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.AreaE;
import com.proyecto.biblioteca.model.AutorE;
import com.proyecto.biblioteca.model.EditorialE;
import com.proyecto.biblioteca.model.EscribenE;
import com.proyecto.biblioteca.model.EscribenId;
import com.proyecto.biblioteca.model.TextoE;
import com.proyecto.biblioteca.model.TipoE;
import com.proyecto.biblioteca.model.TipoTexE;
import com.proyecto.biblioteca.model.TipoTexId;

import com.proyecto.biblioteca.model.Dto.request.TextoRequestDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoAutorDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoTipoDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoResponseDTO;
import com.proyecto.biblioteca.model.Dto.response.TextoPaginaDTO;

import com.proyecto.biblioteca.repository.AreaRepo;
import com.proyecto.biblioteca.repository.AutorRepo;
import com.proyecto.biblioteca.repository.EditorialRepo;
import com.proyecto.biblioteca.repository.EscribenRepo;
import com.proyecto.biblioteca.repository.TextoRepo;
import com.proyecto.biblioteca.repository.TipoRepo;
import com.proyecto.biblioteca.repository.TipoTexRepo;

import com.proyecto.biblioteca.service.ITextoService;

import com.proyecto.biblioteca.service.IDocumentoService;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Transactional
public class TextoServiceImpl implements ITextoService {

    private static final int TAMANIO_PAGINA = 15;

    private final TextoRepo textoRepo;
    private final AreaRepo areaRepo;
    private final EditorialRepo editorialRepo;
    private final AutorRepo autorRepo;
    private final TipoRepo tipoRepo;
    private final EscribenRepo escribenRepo;
    private final TipoTexRepo tipoTexRepo;
    
    private final IDocumentoService documentoService;

    public TextoServiceImpl(
            TextoRepo textoRepo,
            AreaRepo areaRepo,
            EditorialRepo editorialRepo,
            AutorRepo autorRepo,
            TipoRepo tipoRepo,
            EscribenRepo escribenRepo,
            TipoTexRepo tipoTexRepo,
            IDocumentoService documentoService) {

        this.textoRepo = textoRepo;
        this.areaRepo = areaRepo;
        this.editorialRepo = editorialRepo;
        this.autorRepo = autorRepo;
        this.tipoRepo = tipoRepo;
        this.escribenRepo = escribenRepo;
        this.tipoTexRepo = tipoTexRepo;
        this.documentoService = documentoService;
    }

    // ==========================================
    // LISTAR TEXTOS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public TextoPaginaDTO listarTextos(
            String filtro,
            Integer coda,
            Integer code,
            Integer codtipo,
            Integer estado,
            Integer pagina) {

        String filtroLimpio =
                filtro == null ? "" : filtro.trim();

        int numeroPagina = pagina == null ? 0 : pagina;

        if (numeroPagina < 0) {
            throw new IllegalArgumentException(
                    "El número de página no es válido.");
        }

        if (estado != null && estado != 0 && estado != 1) {
            throw new IllegalArgumentException(
                    "El estado seleccionado no es válido.");
        }

        Page<TextoE> resultado = textoRepo.listarTextos(
                filtroLimpio,
                coda,
                code,
                codtipo,
                estado,
                PageRequest.of(numeroPagina, TAMANIO_PAGINA)
        );

        List<TextoResponseDTO> contenido = resultado
                .getContent()
                .stream()
                .map(this::convertirDTO)
                .toList();

        return new TextoPaginaDTO(
                contenido,
                resultado.getNumber(),
                resultado.getTotalPages(),
                resultado.getTotalElements(),
                resultado.getSize()
        );
    }

    // ==========================================
    // OBTENER TEXTO
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public TextoResponseDTO obtenerTexto(Integer codt) {

        TextoE texto = buscarTexto(codt);

        return convertirDTO(texto);
    }

    // ==========================================
    // ADICIONAR TEXTO
    // ==========================================

    @Override
    public TextoResponseDTO adicionarTexto(
            TextoRequestDTO datos) {

        return adicionarTexto(datos, null);
    }

    @Override
    public TextoResponseDTO adicionarTexto(
            TextoRequestDTO datos,
            MultipartFile archivo) {

        // 1. Validar los datos generales
        validarDatos(datos);

        // 2. Validar tipo y documento
        TipoE tipo = validarTipoDocumento(datos, archivo);

        // 3. Crear el nuevo texto
        TextoE texto = new TextoE();

        asignarDatos(texto, datos);

        texto.setEstado(1);

        texto = textoRepo.save(texto);

        // 4. Guardar autores
        guardarAutores(texto, datos.getAutores());

        // 5. Guardar tipo
        guardarTipos(texto, datos.getTipos());

        // 6. Guardar documento cuando SW = 1
        if (Objects.equals(tipo.getSw(), 1)) {

            guardarDocumentoTexto(
                    texto,
                    tipo,
                    archivo
            );
        }

        // 7. Devolver información completa
        return convertirDTO(texto);
    }

	 // ==========================================
	 // B-10.2. MODIFICAR TEXTO
	 // ==========================================
	
	 @Override
	 public TextoResponseDTO modificarTexto(
	         Integer codt,
	         TextoRequestDTO datos) {
	
	     return modificarTexto(
	             codt,
	             datos,
	             null
	     );
	 }
	
	 // ==========================================
	 // MODIFICAR TEXTO CON DOCUMENTO DIGITAL
	 // ==========================================
	
	 @Override
	 public TextoResponseDTO modificarTexto(
	         Integer codt,
	         TextoRequestDTO datos,
	         MultipartFile archivo) {
	
	     // 1. Buscar texto
	
	     TextoE texto = buscarTexto(codt);
	
	     // 2. Verificar estado
	
	     if (!Objects.equals(texto.getEstado(), 1)) {
	
	         throw new IllegalStateException(
	             "No se puede modificar un texto dado de baja."
	         );
	     }
	
	     // 3. Validar datos generales
	
	     validarDatos(datos);
	
	     // 4. Validar tipo seleccionado
	
	     TipoE tipo = validarTipoSeleccionado(datos);
	
	     // 5. Validar documento digital
	
	     validarDocumentoModificacion(
	             texto,
	             tipo,
	             archivo
	     );
	
	     // 6. Actualizar datos del texto
	
	     asignarDatos(texto, datos);
	
	     textoRepo.save(texto);
	
	     // 7. Actualizar autores
	
	     guardarAutores(
	             texto,
	             datos.getAutores()
	     );
	
	     // 8. Preparar documentos anteriores
	
	     prepararDocumentosModificacion(
	             texto,
	             tipo,
	             archivo
	     );
	
	     // 9. Actualizar tipos
	
	     guardarTipos(
	             texto,
	             datos.getTipos()
	     );
	
	     // 10. Guardar nuevo documento si corresponde
	
	     if (Objects.equals(tipo.getSw(), 1)
	             && archivo != null) {
	
	         guardarDocumentoTexto(
	                 texto,
	                 tipo,
	                 archivo
	         );
	     }
	
	     // 11. Devolver información actualizada
	
	     return convertirDTO(texto);
	 }

    // ==========================================
    // ELIMINAR TEXTO - BAJA LÓGICA
    // ==========================================

    @Override
    public void eliminarTexto(Integer codt) {

        TextoE texto = buscarTexto(codt);

        if (Objects.equals(texto.getEstado(), 0)) {
            throw new IllegalStateException(
                    "El texto ya se encuentra dado de baja.");
        }

        texto.setEstado(0);

        textoRepo.save(texto);
    }

    // ==========================================
    // HABILITAR TEXTO
    // ==========================================

    @Override
    public void habilitarTexto(Integer codt) {

        TextoE texto = buscarTexto(codt);

        if (Objects.equals(texto.getEstado(), 1)) {
            throw new IllegalStateException(
                    "El texto ya se encuentra habilitado.");
        }

        texto.setEstado(1);

        textoRepo.save(texto);
    }

    // ==========================================
    // BUSCAR TEXTO POR CÓDIGO
    // ==========================================

    private TextoE buscarTexto(Integer codt) {

        if (codt == null) {
            throw new IllegalArgumentException(
                    "Debe proporcionar el código del texto.");
        }

        return textoRepo.findById(codt)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "El texto solicitado no existe."));
    }

	 // ==========================================
	 // VALIDAR DATOS GENERALES
	 // ==========================================
	
	 private void validarDatos(TextoRequestDTO datos) {
	
	     if (datos == null) {
	         throw new IllegalArgumentException(
	                 "Debe proporcionar los datos del texto.");
	     }
	
	     if (datos.getTitulo() == null
	             || datos.getTitulo().isBlank()) {
	
	         throw new IllegalArgumentException(
	                 "Debe ingresar el título del texto.");
	     }
	
	     validarLongitud(datos.getTitulo(), 150, "título");
	     validarLongitud(datos.getResumen(), 1000, "resumen");
	     validarLongitud(datos.getIsbn(), 20, "ISBN");
	
	     if (datos.getEdicion() != null
	             && datos.getEdicion() <= 0) {
	
	         throw new IllegalArgumentException(
	                 "El número de edición debe ser mayor a cero.");
	     }
	
	     // Validar fecha de publicación
	
	     if (datos.getFechapub() != null
	             && (datos.getFechapub().getYear() < 1
	             || datos.getFechapub().getYear() > 9999)) {
	
	         throw new IllegalArgumentException(
	                 "La fecha de publicación no es válida.");
	     }
	
	     if (datos.getCoda() == null) {
	
	         throw new IllegalArgumentException(
	                 "Debe seleccionar un área.");
	     }
	
	     if (datos.getCode() == null) {
	
	         throw new IllegalArgumentException(
	                 "Debe seleccionar una editorial.");
	     }
	
	     if (datos.getAutores() == null
	             || datos.getAutores().isEmpty()) {
	
	         throw new IllegalArgumentException(
	                 "Debe seleccionar al menos un autor.");
	     }
	
	     if (datos.getTipos() == null
	             || datos.getTipos().isEmpty()) {
	
	         throw new IllegalArgumentException(
	                 "Debe seleccionar al menos un tipo de texto.");
	     }
	
	     if (datos.getAutores().contains(null)) {
	
	         throw new IllegalArgumentException(
	                 "Existe un código de autor no válido.");
	     }
	
	     if (datos.getTipos().contains(null)) {
	
	         throw new IllegalArgumentException(
	                 "Existe un código de tipo no válido.");
	     }
	 }
	 
 	 // ==========================================
	 // VALIDAR TIPO SELECCIONADO
	 // ==========================================
	
	 private TipoE validarTipoSeleccionado(
	         TextoRequestDTO datos) {
	
	     // Permitir un solo tipo
	
	     if (datos.getTipos().size() != 1) {
	
	         throw new IllegalArgumentException(
	             "Debe seleccionar un solo tipo de texto."
	         );
	     }
	
	     Integer codtipo = datos.getTipos().get(0);
	
	     // Buscar tipo
	
	     TipoE tipo = tipoRepo.findById(codtipo)
	             .orElseThrow(() ->
	                 new IllegalArgumentException(
	                     "El tipo seleccionado no existe."
	                 )
	             );
	
	     // Verificar estado
	
	     if (!Objects.equals(tipo.getEstado(), 1)) {
	
	         throw new IllegalArgumentException(
	             "El tipo seleccionado está dado de baja."
	         );
	     }
	
	     return tipo;
	 }

	 // ==========================================
	 // VALIDAR TIPO Y DOCUMENTO PARA ADICIÓN
	 // ==========================================
	
	 private TipoE validarTipoDocumento(
	         TextoRequestDTO datos,
	         MultipartFile archivo) {
	
	     TipoE tipo = validarTipoSeleccionado(datos);
	
	     if (Objects.equals(tipo.getSw(), 1)) {
	
	         documentoService.validarDocumento(archivo);
	
	     } else if (archivo != null) {
	
	         throw new IllegalArgumentException(
	             "El tipo seleccionado no admite documentos digitales."
	         );
	     }
	
	     return tipo;
	 }
	 
	// ==========================================
	// VALIDAR DOCUMENTO EN MODIFICACIÓN
	// ==========================================

	private void validarDocumentoModificacion(
	        TextoE texto,
	        TipoE tipo,
	        MultipartFile archivo) {

	    // Tipo sin documento digital

	    if (!Objects.equals(tipo.getSw(), 1)) {

	        if (archivo != null) {

	            throw new IllegalArgumentException(
	                "El tipo seleccionado no admite documentos digitales."
	            );
	        }

	        return;
	    }

	    // Si se proporciona un nuevo documento

	    if (archivo != null) {

	        documentoService.validarDocumento(archivo);

	        return;
	    }

	    // Buscar documento existente

	    TipoTexId id = new TipoTexId(
	            texto.getCodt(),
	            tipo.getCodtipo()
	    );

	    TipoTexE relacion = tipoTexRepo.findById(id)
	            .orElse(null);

	    // Si no existe documento anterior,
	    // será obligatorio seleccionar uno nuevo

	    if (relacion == null
	            || relacion.getDocum() == null
	            || relacion.getDocum().isBlank()) {

		    	throw new IllegalArgumentException(
		    		    "Debe seleccionar un documento digital. (mensajeDelBACK)"
		    	);
	    }
	}
	 
    // ==========================================
    // ASIGNAR DATOS DEL TEXTO
    // ==========================================

    private void asignarDatos(
            TextoE texto,
            TextoRequestDTO datos) {

        AreaE area = areaRepo.findById(datos.getCoda())
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "El área seleccionada no existe."));

        EditorialE editorial = editorialRepo
                .findById(datos.getCode())
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "La editorial seleccionada no existe."));

        if (!Objects.equals(area.getEstado(), 1)) {
            throw new IllegalArgumentException(
                    "El área seleccionada está dada de baja.");
        }

        if (!Objects.equals(editorial.getEstado(), 1)) {
            throw new IllegalArgumentException(
                    "La editorial seleccionada está dada de baja.");
        }

        texto.setTitulo(datos.getTitulo().trim());
        texto.setResumen(limpiarTexto(datos.getResumen()));
        texto.setIsbn(limpiarTexto(datos.getIsbn()));
        texto.setEdicion(datos.getEdicion());
        texto.setFechapub(datos.getFechapub());
        texto.setArea(area);
        texto.setEditorial(editorial);
    }

    // ==========================================
    // GUARDAR RELACIÓN TEXTOS - AUTORES
    // ==========================================

    private void guardarAutores(
            TextoE texto,
            List<Integer> codigosAutores) {

        Set<Integer> seleccionados =
                new LinkedHashSet<>(codigosAutores);

        List<EscribenE> existentes =
                escribenRepo.findByTexto_Codt(texto.getCodt());

        Set<Integer> registrados = new LinkedHashSet<>();

        for (EscribenE relacion : existentes) {

            Integer codigo = relacion.getAutor().getCoda();

            if (!seleccionados.contains(codigo)) {

                escribenRepo.delete(relacion);

            } else {

                registrados.add(codigo);
            }
        }

        for (Integer coda : seleccionados) {

            AutorE autor = autorRepo.findById(coda)
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "Uno de los autores no existe."));

            if (!Objects.equals(autor.getEstado(), 1)) {
                throw new IllegalArgumentException(
                        "Uno de los autores está dado de baja.");
            }

            if (registrados.contains(coda)) {
                continue;
            }

            EscribenE relacion = new EscribenE();

            relacion.setId(
                    new EscribenId(coda, texto.getCodt()));

            relacion.setAutor(autor);
            relacion.setTexto(texto);

            escribenRepo.save(relacion);
        }
    }
	    
	 // ==========================================
	 // PREPARAR RETIRO DE DOCUMENTOS ANTERIORES
	 // ==========================================
	
	 private void prepararDocumentosModificacion(
	         TextoE texto,
	         TipoE nuevoTipo,
	         MultipartFile archivo) {
	
	     List<TipoTexE> existentes =
	             tipoTexRepo.findByTexto_Codt(
	                 texto.getCodt()
	             );
	
	     for (TipoTexE relacion : existentes) {
	
	         String documentoAnterior =
	                 relacion.getDocum();
	
	         if (documentoAnterior == null
	                 || documentoAnterior.isBlank()) {
	
	             continue;
	         }
	
	         boolean mismoTipo = Objects.equals(
	                 relacion.getTipo().getCodtipo(),
	                 nuevoTipo.getCodtipo()
	         );
	
	         boolean tipoDigital = Objects.equals(
	                 nuevoTipo.getSw(),
	                 1
	         );
	
	         // Retirar documento cuando cambia el tipo,
	         // deja de ser digital o se reemplaza el archivo
	
	         boolean retirarDocumento =
	                 !mismoTipo
	                 || !tipoDigital
	                 || archivo != null;
	
	         if (retirarDocumento) {
	
	             relacion.setDocum(null);
	
	             tipoTexRepo.save(relacion);
	
	             eliminarDocumentoDespuesCommit(
	                     documentoAnterior
	             );
	         }
	     }
	 }

    // ==========================================
    // GUARDAR RELACIÓN TEXTOS - TIPOS
    // ==========================================

    private void guardarTipos(
            TextoE texto,
            List<Integer> codigosTipos) {

        Set<Integer> seleccionados =
                new LinkedHashSet<>(codigosTipos);

        List<TipoTexE> existentes =
                tipoTexRepo.findByTexto_Codt(texto.getCodt());

        Set<Integer> registrados = new LinkedHashSet<>();

        for (TipoTexE relacion : existentes) {

            Integer codigo =
                    relacion.getTipo().getCodtipo();

            if (!seleccionados.contains(codigo)) {

                if (relacion.getDocum() != null
                        && !relacion.getDocum().isBlank()) {

                    throw new IllegalStateException(
                        "No se puede retirar un tipo con un "
                        + "documento digital asociado.");
                }

                tipoTexRepo.delete(relacion);

            } else {

                registrados.add(codigo);
            }
        }

        for (Integer codtipo : seleccionados) {

            TipoE tipo = tipoRepo.findById(codtipo)
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "Uno de los tipos no existe."));

            if (!Objects.equals(tipo.getEstado(), 1)) {
                throw new IllegalArgumentException(
                        "Uno de los tipos está dado de baja.");
            }

            if (registrados.contains(codtipo)) {
                continue;
            }

            TipoTexE relacion = new TipoTexE();

            relacion.setId(
                    new TipoTexId(texto.getCodt(), codtipo));

            relacion.setTexto(texto);
            relacion.setTipo(tipo);
            relacion.setDocum(null);

            tipoTexRepo.save(relacion);
        }
    }

	 // ==========================================
	 // GUARDAR DOCUMENTO DIGITAL DEL TEXTO
	 // ==========================================
	
	 private void guardarDocumentoTexto(
	         TextoE texto,
	         TipoE tipo,
	         MultipartFile archivo) {
	
	     // 1. Buscar relación TIPOTEX
	     TipoTexId id = new TipoTexId(
	             texto.getCodt(),
	             tipo.getCodtipo()
	     );
	
	     TipoTexE relacion = tipoTexRepo.findById(id)
	             .orElseThrow(() ->
	                 new IllegalStateException(
	                     "No se encontró la relación del tipo de texto."
	                 )
	             );
	
	     // 2. Guardar físicamente el documento
	     String nombreDocumento;
	
	     try {
	
	         nombreDocumento =
	                 documentoService.guardarDocumento(archivo);
	
	     } catch (IOException error) {
	
	         throw new IllegalStateException(
	             "No se pudo guardar el documento digital.",
	             error
	         );
	     }
	
	     // 3. Eliminar archivo si falla la transacción
	     TransactionSynchronizationManager
	         .registerSynchronization(
	             new TransactionSynchronization() {
	
	                 @Override
	                 public void afterCompletion(int estado) {
	
	                     if (estado == STATUS_ROLLED_BACK) {
	
	                         try {
	
	                             documentoService.eliminarDocumento(
	                                 nombreDocumento
	                             );
	
	                         } catch (IOException error) {
	
	                             System.err.println(
	                                 "No se pudo eliminar el documento: "
	                                 + nombreDocumento
	                             );
	                         }
	                     }
	                 }
	             }
	         );
	
	     // 4. Registrar nombre en TIPOTEX
	     relacion.setDocum(nombreDocumento);
	
	     tipoTexRepo.save(relacion);
	 }
	 
	// ==========================================
	// ELIMINAR DOCUMENTO DESPUÉS DEL COMMIT
	// ==========================================

	private void eliminarDocumentoDespuesCommit(
	        String nombreDocumento) {

	    if (nombreDocumento == null
	            || nombreDocumento.isBlank()) {

	        return;
	    }

	    TransactionSynchronizationManager
	        .registerSynchronization(

	            new TransactionSynchronization() {

	                @Override
	                public void afterCommit() {

	                    try {

	                        documentoService.eliminarDocumento(
	                            nombreDocumento
	                        );

	                    } catch (IOException error) {

	                        System.err.println(
	                            "No se pudo eliminar el documento anterior: "
	                            + nombreDocumento
	                        );
	                    }
	                }
	            }
	        );
	}
	 
    // ==========================================
    // CONVERTIR ENTIDAD A DTO
    // ==========================================

    private TextoResponseDTO convertirDTO(TextoE texto) {

        TextoResponseDTO dto = new TextoResponseDTO();

        dto.setCodt(texto.getCodt());
        dto.setTitulo(texto.getTitulo());
        dto.setResumen(texto.getResumen());
        dto.setIsbn(texto.getIsbn());
        dto.setEdicion(texto.getEdicion());
        dto.setFechapub(texto.getFechapub());
        dto.setEstado(texto.getEstado());

        dto.setCoda(texto.getArea().getCoda());
        dto.setArea(texto.getArea().getNombre());

        dto.setCode(texto.getEditorial().getCode());
        dto.setEditorial(texto.getEditorial().getNombre());

        List<TextoAutorDTO> autores = new ArrayList<>();

        for (EscribenE relacion :
                escribenRepo.findByTexto_Codt(texto.getCodt())) {

            AutorE autor = relacion.getAutor();

            autores.add(new TextoAutorDTO(
                    autor.getCoda(),
                    autor.getNombre(),
                    autor.getAp(),
                    autor.getAm()
            ));
        }

        dto.setAutores(autores);

        List<TextoTipoDTO> tipos = new ArrayList<>();

        for (TipoTexE relacion :
                tipoTexRepo.findByTexto_Codt(texto.getCodt())) {

            TipoE tipo = relacion.getTipo();

            tipos.add(new TextoTipoDTO(
                    tipo.getCodtipo(),
                    tipo.getNombre(),
                    tipo.getSw(),
                    relacion.getDocum()
            ));
        }

        dto.setTipos(tipos);

        return dto;
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private String limpiarTexto(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }

    private void validarLongitud(
            String valor,
            int maximo,
            String campo) {

        if (valor != null
                && valor.trim().length() > maximo) {

            throw new IllegalArgumentException(
                    "El campo " + campo
                    + " no puede superar los "
                    + maximo + " caracteres.");
        }
    }
}