package com.education.di.services;

import com.education.di.interfaces.InventoryService;
import com.education.di.interfaces.NotificationService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * OrderProcessor - Procesador de Pedidos
 * 
 * Esta es LA CLASE CENTRAL del ejercicio de Dependency Injection.
 * Aquí es donde se aplica el patrón de Inyección de Dependencias
 * de la manera más robusta: CONSTRUCTOR INJECTION.
 * 
 * PROPÓSITO:
 * =========
 * OrderProcessor es la clase de negocio que coordina el proceso
 * de pedidos. Necesita:
 * 1. Verificar stock (via InventoryService)
 * 2. Procesar el pedido (lógica propia)
 * 3. Notificar al cliente (via NotificationService)
 * 
 * PATRÓN DE INYECCIÓN DE DEPENDENCIAS APLICADO:
 * ===============================================
 * 
 * ❌ SIN Dependency Injection (MAL):
 * ```java
 * public class OrderProcessor {
 *     private InventoryService inventoryService;
 *     private NotificationService notificationService;
 *     
 *     public OrderProcessor() {
 *         this.inventoryService = new DatabaseInventoryService();
 *         this.notificationService = new EmailNotificationService();
 *     }
 * }
 * ```
 * 
 * PROBLEMAS del enfoque SIN DI:
 * 1. ACOPLAMIENTO ESTRECHO: OrderProcessor está amarrado a implementaciones específicas
 * 2. DIFÍCIL DE TESTEAR: No podemos cambiar las dependencias por mocks en los tests
 * 3. NO CUMPLE DIP: Depende de implementaciones concretas, no de abstracciones
 * 4. NO FLEXIBLE: Cambiar una implementación requiere modificar OrderProcessor
 * 
 * ✅ CON Constructor Injection (NUESTRA SOLUCIÓN):
 * ```java
 * public class OrderProcessor {
 *     private final InventoryService inventoryService;
 *     private final NotificationService notificationService;
 *     
 *     public OrderProcessor(InventoryService inventoryService,
 *                           NotificationService notificationService) {
 *         this.inventoryService = inventoryService;
 *         this.notificationService = notificationService;
 *     }
 * }
 * ```
 * 
 * VENTAJAS de este enfoque (CONSTRUCTOR INJECTION):
 * =================================================
 * 
 * 1. INMUTABILIDAD:
 *    - Los campos (inventoryService, notificationService) son final
 *    - Siempre están inicializados despues del constructor
 *    - No pueden cambiarse después de la creación (thread-safe)
 * 
 * 2. DEPENDENCIAS OBLIGATORIAS CLARAMENTE EXPRESADAS:
 *    - Para crear un OrderProcessor, DEBES pasar las dependencias
 *    - El constructor expresa claramente las dependencias requeridas
 *    - No hay posibilidad de "olvidarse" de inicializar una dependencia
 * 
 * 3. FÁCIL TESTABILITY:
 *    - En tests unitarios, inyectamos mocks en el constructor
 *    - No necesitamos configuración compleja, pasar objetos es suficiente
 *    - Podemos controlar el comportamiento de las dependencias
 * 
 * 4. CUMPLIMIENTO DE DIP (Dependency Inversion Principle):
 *    - OrderProcessor depende de INTERFACES (abstracciones)
 *    - NO depende de implementaciones concretas
 *    - Las implementaciones dependen de las mismas interfaces
 * 
 * 5. CUMPLIMIENTO DE SRP (Single Responsibility Principle):
 *    - OrderProcessor SOLO procesa pedidos
 *    - NO sabe cómo verificar stock (InventoryService se encarga)
 *    - NO sabe cómo enviar emails (NotificationService se encarga)
 * 
 * 6. ENSAMBLAJE DEPENDIENTE DEL CONTEXTO:
 *    - OrderProcessor no decide qué implementaciones usar
 *    - El código que crea OrderProcessor decide (MainApp, framework DI)
 *    - Esto es "PURE DI" o "MANUAL WIRING" cuando lo hacemos manualmente
 *    - Frameworks como Spring, Guice hacen esto automáticamente
 */
public class OrderProcessor {
    
    /**
     * Dependencia: Servicio de Inventario
     * 
     * NOTA PARA ALUMNOS: Observe que:
     * - El tipo es la INTERFAZ InventoryService, NO una implementación concreta
     * - Es final => solo se asigna en el constructor, nunca cambia (inmutable)
     * - Se inyecta por constructor (Constructor Injection)
     * 
     * ¿POR QUÉ LA INTERFAZ Y NO LA IMPLEMENTACIÓN?
     * Permite polimorfismo y desacoplamiento. OrderProcessor puede funcionar
     * con DatabaseInventoryService, FileInventoryService, CloudInventoryService,
     * o cualquier Mock en tests, sin cambiar SU código.
     */
    private final InventoryService inventoryService;
    
    /**
     * Dependencia: Servicio de Notificaciones
     * 
     * NOTA PARA ALUMNOS: Igual que inventoryService:
     * - Tipo es la INTERFAZ NotificationService
     * - Es final (inmutable)
     * - Se inyecta por constructor
     * 
     * ¿POR QUÉ SEPARAR ESTAS DOS DEPENDENCIAS?
     * Principio de Segregación de Interfaces y Responsabilidad Única.
     * OrderProcessor necesita servicios diferentes para tareas diferentes.
     * No tiene sentido tener una sola interfaz gigante que haga todo.
     */
    private final NotificationService notificationService;
    
    // Contador de pedidos procesados (para demostración)
    private int ordersProcessed = 0;
    
    /**
     * CONSTRUCTOR - AQUÍ ESTÁ LA MAGIA DE LA INYECCIÓN DE DEPENDENCIAS
     * 
     * Constructor Injection: Inyectamos las dependencias que OrderProcessor
     * necesita para funcionar. El código que crea OrderProcessor es responsable
     * de proporcionar las implementaciones específicas.
     * 
     * ¿QUÉ HACE EL CONSTRUCTOR?
     * 1. Recibe las dependencias como parámetros
     * 2. Las asigna a campos finales (inmutables)
     * 3. Valida que no sean null (defensive programming)
     * 
     * ¿QUIÉN PROPORCIONA LAS IMPLEMENTACIONES?
     * ¡NO OrderProcessor! Eso sería violar DIP.
     * El código que crea OrderProcessor decide qué implementaciones usar:
     * - MainApp.java para producción (con implementaciones reales)
     * - OrderProcessorTest para tests (con mocks de Mockito)
     * 
     * @param inventoryService    Implementación concreta del servicio de inventario
     * @param notificationService Implementación concreta del servicio de notificaciones
     * 
     * NOTA PARA ALUMNOS: Observe que los parámetros son INTERFACES.
     * Esto permite que cualquier clase que implemente estas interfaces
     * pueda ser inyectada aquí. ¡Esto es polimorfismo en acción!
     */
    public OrderProcessor(InventoryService inventoryService,
                          NotificationService notificationService) {
        // Validación defensiva: evitamos NullPointerException
        if (inventoryService == null) {
            throw new IllegalArgumentException("InventoryService no puede ser null");
        }
        if (notificationService == null) {
            throw new IllegalArgumentException("NotificationService no puede ser null");
        }
        
        // Asignamos las dependencias inyectadas
        // Una vez asignadas, no pueden modificarse (son final)
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
        
        System.out.println("✅ [OrderProcessor] Inicializado con dependencias inyectadas");
    }
    
    /**
     * Procesa un pedido completo.
     * 
     * Esta es la LÓGICA DE NEGOCIO principal de OrderProcessor.
     * Coordina las dependencias para completar el procesamiento del pedido.
     * 
     * FLUJO DE PROCESAMIENTO:
     * 1. Verificar si hay stock suficiente (usando InventoryService)
     * 2. Si hay stock: reservar el stock y procesar el pedido
     * 3. Notificar al cliente sobre el resultado (usando NotificationService)
     * 
     * IMPORTANTE: OrderProcessor DELEGA las tareas especializadas
     * a sus dependencias. No sabe CÓMO se verifican stock ni se envían emails.
     * Solo SABE QUÉ método llamar y CUÁNDO.
     * 
     * @param productId      ID del producto solicitado
     * @param quantity       Cantidad solicitada
     * @param customerEmail  Email del cliente para notificación
     * @return true si el pedido fue procesado exitosamente, false en caso contrario
     * 
     * NOTA PARA ALUMNOS: Este método demuestra cómo las dependencias
     * se usan de forma ORQUESTADA. OrderProcessor es el "director"
     * que coordina las acciones, pero las ejecutan las dependencias.
     */
    public boolean processOrder(String productId, int quantity, String customerEmail) {
        String orderId = generateOrderId();
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🛒 PROCESANDO PEDIDO #" + orderId);
        System.out.println("   Producto: " + productId);
        System.out.println("   Cantidad: " + quantity);
        System.out.println("   Cliente:  " + customerEmail);
        System.out.println("   Hora:     " + timestamp);
        System.out.println("=".repeat(60));
        
        try {
            // PASO 1: Verificar disponibilidad de stock
            // DELEGAMOS esta responsabilidad a InventoryService
            // OrderProcessor NO sabe cómo se consulta el inventario
            boolean hasStock = inventoryService.checkStock(productId, quantity);
            
            if (!hasStock) {
                // Stock insuficiente: notificamos al cliente
                String message = buildOutOfStockMessage(productId, quantity, orderId);
                notificationService.notifyCustomer(
                    customerEmail,
                    "❌ Pedido #" + orderId + " - Stock Insuficiente",
                    message
                );
                
                System.out.println("❌ Pedido #" + orderId + " RECHAZADO: Stock insuficiente");
                return false;
            }
            
            // PASO 2: Procesar el pedido (lógica propia de OrderProcessor)
            System.out.println("✅ Stock disponible, procediendo a procesar el pedido...");
            
            // PASO 3: Reservar el stock
            // DELEGAMOS esta responsabilidad a InventoryService
            inventoryService.reserveStock(productId, quantity);
            
            // PASO 4: Notificar al cliente que el pedido fue exitoso
            String successMessage = buildSuccessMessage(productId, quantity, orderId);
            notificationService.notifyCustomer(
                customerEmail,
                "✅ Pedido #" + orderId + " - Confirmado",
                successMessage
            );
            
            // Incrementamos el contador de pedidos procesados
            ordersProcessed++;
            
            System.out.println("✅ Pedido #" + orderId + " PROCESADO EXITOSAMENTE");
            System.out.println("📊 Total de pedidos procesados: " + ordersProcessed);
            
            return true;
            
        } catch (Exception e) {
            // Manejo de errores: notificar al administrador
            String errorMsg = "Error procesando pedido #" + orderId + ": " + e.getMessage();
            System.err.println("❌ " + errorMsg);
            
            // Notificamos al equipo de soporte/administración
            // DELEGAMOS esta responsabilidad a NotificationService
            notificationService.notifyAdmin(errorMsg);
            
            return false;
        }
    }
    
    /**
     * Genera un ID único para el pedido.
     * 
     * NOTA PARA ALUMNOS: En una implementación real, usaríamos:
     * - UUID.randomUUID() para IDs únicos globales
     * - O un esquema específico del dominio de negocio
     * Este es un ejemplo simple para propósitos educativos.
     */
    private String generateOrderId() {
        return "ORD-" + System.currentTimeMillis() + "-" + (ordersProcessed + 1);
    }
    
    /**
     * Construye el mensaje de confirmación para el cliente.
     * 
     * NOTA PARA ALUMNOS: Este es un ejemplo de cómo OrderProcessor
     * tiene su propia lógica de negocio que NO delega. La construcción
     * del mensaje es responsabilidad de OrderProcessor porque está
     * relacionada con el dominio de procesamiento de pedidos.
     */
    private String buildSuccessMessage(String productId, int quantity, String orderId) {
        return String.format(
            "Estimado/a cliente,\n\n" +
            "Nos complace informarle que su pedido ha sido confirmado.\n\n" +
            "Detalle del pedido:\n" +
            "  • ID del pedido: %s\n" +
            "  • Producto: %s\n" +
            "  • Cantidad: %d unidades\n\n" +
            "Su pedido será despachado en las próximas 24 horas.\n\n" +
            "Gracias por su confianza.\n" +
            "El equipo de ventas",
            orderId, productId, quantity
        );
    }
    
    /**
     * Construye el mensaje de stock insuficiente para el cliente.
     */
    private String buildOutOfStockMessage(String productId, int quantity, String orderId) {
        return String.format(
            "Estimado/a cliente,\n\n" +
            "Lamentamos informarle que su pedido no ha podido ser procesado.\n\n" +
            "Motivo: Stock insuficiente del producto solicitado.\n\n" +
            "Detalle solicitado:\n" +
            "  • ID del pedido: %s\n" +
            "  • Producto: %s\n" +
            "  • Cantidad: %d unidades\n\n" +
            "Le notificaremos cuando el producto esté disponible nuevamente.\n\n" +
            "Disculpe las molestias.\n" +
            "El equipo de ventas",
            orderId, productId, quantity
        );
    }
    
    /**
     * Obtiene el número total de pedidos procesados.
     * Método auxiliar para demostración y logging.
     */
    public int getOrdersProcessedCount() {
        return ordersProcessed;
    }
}