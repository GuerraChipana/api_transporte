package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPSClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
// import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.UUID;
// import java.awt.image.BufferedImage;
// import javax.imageio.ImageIO;
import javax.net.ssl.X509TrustManager;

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

    private FTPSClient conectarFTP() throws IOException {
        // "false" indica que es explícito (standard)
        FTPSClient ftpClient = new FTPSClient(false);

        // CONFIGURACIÓN PARA IGNORAR CERTIFICADOS
        ftpClient.setTrustManager(new X509TrustManager() {
            public X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            public void checkClientTrusted(X509Certificate[] certs, String authType) {
            }

            public void checkServerTrusted(X509Certificate[] certs, String authType) {
            }
        });

        ftpClient.connect(server, port);
        boolean login = ftpClient.login(user, pass);

        if (!login) {
            ftpClient.disconnect();
            throw new IOException("No se pudo iniciar sesión en el servidor FTP.");
        }

        ftpClient.enterLocalPassiveMode();
        ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
        ftpClient.execPBSZ(0);
        ftpClient.execPROT("P");

        return ftpClient;
    }

    // --- 1. SUBIR / REEMPLAZAR ARCHIVO (Caso: Cambiar Moto Roja a Azul) ---
    /*
     * Si pasas un 'nombrePersonalizado' que ya existe (ej: la placa),
     * el FTP sobrescribirá el archivo anterior automáticamente.
     */
    public String subirArchivo(MultipartFile file, String subCarpeta, String nombrePersonalizado) {
        FTPSClient ftpClient = null;
        try {
            ftpClient = conectarFTP();
            verificarCrearDirectorio(ftpClient, subCarpeta);

            String extension = ".jpg";

            // Si mandas nombrePersonalizado usa ese, sino genera UUID
            String nombreFinal = (nombrePersonalizado != null && !nombrePersonalizado.isEmpty())
                    ? nombrePersonalizado + extension
                    : UUID.randomUUID().toString() + extension;

            String rutaRemota = subCarpeta + "/" + nombreFinal;

            try (InputStream inputStream = file.getInputStream()) {
                boolean done = ftpClient.storeFile(rutaRemota, inputStream);
                if (!done) {
                    throw new IOException("El servidor FTP rechazó el archivo.");
                }
            }

            return baseUrl + "/" + subCarpeta + "/" + nombreFinal;

        } catch (IOException e) {
            throw new RuntimeException("Error subiendo archivo FTP: " + e.getMessage());
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- 2. SUBIR BASE64 ---
    public String subirBase64(String base64String, String subCarpeta, String nombreArchivo) {
        FTPSClient ftpClient = null;
        try {
            String base64Limpio = limpiarBase64(base64String);
            String extension = obtenerExtensionDesdeBase64Header(base64String);
            byte[] imageBytes = Base64.getDecoder().decode(base64Limpio);

            ftpClient = conectarFTP();
            verificarCrearDirectorio(ftpClient, subCarpeta);

            String nombreFinal = nombreArchivo + extension;
            String rutaRemota = subCarpeta + "/" + nombreFinal;

            try (InputStream inputStream = new ByteArrayInputStream(imageBytes)) {
                boolean done = ftpClient.storeFile(rutaRemota, inputStream);
                if (!done) {
                    throw new IOException("El servidor FTP rechazó el archivo Base64.");
                }
            }

            return baseUrl + "/" + subCarpeta + "/" + nombreFinal;

        } catch (IOException e) {
            throw new RuntimeException("Error subiendo Base64 FTP: " + e.getMessage());
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- 3. RENOMBRAR ARCHIVO (Caso: Cambio de Placa) ---
    /*
     * Cambia el nombre del archivo en el servidor sin volver a subirlo.
     * nombreViejo: "vehiculo_ABC-123.jpg"
     * nombreNuevo: "vehiculo_XYZ-999.jpg"
     */
    public String renombrarArchivo(String subCarpeta, String nombreViejo, String nombreNuevo) {
        FTPSClient ftpClient = null;
        try {
            ftpClient = conectarFTP();

            // Aseguramos estar en la raíz o ruta base correcta
            // Nota: rename requiere rutas completas relativas o absolutas
            String rutaVieja = subCarpeta + "/" + nombreViejo;
            String rutaNueva = subCarpeta + "/" + nombreNuevo;

            // Verificar si el archivo viejo existe antes de intentar renombrar (opcional
            // pero recomendado)
            // ftpClient.listFiles(rutaVieja); ...

            boolean renombrado = ftpClient.rename(rutaVieja, rutaNueva);

            if (!renombrado) {
                // A veces falla si la carpeta no es exacta o el archivo no existe
                throw new IOException("No se pudo renombrar el archivo. Verifique que exista: " + nombreViejo);
            }

            // Retornamos la nueva URL
            return baseUrl + "/" + rutaNueva;

        } catch (IOException e) {
            throw new RuntimeException("Error renombrando archivo FTP: " + e.getMessage());
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- 4. ELIMINAR ARCHIVO (Para limpiezas) ---
    public void eliminarArchivo(String subCarpeta, String nombreArchivo) {
        FTPSClient ftpClient = null;
        try {
            ftpClient = conectarFTP();
            String rutaRemota = subCarpeta + "/" + nombreArchivo;

            boolean deleted = ftpClient.deleteFile(rutaRemota);
            if (!deleted) {
                // Podríamos lanzar error, o solo loguear que no existía
                System.out.println("Advertencia: No se pudo eliminar (o no existía) el archivo: " + rutaRemota);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error eliminando archivo FTP: " + e.getMessage());
        } finally {
            desconectar(ftpClient);
        }
    }

    // --- UTILITARIOS ---

    private void verificarCrearDirectorio(FTPSClient ftpClient, String ruta) throws IOException {
        boolean dirExiste = ftpClient.changeWorkingDirectory(ruta);
        if (!dirExiste) {
            boolean creado = ftpClient.makeDirectory(ruta);
            if (creado) {
                ftpClient.changeWorkingDirectory(ruta);
            } else {
                throw new IOException("No se pudo crear el directorio: " + ruta);
            }
        }
        ftpClient.changeWorkingDirectory("/");
    }

    private void desconectar(FTPSClient ftpClient) {
        if (ftpClient != null && ftpClient.isConnected()) {
            try {
                ftpClient.logout();
                ftpClient.disconnect();
            } catch (IOException ex) {
                // Ignorar
            }
        }
    }

    // private String obtenerExtension(String filename) {
    // if (filename != null && filename.lastIndexOf(".") > 0) {
    // return filename.substring(filename.lastIndexOf("."));
    // }
    // return ".jpg";
    // }

    private String limpiarBase64(String base64) {
        if (base64.contains(",")) {
            return base64.split(",")[1];
        }
        return base64;
    }

    private String obtenerExtensionDesdeBase64Header(String base64) {
        if (base64.startsWith("data:image/png"))
            return ".jpg";
        if (base64.startsWith("data:image/gif"))
            return ".jpg";
        return ".jpg";
    }

    // Helper extra: Extraer nombre de archivo desde una URL
    // Útil si en tu DB tienes "http://.../carpeta/foto.jpg" y solo quieres
    // "foto.jpg"
    public String obtenerNombreDesdeUrl(String url) {
        if (url == null || url.isEmpty())
            return null;
        return url.substring(url.lastIndexOf("/") + 1);
    }

    // private byte[] convertirAJpg(InputStream inputStream) throws IOException {
    // BufferedImage image = ImageIO.read(inputStream);

    // if (image == null) {
    // throw new IOException("El archivo no es una imagen válida");
    // }

    // ByteArrayOutputStream baos = new ByteArrayOutputStream();
    // ImageIO.write(image, "jpg", baos);

    // return baos.toByteArray();
    // }

}