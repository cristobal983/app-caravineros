package cl.esfocar.comunicados.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/verificacion")
@CrossOrigin(origins = "*")
public class VerificacionController {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String remitente;

    @PostMapping("/enviar")
    public ResponseEntity<Map<String, String>> enviarCodigo(@RequestBody Map<String, String> body) {
        String correo = body.getOrDefault("correo", "").trim();
        String nombre = body.getOrDefault("nombre", "Usuario ESFOCAR").trim();
        String rol = body.getOrDefault("rol", "Alumno").trim();
        String codigo = body.getOrDefault("codigo", "").trim();

        if (correo.isBlank() || codigo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("estado", "error", "mensaje", "Correo y codigo requeridos"));
        }

        if (mailSender != null && !remitente.isBlank()) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(remitente);
                msg.setTo(correo);
                msg.setSubject("ESFOCAR - Codigo verificador de acceso (" + rol + ")");
                msg.setText(
                    "Hola " + nombre + ",\n\n" +
                    "Carabineros / ESFOCAR ha generado tu codigo verificador para completar el registro como " + rol + ":\n\n" +
                    "Codigo verificador: " + codigo + "\n\n" +
                    "Ingresa este numero en la aplicacion para activar tu cuenta."
                );
                mailSender.send(msg);
                return ResponseEntity.ok(Map.of(
                    "estado", "enviado_gmail",
                    "mensaje", "Codigo enviado al correo Google " + correo
                ));
            } catch (Exception e) {
                return ResponseEntity.ok(Map.of(
                    "estado", "respaldo_local",
                    "mensaje", "SMTP no disponible (" + e.getMessage() + "), usar notificacion local"
                ));
            }
        }

        return ResponseEntity.ok(Map.of(
            "estado", "respaldo_local",
            "mensaje", "Servicio listo (sin SMTP configurado en Render)"
        ));
    }
}
