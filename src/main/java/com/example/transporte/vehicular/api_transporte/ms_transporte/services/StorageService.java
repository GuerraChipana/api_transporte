package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.UUID;

@Service
public class StorageService {

    @Value("${ftp.server}")
    private String server;

    @Value("${ftp.port}")
    private int port;

    @Value("${ftp.user}")
    private String user;

    @Value("${ftp.pass}")
    private String pass;

    @Value("${ftp.base-url}")
    private String baseUrl;

    // --- LÓGICA DE CONEXIÓN ---

    private FTPClient conectarFTP() throws IOException {
        // Usamos FTPClient clásico para evitar problemas de certificados con cPanel
        FTPClient ftpClient = new FTPClient();
        
        // Agregar timeouts (10 segundos) para evitar que la conexión se quede colgada
        ftpClient.setConnectTimeout(10000);
        ftpClient.setDataTimeout(10000);

        // Conectar y loguear
        ftpClient.connect(server, port);
        boolean login = ftpClient.login(user, pass);

        if (!login) {
            ftpClient.disconnect();
            throw new IOException("No se pudo iniciar sesión en el servidor FTP. Verifica usuario y contraseña.");
        }

        // Modo pasivo es OBLIGATORIO en cPanel
        ftpClient.enterLocalPassiveMode();
        ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

        return ftpClient;
    }

    // --- 1. SUBIR / REEMPLAZAR ARCHIVO ---
    public String subirArchivo(MultipartFile file, String subCarpeta, String nombrePersonalizado) {
        FTPClient ftpClient = null;
        try {
            ftpClient = conectarFTP();
            verificarCrearDirectorio(ftpClient, subCarpeta);

            String extension = ".jpg";
            String nombreFinal = (nombrePersonalizado != null && !nombrePersonalizado.isEmpty())
                    ? nombrePersonalizado + extension
                    : UUID.randomUUID().toString() + extension;

            // Al verificarCrearDirectorio, ya nos quedamos dentro de la subcarpeta
            // Por lo tanto, solo pasamos el nombreFinal, no la ruta completa
            try (InputStream inputStream = file.getInputStream()) {
                boolean done = ftpClient.storeFile(nombreFinal, inputStream);
                if (!done) {
                    throw new IOException("El servidor FTP rechazó el archivo (posible problema de permisos).");
                }
            }

            return baseUrl + "/" + subCarpeta + "/" + nombreFinal;

        } catch (IOException e) {
            throw new RuntimeException("Error subiendo archivo FTP: " + e.getMessage(), e);
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- 2. SUBIR BASE64 ---
    public String subirBase64(String base64String, String subCarpeta, String nombreArchivo) {
        FTPClient ftpClient = null;
        try {
            String base64Limpio = limpiarBase64(base64String);
            String extension = obtenerExtensionDesdeBase64Header(base64String);
            byte[] imageBytes = Base64.getDecoder().decode(base64Limpio);

            ftpClient = conectarFTP();
            verificarCrearDirectorio(ftpClient, subCarpeta);

            String nombreFinal = nombreArchivo + extension;

            try (InputStream inputStream = new ByteArrayInputStream(imageBytes)) {
                boolean done = ftpClient.storeFile(nombreFinal, inputStream);
                if (!done) {
                    throw new IOException("El servidor FTP rechazó el archivo Base64.");
                }
            }

            return baseUrl + "/" + subCarpeta + "/" + nombreFinal;

        } catch (IOException e) {
            throw new RuntimeException("Error subiendo Base64 FTP: " + e.getMessage(), e);
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- 3. RENOMBRAR ARCHIVO ---
    public String renombrarArchivo(String subCarpeta, String nombreViejo, String nombreNuevo) {
        FTPClient ftpClient = null;
        try {
            ftpClient = conectarFTP();
            
            // Navegamos a la carpeta primero
            boolean dirExiste = ftpClient.changeWorkingDirectory(subCarpeta);
            if (!dirExiste) {
                 throw new IOException("La carpeta origen no existe: " + subCarpeta);
            }

            boolean renombrado = ftpClient.rename(nombreViejo, nombreNuevo);

            if (!renombrado) {
                throw new IOException("No se pudo renombrar el archivo. Verifique que exista: " + nombreViejo);
            }

            return baseUrl + "/" + subCarpeta + "/" + nombreNuevo;

        } catch (IOException e) {
            throw new RuntimeException("Error renombrando archivo FTP: " + e.getMessage(), e);
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- 4. ELIMINAR ARCHIVO ---
    public void eliminarArchivo(String subCarpeta, String nombreArchivo) {
        FTPClient ftpClient = null;
        try {
            ftpClient = conectarFTP();
            boolean dirExiste = ftpClient.changeWorkingDirectory(subCarpeta);
            if(dirExiste){
                boolean deleted = ftpClient.deleteFile(nombreArchivo);
                if (!deleted) {
                    System.out.println("Advertencia: No se pudo eliminar (o no existía) el archivo: " + nombreArchivo);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error eliminando archivo FTP: " + e.getMessage(), e);
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- UTILITARIOS ---

    private void verificarCrearDirectorio(FTPClient ftpClient, String ruta) throws IOException {
        // Intenta entrar a la ruta
        boolean dirExiste = ftpClient.changeWorkingDirectory(ruta);
        if (!dirExiste) {
            // Si no existe, la crea
            boolean creado = ftpClient.makeDirectory(ruta);
            if (creado) {
                // Entra a la ruta recién creada
                ftpClient.changeWorkingDirectory(ruta);
            } else {
                throw new IOException("No se pudo crear el directorio: " + ruta + " (Verifica permisos en cPanel)");
            }
        }
        // IMPORTANTE: Ya no volvemos a "/", nos quedamos dentro de la carpeta para subir el archivo directamente.
    }

    private void desconectar(FTPClient ftpClient) {
        if (ftpClient != null && ftpClient.isConnected()) {
            try {
                ftpClient.logout();
                ftpClient.disconnect();
            } catch (IOException ex) {
                // Ignorar
            }
        }
    }

    private String limpiarBase64(String base64) {
        if (base64.contains(",")) {
            return base64.split(",")[1];
        }
        return base64;
    }

    private String obtenerExtensionDesdeBase64Header(String base64) {
        if (base64.startsWith("data:image/png")) return ".jpg";
        if (base64.startsWith("data:image/gif")) return ".jpg";
        return ".jpg";
    }

    public String obtenerNombreDesdeUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        return url.substring(url.lastIndexOf("/") + 1);
    }
}