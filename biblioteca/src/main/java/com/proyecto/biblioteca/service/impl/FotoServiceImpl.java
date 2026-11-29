
package com.proyecto.biblioteca.service.impl;

import com.proyecto.biblioteca.service.IFotoService;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@Service
public class FotoServiceImpl implements IFotoService {

    @Value("${biblioteca.fotos.directorio}")
    private String directorioFotos;

    @Override
    public String guardarFoto(
            MultipartFile archivo,
            Integer codper) throws IOException {

        // 1. Comprobar que exista una fotografía
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                "Debe seleccionar una fotografía."
            );
        }

        // Validar tamaño máximo de la fotografía
        if (archivo.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                "La fotografía no debe superar los 5 MB."
            );
        }
        
        // 2. Obtener la extensión del archivo
        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null) {
            throw new IllegalArgumentException(
                "Nombre de archivo inválido."
            );
        }

        String nombre = nombreOriginal.toLowerCase(Locale.ROOT);

        String extension;

        if (nombre.endsWith(".jpg")) {
            extension = ".jpg";
        } else if (nombre.endsWith(".jpeg")) {
            extension = ".jpeg";
        } else if (nombre.endsWith(".png")) {
            extension = ".png";
        } else {
            throw new IllegalArgumentException(
                "Solo se permiten formatos JPG, JPEG y PNG."
            );
        }

        // 3. Verificar que el contenido sea una imagen
        try (InputStream entrada = archivo.getInputStream()) {

            if (ImageIO.read(entrada) == null) {
                throw new IllegalArgumentException(
                    "El archivo no es una imagen válida."
                );
            }
        }

        // 4. Crear carpeta si no existe
        Path carpeta = Path.of(directorioFotos);
        Files.createDirectories(carpeta);

        // 5. Generar nombre único respetando VARCHAR(40)-----Nombre único para cada fotografía
        String identificador = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 20);

        String nombreNuevo = codper + "_"
                + identificador
                + extension;

        Path destino = carpeta.resolve(nombreNuevo);

        // 6. Guardar archivo físicamente----Guardar sin sobrescribir archivos anteriores
        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, destino);
        }
        // 7. Devolver la ruta para PostgreSQL
        return "misFotos/" + nombreNuevo;
    }

    @Override
    public void eliminarFoto(String rutaFoto)
            throws IOException {

        if (rutaFoto == null || rutaFoto.isBlank()) {
            return;
        }

        String nombreArchivo = Path.of(rutaFoto)
                .getFileName()
                .toString();

        Path carpeta = Path.of(directorioFotos)
                .toAbsolutePath()
                .normalize();

        Path archivo = carpeta.resolve(nombreArchivo)
                .normalize();

        if (!archivo.startsWith(carpeta)) {
            throw new IOException(
                "Ruta de fotografía no permitida."
            );
        }

        Files.deleteIfExists(archivo);
    }

    @Override
    public void validarFoto(MultipartFile archivo)
            throws IOException {

        // 1. Comprobar que exista una fotografía
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                "Debe seleccionar una fotografía."
            );
        }
        
        // Validar tamaño máximo de la fotografía
        if (archivo.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException(
                "La fotografía no debe superar los 5 MB."
            );
        }
        // 2. Validar la extensión
        String nombre = archivo.getOriginalFilename();

        if (nombre == null) {
            throw new IllegalArgumentException(
                "Nombre de archivo inválido."
            );
        }

        nombre = nombre.toLowerCase(Locale.ROOT);

        if (!nombre.endsWith(".jpg")
                && !nombre.endsWith(".jpeg")
                && !nombre.endsWith(".png")) {

            throw new IllegalArgumentException(
                    "Solo se permiten formatos JPG, JPEG y PNG."
            );
        }

        // 3. Comprobar que sea una imagen válida
        try (InputStream entrada = archivo.getInputStream()) {

            if (ImageIO.read(entrada) == null) {
                throw new IllegalArgumentException(
                    "El archivo no es una imagen válida."
                );
            }
        }
    }

}
