package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

@Service
public class StorageService {

    private static final Logger log = LoggerFactory.getLogger(StorageService.class);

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

    // --- LOGICA DE CONEXION ---

    private FTPClient conectarFTP() throws IOException {
        FTPClient ftpClient = new FTPClient();
        ftpClient.setConnectTimeout(10000);
        ftpClient.setDataTimeout(Duration.ofMillis(10000));
        ftpClient.connect(server, port);
        boolean login = ftpClient.login(user, pass);
        if (!login) {
            ftpClient.disconnect();
            throw new IOException("No se pudo iniciar sesion en el servidor FTP. Verifica usuario y contrasena.");
        }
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
            try (InputStream inputStream = file.getInputStream()) {
                boolean done = ftpClient.storeFile(nombreFinal, inputStream);
                if (!done) {
                    throw new IOException("El servidor FTP rechazo el archivo (posible problema de permisos).");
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
                    throw new IOException("El servidor FTP rechazo el archivo Base64.");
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
            if (dirExiste) {
                boolean deleted = ftpClient.deleteFile(nombreArchivo);
                if (!deleted) {
                    log.warn("No se pudo eliminar (o no existia) el archivo FTP: {}/{}", subCarpeta, nombreArchivo);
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
        boolean dirExiste = ftpClient.changeWorkingDirectory(ruta);
        if (!dirExiste) {
            boolean creado = ftpClient.makeDirectory(ruta);
            if (creado) {
                ftpClient.changeWorkingDirectory(ruta);
            } else {
                throw new IOException("No se pudo crear el directorio: " + ruta + " (Verifica permisos en cPanel)");
            }
        }
    }

    private void desconectar(FTPClient ftpClient) {
        if (ftpClient != null && ftpClient.isConnected()) {
            try {
                ftpClient.logout();
                ftpClient.disconnect();
            } catch (IOException ex) {
                // Ignorar errores al desconectar
            }
        }
    }

    private String limpiarBase64(String base64) {
        if (base64.contains(",")) {
            return base64.split(",")[1];
        }
        return base64;
    }

    /**
     * Obtiene la extension correcta segun el tipo MIME del encabezado base64.
     * FIX: Antes, PNG y GIF se guardaban con extension .jpg (bug que corrompía archivos).
     */
    private String obtenerExtensionDesdeBase64Header(String base64) {
        if (base64.startsWith("data:image/png")) return ".png";
        if (base64.startsWith("data:image/gif")) return ".gif";
        if (base64.startsWith("data:image/webp")) return ".webp";
        return ".jpg";
    }

    public String obtenerNombreDesdeUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        return url.substring(url.lastIndexOf("/") + 1);
    }
}
