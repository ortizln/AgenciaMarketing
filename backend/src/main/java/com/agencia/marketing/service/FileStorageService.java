package com.agencia.marketing.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path storageDir;

    public FileStorageService(@Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.storageDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageDir);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de archivos: " + this.storageDir, e);
        }
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("El archivo está vacío");
        }
        String original = file.getOriginalFilename() == null ? "archivo" : file.getOriginalFilename();
        String extension = "";
        int dotIndex = original.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = original.substring(dotIndex);
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + extension;
        Path target = this.storageDir.resolve(storedName).normalize();
        if (!target.startsWith(this.storageDir)) {
            throw new RuntimeException("Ruta de archivo inválida");
        }
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el archivo", e);
        }
        return storedName;
    }

    public Resource load(String storedName) {
        try {
            Path file = this.storageDir.resolve(storedName).normalize();
            if (!file.startsWith(this.storageDir)) {
                throw new RuntimeException("Ruta de archivo inválida");
            }
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("Archivo no encontrado");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Archivo no encontrado", e);
        }
    }

    public void delete(String storedName) {
        try {
            Path file = this.storageDir.resolve(storedName).normalize();
            if (file.startsWith(this.storageDir)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException e) {
            System.err.println("[FileStorage] No se pudo eliminar: " + e.getMessage());
        }
    }
}