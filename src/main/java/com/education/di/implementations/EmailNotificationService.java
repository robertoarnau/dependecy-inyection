package com.education.di.implementations;

import com.education.di.interfaces.NotificationService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Implementación concreta de NotificationService que envía emails.
 * 
 * PROPÓSITO DE ESTA CLASE:
 * ========================
 * Esta clase representa UNA forma posible de enviar notificaciones (emails).
 * En el mundo real, se conectaría a un servidor SMTP (Simple Mail Transfer Protocol)
 * usando APIs como JavaMail, Spring Mail, SendGrid, AWS SES, etc.
 * 
 * RELACIÓN CON EL PATRÓN DE INYECCIÓN DE DEPENDENCIAS:
 * =====================================================
 * 
 * 1. IMPLEMENTACIÓN DE INTERFAZ:
 *    Esta clase IMPLEMENTA NotificationService.订单处理器 (OrderProcessor)
 *    depende de la interfaz, no de esta implementación específica.
 * 
 * 2. INTERCAMBIABILIDAD:
 *    Si mañana queremos cambiar a SMS en lugar de email, creamos
 *    SMSNotificationService y cambiamos solo UNA línea en MainApp.java:
 *    Solo cambiamos cómo ensamblamos las dependencias.
 * 
 * 3. ENCAPSULAMIENTO DE COMPLEJIDAD:
 *    Aquí es donde manejamos toda la complejidad de enviar emails:
 *    - Configuración de servidor SMTP
 *    - Autenticación
 *    - Manejo de attachments
 *    - Reintentos en caso de fallo
 *    - Formato HTML vs texto plano
 *    - Encoding de caracteres
 * 
 *    OrderProcessor no necesita saber NADA de esto. Solo llama a notifyCustomer().
 * 
 * 4. TESTABILITY:
 *    Como NotificationService es una interfaz, en los tests unitarios
 *    de OrderProcessor usaremos un MOCK de NotificationService, NO esta
 *    implementación real. Así podemos probar OrderProcessor sin enviar
 *    emails reales.
 * 
 * VERSIÓN SIMULADA PARA PROPÓSITOS EDUCATIVOS:
 * =============================================
 * Esta implementación SIMULA enviar emails imprimiendo en consola.
 * En una implementación real, usaríamos JavaMail API o similar:
 * 
 * ```java
 * Session session = Session.getInstance(smtpProperties);
 * Message message = new MimeMessage(session);
 * message.setRecipients(Message.RecipientType.TO, 
 *      InternetAddress.parse(recipient));
 * message.setSubject(subject);
 * message.setText(message);
 * Transport.send(message);
 * ```
 */
public class EmailNotificationService implements NotificationService {
    
    private final String smtpServer;
    private final int smtpPort;
    private int emailsSent = 0; // Contador para demostración
    
    /**
     * Constructor que configura el servicio de email.
     * 
     * NOTA PARA ALUMNOS: Observe que estos parámetros de configuración
     * (smtpServer, smtpPort) se pasan al constructor. Esto es otro ejemplo
     * de Dependency Injection: inyectamos dependencias de configuración.
     * 
     * EN PRODUCCIÓN, estos valores vendrían de:
     * - Archivos de configuración (application.properties, YAML)
     * - Variables de entorno
     * - Sistema de configuración centralizado
     * 
     * NO deberían estar harcodeados en el código (hardcoding antipattern).
     * 
     * @param smtpServer Dirección del servidor SMTP
     * @param smtpPort   Puerto del servidor SMTP
     */
    public EmailNotificationService(String smtpServer, int smtpPort) {
        this.smtpServer = smtpServer;
        this.smtpPort = smtpPort;
        
        System.out.println("📧 [EmailNotificationService] Inicializado con servidor: " 
                         + smtpServer + ":" + smtpPort);
    }
    
    /**
     * Constructor por defecto (para propósitos educativos simples).
     * 
     * NOTA PARA ALUMNOS: En una aplicación real, siempre usaríamos
     * el constructor anterior con inyección de configuración.
     * Este constructor simplificado es solo para que el código sea
     * más fácil de entender para estudiantes principiantes.
     */
    public EmailNotificationService() {
        this("smtp.gmail.com", 587);
        System.out.println("ℹ️  Configuración por defecto usada (no recomendado para producción)");
    }
    
    /**
     * Envía una notificación por email al cliente.
     * 
     * IMPLEMENTACIÓN SIMULADA:
     * - Imprime en consola simulando el envío
     * - Incrementa un contador de emails enviados
     * - Registra timestamp para demostración
     * 
     * NOTA PARA ALUMNOS: En una implementación real:
     * 1. Validarían el formato del email (regex validation)
     * 2. Formatearían el mensaje como HTML si fuera necesario
     * 3. Manejarían encoding UTF-8
     * 4. Implementarían reintentos (retry pattern)
     * 5. Manejarían excepciones de red
     * 6. Loggearían el envío para auditoría
     * 
     * @param recipient Dirección de email del destinatario
     * @param subject   Asunto del email
     * @param message   Cuerpo del mensaje
     */
    @Override
    public void notifyCustomer(String recipient, String subject, String message) {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        System.out.println("\n📬 [SIMULACIÓN DE EMAIL ENVIADO]");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("🕐 Timestamp: " + timestamp);
        System.out.println("📧 Para:      " + recipient);
        System.out.println("📋 Asunto:    " + subject);
        System.out.println("📄 Servidor:  " + smtpServer + ":" + smtpPort);
        System.out.println("───────────────────────────────────────────");
        System.out.println(message);
        System.out.println("═══════════════════════════════════════════\n");
        
        // Incrementamos el contador
        emailsSent++;
        System.out.println("✅ Email #" + emailsSent + " enviado exitosamente\n");
    }
    
    /**
     * Envía una notificación de error a un administrador por email.
     * 
     * IMPLEMENTACIÓN SIMULADA:
     * Simula el envío de un email de alerta cuando ocurre un error
     * en el sistema. Este tipo de notificaciones son críticas para
     * monitoreo y mantenimiento de aplicaciones.
     * 
     * NOTA PARA ALUMNOS: En producción, estas notificaciones incluirían:
     * - Stack trace del error
     * - Información de contexto (request ID, usuario, etc.)
     * - Severidad del error
     * - Posiblemente enviarían a múltiples destinatarios (admin team)
     * - Podrían integrarse con sistemas de monitoreo (Sentry, Datadog)
     * 
     * @param errorDetails Detalles del error ocurrido
     */
    @Override
    public void notifyAdmin(String errorDetails) {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        String adminEmail = "admin@company.com";
        String subject = "🚨 ALERTA: Error en el Sistema de Pedidos";
        
        String message = String.format(
            "Se ha producido un error en el sistema.\n\n" +
            "Timestamp: %s\n" +
            "Detalles del error:\n%s\n\n" +
            "---\n" +
            "Por favor investigue este problema.",
            timestamp, errorDetails
        );
        
        System.out.println("\n🚨 [ALERTA DE ERROR ENVIADA A ADMIN]");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("🕐 Timestamp: " + timestamp);
        System.out.println("📧 Para:      " + adminEmail);
        System.out.println("📋 Asunto:    " + subject);
        System.out.println("───────────────────────────────────────────");
        System.out.println(message);
        System.out.println("═══════════════════════════════════════════\n");
    }
    
    /**
     * Método auxiliar para obtener el número de emails enviados.
     * Útil para demostración y logging.
     */
    public int getEmailsSentCount() {
        return emailsSent;
    }
}