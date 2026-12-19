package com.proyecto.biblioteca.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.biblioteca.service.IDocumentoService;

@Service
public class DocumentoServiceImpl
        implements IDocumentoService {

    @Value("${biblioteca.documentos.directorio}")
    private String directorioDocumentos;

    private static final long TAMANIO_MAXIMO =
            50L * 1024 * 1024;

    // ==========================================
    // VALIDAR DOCUMENTO
    // ==========================================

    @Override
    public void validarDocumento(
            MultipartFile archivo) {

        // 1. Comprobar que exista un documento

        if (archivo == null) {
            throw new IllegalArgumentException(
                "Debe seleccionar un documento digital. (mensajeDelBACK)"
            );
        }

        // 2. Comprobar que el documento no esté vacío

        if (archivo.isEmpty()) {
            throw new IllegalArgumentException(
                "El documento no puede estar vacío. (mensajeDelBACK)"
            );
        }

        // 3. Validar tamaño máximo

        if (archivo.getSize() > TAMANIO_MAXIMO) {
            throw new IllegalArgumentException(
                "El documento no debe superar los 50 MB. (mensajeDelBACK)"
            );
        }

        // 4. Obtener el nombre del archivo

        String nombre = archivo.getOriginalFilename();

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "Nombre de documento inválido. (mensajeDelBACK)"
            );
        }

        nombre = nombre.toLowerCase(Locale.ROOT);

        // 5. Validar extensión

        if (!nombre.endsWith(".pdf")
                && !nombre.endsWith(".docx")
                && !nombre.endsWith(".txt")) {

            throw new IllegalArgumentException(
                "Solo se permiten documentos PDF, DOCX y TXT. (mensajeDelBACK)"
            );
        }
    }

    // ==========================================
    // GUARDAR DOCUMENTO
    // ==========================================

    @Override
    public String guardarDocumento(
            MultipartFile archivo) throws IOException {

        // 1. Validar documento

        validarDocumento(archivo);

        // 2. Obtener extensión

        String nombreOriginal =
                archivo.getOriginalFilename();

        String extension = nombreOriginal
                .substring(nombreOriginal.lastIndexOf("."))
                .toLowerCase(Locale.ROOT);

        // 3. Crear directorio si no existe

        Path carpeta = Path.of(directorioDocumentos)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(carpeta);

        // 4. Generar nombre único

        String nombreNuevo =
                UUID.randomUUID().toString()
                + extension;

        // 5. Guardar físicamente el documento

        Path destino = carpeta.resolve(nombreNuevo);

        try (InputStream entrada = archivo.getInputStream()) {

            Files.copy(entrada, destino);
        }

        // 6. Devolver nombre para TIPOTEX

        return nombreNuevo;
    }

    // ==========================================
    // ELIMINAR DOCUMENTO
    // ==========================================

    @Override
    public void eliminarDocumento(
            String nombreDocumento) throws IOException {

        if (nombreDocumento == null
                || nombreDocumento.isBlank()) {

            return;
        }

        Path carpeta = Path.of(directorioDocumentos)
                .toAbsolutePath()
                .normalize();

        Path archivo = carpeta
                .resolve(nombreDocumento)
                .normalize();

        if (!archivo.startsWith(carpeta)) {
            throw new IOException(
                "Ruta de documento no permitida. (mensajeDelBack)"
            );
        }

        //
        Files.deleteIfExists(archivo);
    }

    // ==========================================
    // B-20.1: OBTENER DOCUMENTO DIGITAL
    // ==========================================

    @Override
    public Resource obtenerDocumento(
            String nombreDocumento) throws IOException {

        if (nombreDocumento == null
                || nombreDocumento.isBlank()) {

            throw new IllegalArgumentException(
                "Documento digital no registrado. (mensajeDelBack)"
            );
        }

        String nombre =
                nombreDocumento.toLowerCase(Locale.ROOT);

        if (!nombre.endsWith(".pdf")
                && !nombre.endsWith(".docx")
                && !nombre.endsWith(".txt")) {

            throw new IllegalArgumentException(
                "Formato de documento no permitido. (mensajeDelBack)"
            );
        }

        Path carpeta = Path.of(directorioDocumentos)
                .toAbsolutePath()
                .normalize();

        Path archivo = carpeta
                .resolve(nombreDocumento)
                .normalize();

        if (!carpeta.equals(archivo.getParent())) {

            throw new IOException(
                "Ruta de documento no permitida."
            );
        }

        if (!Files.isRegularFile(archivo)
                || !Files.isReadable(archivo)) {

            throw new java.io.FileNotFoundException(
                "El documento digital no está disponible. (mensajeDelBack)"
            );
        }

        Path carpetaReal = carpeta.toRealPath();
        Path archivoReal = archivo.toRealPath();

        if (!carpetaReal.equals(archivoReal.getParent())) {

            throw new IOException(
                "Ruta de documento no permitida. (mensajeDelBack)"
            );
        }

        return new UrlResource(
                archivoReal.toUri()
        );
    }
}