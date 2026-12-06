package com.example.transporte.vehicular.api_transporte.auth.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class CorreoService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String remitente;

    // En segundo plano: la respuesta no tarda más cuando el correo sí está
    // registrado.
    public void enviarCodigo(String destino, String codigo) {
        CompletableFuture.runAsync(() -> enviar(destino, codigo))
                .exceptionally(e -> {
                    log.error("No se pudo enviar el correo de recuperación", e);
                    return null;
                });
    }

    private void enviar(String destino, String codigo) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");
            helper.setFrom(remitente, "Transporte TAI");
            helper.setTo(destino);
            helper.setSubject("Código para restablecer tu contraseña - Transporte TAI");

            String textoPlano = "Tu código es: " + codigo
                    + "\n\nVence en 10 minutos. Si no lo pediste, ignora este correo.";
            helper.setText(textoPlano, PLANTILLA.replace("{{codigo}}", codigo));

            mailSender.send(mensaje);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException("No se pudo preparar el correo", e);
        }
    }

    // Tablas y estilos en línea: es lo que respetan Gmail y Outlook.
    private static final String PLANTILLA = """
            <!DOCTYPE html>
            <html lang="es">
            <head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"></head>
            <body style="margin:0;padding:0;background-color:#f3f6fb;font-family:'Segoe UI',Helvetica,Arial,sans-serif;">
              <div style="display:none;max-height:0;overflow:hidden;">Tu código de recuperación vence en 10 minutos.</div>
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color:#f3f6fb;">
                <tr><td align="center" style="padding:32px 16px;">
                  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="max-width:480px;background-color:#ffffff;border:1px solid #e2e8f0;border-radius:16px;overflow:hidden;">
                    <tr><td align="center" style="background-color:#07152f;padding:28px 24px;">
                      <p style="margin:0;color:#93c5fd;font-size:11px;letter-spacing:2px;">MUNICIPALIDAD DISTRITAL TÚPAC AMARU INCA</p>
                      <p style="margin:8px 0 0;color:#ffffff;font-size:20px;font-weight:700;">Sistema de Transporte</p>
                    </td></tr>
                    <tr><td style="height:4px;background-color:#facc15;font-size:0;line-height:0;">&nbsp;</td></tr>
                    <tr><td align="center" style="padding:36px 32px 12px;">
                      <h1 style="margin:0 0 12px;color:#0f172a;font-size:22px;">Restablece tu contraseña</h1>
                      <p style="margin:0;color:#475569;font-size:15px;line-height:23px;">Recibimos una solicitud para cambiar la contraseña de tu cuenta. Ingresa este código en el sistema:</p>
                    </td></tr>
                    <tr><td align="center" style="padding:16px 32px;">
                      <div style="background-color:#eff6ff;border:1px solid #bfdbfe;border-radius:12px;padding:20px 8px;color:#1d4ed8;font-family:'Courier New',monospace;font-size:36px;font-weight:700;letter-spacing:10px;">{{codigo}}</div>
                      <p style="margin:14px 0 0;color:#64748b;font-size:13px;">Vence en <strong>10 minutos</strong>.</p>
                    </td></tr>
                    <tr><td style="padding:12px 32px 32px;">
                      <div style="border-top:1px solid #e2e8f0;padding-top:20px;color:#64748b;font-size:13px;line-height:20px;">
                        Si no solicitaste este cambio, ignora este correo: tu contraseña seguirá igual. No compartas este código con nadie.
                      </div>
                    </td></tr>
                  </table>
                  <p style="margin:20px 0 0;color:#94a3b8;font-size:12px;">Este es un mensaje automático, por favor no respondas.</p>
                </td></tr>
              </table>
            </body>
            </html>
            """;
}