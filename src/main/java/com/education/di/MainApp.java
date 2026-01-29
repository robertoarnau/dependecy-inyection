package com.education.di;

import com.education.di.implementations.DatabaseInventoryService;
import com.education.di.implementations.EmailNotificationService;
import com.education.di.interfaces.InventoryService;
import com.education.di.interfaces.NotificationService;
import com.education.di.services.OrderProcessor;

/**
 * MainApp - Punto de Entrada del Programa
 * 
 * ESTA CLASE ES CRUCIAL PARA ENTENDER DEPENDENCY INJECTION:
 * ========================================================
 * 
 * MainApp es RESPONSABLE DE ENSAMBLAR las dependencias de la aplicación.
 * Este patrón se llama "PURE DI" o "MANUAL WIRING" (DI puro sin frameworks).
 * 
 * ¿QUÉ QUIERE DECIR "ENSAMBLAR"?
 * =================================
 * Significa crear un objeto completo conectando todas sus dependencias:
 * 
 * 1. Creamos las implementaciones concretas (DatabaseInventoryService, EmailNotificationService)
 * 2. Las pasamos al constructor de OrderProcessor
 * 3. OrderProcessor recibe estas implementaciones pero NO sabe qué son
 * 
 * VISUALMENTE:
 * ===========
 * 
 *          MainApp (COMPOSITION ROOT)
 *          |
 *          +---> DatabaseInventoryService (implementación)
 *          |
 *          +---> EmailNotificationService (implementación)
 *          |
 *          +---> OrderProcessor (depende de interfaces, recibe implementaciones)
 *
 * ¿POR QUÉ ESTE ENFOQUE ES IMPORTANTE?
 * =====================================
 * 
 * 1. SEPARACIÓN DE RESPONSABILIDADES:
 *    - OrderProcessor: procesa pedidos (lógica de negocio)
 *    - MainApp: ensambla el objeto (configuración/composición)
 *    - Cada clase hace una sola cosa (SRP - Single Responsibility)
 * 
 * 2. TESTABILITY (Muy importante):
 *    - En tests, el código de ensamblaje es DIFERENTE
 *    - Inyectamos MOCKS en lugar de implementaciones reales
 *    - No modificamos OrderProcessor para hacerlo, solo cambiamemos el "wiring"
 * 
 * 3. FLEXIBILIDAD:
 *    - Queremos cambiar a SMS en lugar de email?
 *      Solo cambiamos MainApp: new SMSNotificationService()
 *    - Queremos usar una base de datos en la nube?
 *      Solo cambiamos MainApp: new CloudInventoryService()
 *    - OrderProcessor sigue siendo EXACTAMENTE IGUAL
 * 
 * 4. COMPRENSIÓN DE FRAMEWORKS DI:
 *    - Entender este "manual wiring" ayuda a comprender Spring, Guice, etc.
 *    - Estos frameworks automatizan EXACTAMENTE lo que hacemos aquí
 *    - El marco de trabajo hace: "el wiring" por nosotros usando configuración
 * 
 * COMPARACIÓN: SIN DI vs CON DI
 * =============================
 * 
 * ❌ SIN DI (MAL - Tightly Coupled):
 * ```java
 * public class OrderProcessor {
 *     private InventoryService inventoryService = new DatabaseInventoryService();
 *     private NotificationService notificationService = new EmailNotificationService();
 * }
 * ```
 * 
 * Problems: OrderProcessor decide qué implementaciones usar, no es testeable, no es flexible.
 * 
 * ✅ CON DI (BIEN - Lo que hacemos aquí):
 * ```java
 * // MainApp.java
 * InventoryService inventoryService = new DatabaseInventoryService();
 * NotificationService notificationService = new EmailNotificationService();
 * OrderProcessor orderProcessor = new OrderProcessor(inventoryService, notificationService);
 * 
 * // OrderProcessor.java
 * public class OrderProcessor {
 *     private final InventoryService inventoryService;  // INTERFACE, no implementación
 *     private final NotificationService notificationService;  // INTERFACE, no implementación
 *     
 *     public OrderProcessor(InventoryService inventoryService,
 *                           NotificationService notificationService) {
 *         this.inventoryService = inventoryService;
 *         this.notificationService = notificationService;
 *     }
 * }
 * ```
 * 
 * VENTAJAS: OrderProcessor NO sabe qué implementaciones usa, es testeable, es flexible.
 * 
 * EN PRODUCCIÓN vs EN TESTS:
 * ==========================
 * 
 * EN PRODUCCIÓN (este archivo MainApp.java):
 * - Usamos implementaciones REALES
 * - DatabaseInventoryService: consulta base de datos real
 * - EmailNotificationService: envía emails reales
 * 
 * EN TESTS UNITARIOS (OrderProcessorTest.java):
 * - Usamos MOCKS (simulaciones)
 * - Mockito.mock(InventoryService.class): simula el servicio sin conectar a BD
 * - Mockito.mock(NotificationService.class): simula el servicio sin enviar emails
 * 
 * ¡Y OrderProcessor NO TIENE IDEA de cuál de los dos casos está usando!
 * ¡Porque depende de INTERFACES, no de IMPLEMENTACIONES!
 * 
 * CONCEPTO DE "COMPOSITION ROOT":
 * ================================
 * 
 * MainApp es el "COMPOSITION ROOT" de la aplicación.
 * Es el único lugar donde se ensamblan las dependencias.
 * 
 * - En aplicaciones pequeñas: el método main() es el composition root
 * - En aplicaciones Spring: la clase @Configuration es el composition root
 * - En aplicaciones web: ServletContext o configuración de arranque
 * 
 * IMPORTANTE: Las dependencias ensambladas en el composition root
 * se propagan a través de toda la aplicación. Una vez ensambladas,
 * las clases usan las dependencias sin saber cómo fueron creadas.
 * 
 * ¡Esta es la magia de Dependency Injection!
 */
public class MainApp {
    
    /**
     * Método principal - PUNTO DE ENTRADA DE LA APLICACIÓN
     * 
     * Este método:
     * 1. ENSAMBLA las dependencias (Pure DI / Manual Wiring)
     * 2. CREA los objetos necesarios
     * 3. EJECUTA el flujo principal de la aplicación
     * 
     * @param args Argumentos de línea de comandos (no usados en este ejemplo)
     */
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║  Java Dependency Injection Learning - DEMO APLICACIÓN       ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
        
        // ============================================================================
        // PASO 1: ENSAMBLAJE DE DEPENDENCIAS (COMPOSITION ROOT)
        // ============================================================================
        //
        // Este es EL LUGAR donde decidimos QUÉ implementaciones usar.
        // OrderProcessor no sabe ni le importa qué implementaciones le pasamos.
        // Solo sabe que cumplen con las interfaces.
        
        System.out.println("🔧 [MainApp] Ensamblando dependencias...\n");
        
        // Creamos la implementación de InventoryService
        // En producción, esto sería: new DatabaseInventoryService(dataSource)
        // Donde dataSource es la conexión a la base de datos
        InventoryService inventoryService = new DatabaseInventoryService();
        
        // Creamos la implementación de NotificationService
        // Podríamos cambiar fácilmente a: new SMSNotificationService()
        // sin modificar OrderProcessor, solo esta línea en MainApp
        NotificationService notificationService = new EmailNotificationService("smtp.gmail.com", 587);
        
        // Creamos OrderProcessor INYECTÁNDOLE las dependencias por constructor
        // Observe que pasamos INTERFACES, no CLASES CONCRETAS
        OrderProcessor orderProcessor = new OrderProcessor(inventoryService, notificationService);
        
        System.out.println("✅ [MainApp] Dependencias ensambladas exitosamente\n");
        
        // ============================================================================
        // PASO 2: DEMOSTRACIÓN DEL FUNCIONAMIENTO
        // ============================================================================
        
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📋 ESCENARIO 1: Pedido Exitoso (Stock Disponible)");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        // Procesamos un pedido con stock suficiente
        // PROD-001 (Laptop) tiene 50 unidades en stock
        orderProcessor.processOrder("PROD-001", 2, "cliente1@example.com");
        
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📋 ESCENARIO 2: Pedido Exitoso (Otro Producto)");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        // Procesamos otro pedido
        // PROD-002 (Mouse) tiene 100 unidades en stock
        orderProcessor.processOrder("PROD-002", 5, "cliente2@example.com");
        
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📋 ESCENARIO 3: Pedido Rechazado (Stock Insuficiente)");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        // Intentamos procesar un pedido sin stock suficiente
        // PROD-003 (Monitor) tiene 25 unidades, pedimos 30
        orderProcessor.processOrder("PROD-003", 30, "cliente3@example.com");
        
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📋 ESCENARIO 4: Pedido Rechazado (Producto No Existe)");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        // Intentamos procesar un pedido de un producto que no existe
        orderProcessor.processOrder("PROD-999", 1, "cliente4@example.com");
        
        // Muestra el estado final del inventario
        if (inventoryService instanceof DatabaseInventoryService) {
            ((DatabaseInventoryService) inventoryService).printInventoryStatus();
        }
        
        // Muestra estadísticas finales
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📊 STATISTICS");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("Total de pedidos procesados: " + orderProcessor.getOrdersProcessedCount());
        
        if (notificationService instanceof EmailNotificationService) {
            System.out.println("Total de emails enviados: " + 
                ((EmailNotificationService) notificationService).getEmailsSentCount());
        }
        
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        // ============================================================================
        // PASO 3: EXPLICACIÓN DE CONCEPTOS CLAVE
        // ============================================================================
        
        printConceptExplanation();
    }
    
    /**
     * Imprime una explicación de los conceptos clave demostrados.
     */
    private static void printConceptExplanation() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           📚 CONCEPTOS CLAVE DEMOSTRADOS                  ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
        
        System.out.println("1. 🔗 DEPENDENCY INJECTION (Inyección de Dependencias)");
        System.out.println("   • Las dependencias se inyectan por CONSTRUCTOR");
        System.out.println("   • OrderProcessor NO crea sus propias dependencias");
        System.out.println("   • MainApp es responsable de ensamblar las dependencias\n");
        
        System.out.println("2. 📝 INTERFACES vs IMPLEMENTACIONES");
        System.out.println("   • OrderProcessor depende de INTERFACES (abstracciones)");
        System.out.println("   • MainApp decide qué IMPLEMENTACIONES usar");
        System.out.println("   • Esto permite POLIMORFISMO y desacoplamiento\n");
        
        System.out.println("3. 🎯 SINGLE RESPONSIBILITY PRINCIPLE (SRP)");
        System.out.println("   • OrderProcessor: procesa pedidos");
        System.out.println("   • InventoryService: gestiona inventario");
        System.out.println("   • NotificationService: envía notificaciones");
        System.out.println("   • MainApp: ensambla el objeto\n");
        
        System.out.println("4. 🔄 DEPENDENCY INVERSION PRINCIPLE (DIP)");
        System.out.println("   • Clases de alto nivel (OrderProcessor) dependen de abstracciones");
        System.out.println("   • Clases de bajo nivel (implementaciones) dependen de abstracciones");
        System.out.println("   • Ambos dependen de interfaces, no de implementaciones concretas\n");
        
        System.out.println("5. 🧪 TESTABILITY (Testeabilidad)");
        System.out.println("   • Los CAMBIOS en las implementaciones NO afectan OrderProcessor");
        System.out.println("   • Podemos probar OrderProcessor con MOCKS");
        System.out.println("   • No necesitamos base de datos real ni enviar emails para probar\n");
        
        System.out.println("6. 🏗️  PURE DI / MANUAL WIRING");
        System.out.println("   • Ensamblamos dependencias manualmente en MainApp");
        System.out.println("   • Frameworks DI (Spring, Guice) automatizan este proceso");
        System.out.println("   • Entender DI manual ayuda a usar frameworks automáticamente\n");
        
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║  ✨ Ejecuta: docker-compose exec app mvn test ✨           ║");
        System.out.println("║  para ver cómo probamos con MOCKS en lugar de              ║");
        System.out.println("║  implementaciones reales                                   ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }
}