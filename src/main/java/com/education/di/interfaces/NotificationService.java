package com.education.di.interfaces;

/**
 * Interfaz NotificationService
 * 
 * Define el contrato para enviar notificaciones a los clientes (emails, SMS, etc.).
 * 
 * IMPORTANCIA DE ESTA INTERFAZ EN EL CONTEXTO DE DI:
 * =====================================================
 * 
 * 1. SEPARACIÓN DE INTERESES (Separation of Concerns):
 *    OrderProcessor se encarga de procesar pedidos, NO de enviar emails.
 *    Esta interfaz encapsula toda la lógica de notificación, manteniendo
 *   (OrderProcessor) enfocado en su responsabilidad principal.
 * 
 * 2. FLEXIBILIDAD DE IMPLEMENTACIÓN:
 *    Podemos cambiar cómo enviamos notificaciones sin tocar OrderProcessor:
 *    - EmailNotificationService (implementación actual)
 *    - SMSNotificationService
 *    - WhatsAppNotificationService
 *    - InAppNotificationService
 *    - SlackNotificationService
 *    - CompositeNotificationService (varios canales a la vez)
 * 
 * 3. AÍSLAMIENTO DE SISTEMAS EXTERNOS:
 *    Las implementaciones pueden lidiar con APIs complejas de correo,
 *    configuraciones de SMTP, autenticación, etc., sin contaminar
 *    la lógica de negocio con estos detalles técnicos.
 * 
 * 4. FACILITA TESTING:
 *    En tests unitarios no queremos enviar emails reales. Con esta interfaz,
 *    podemos mockear el servicio y verificar que se llamó sin enviar nada.
 * 
 * EJEMPLO DE PROBLEMA QUE RESUELVE:
 * ===================================
 * SIN DI:
 * ```java
 * public class OrderProcessor {
 *     public void processOrder(Order order) {
 *         // ... lógica de pedido ...
 *         EmailSender sender = new EmailSender();
 *         sender.configureSMTP("smtp.gmail.com", 587, "user", "pass");
 *         sender.sendEmail(order.getEmail(), "Pedido confirmado", mensaje);
 *     }
 * }
 * ```
 * 
 * CON DI (Nuestra solución):
 * ```java
 * public class OrderProcessor {
 *     private final NotificationService notificationService;
 *     
 *     public OrderProcessor(NotificationService notificationService) {
 *         this.notificationService = notificationService;
 *     }
 *     
 *     public void processOrder(Order order) {
 *         // ... lógica de pedido ...
 *         notificationService.notifyCustomer(order);
 *     }
 * }
 * ```
 * 
 * Nota la diferencia: OrderProcessor no sabe nada de SMTP ni emails.
 */
public interface NotificationService {
    
    /**
     * Envía una notificación al cliente sobre el estado de su pedido.
     * 
     * @param recipient Dirección de destino (email, teléfono, etc.)
     * @param subject   Asunto o título de la notificación
     * @param message   Contenido del mensaje a enviar
     * 
     * IMPORTANTE: Esta interfaz es genérica deliberadamente.
     * No especifica "email" porque podríamos cambiar a SMS mañana.
     * Los parámetros son abstractos (recipient, subject, message)
     * para permitir esta flexibilidad.
     * 
     * NOTA PARA ALUMNOS: Observe cómo el método describe QUÉ hace
     * (notificar al cliente) pero no CÓMO lo hace (enviar email).
     * Esta es la esencia de la abstracción.
     */
    void notifyCustomer(String recipient, String subject, String message);
    
    /**
     * Envía una notificación de error o excepción a un administrador.
     * 
     * @param errorDetails Detalles del error o excepción ocurrida
     * 
     * NOTA PARA ALUMNOS: Este método demuestra que una interfaz
     * puede tener múltiples operaciones relacionadas. Sin embargo,
     * si crece demasiado, deberíamos considerarla aplicar Interface
     * Segregation Principle (ISP) y dividirla en interfaces más pequeñas.
     */
    void notifyAdmin(String errorDetails);
}