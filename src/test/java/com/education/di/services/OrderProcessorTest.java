package com.education.di.services;

import com.education.di.interfaces.InventoryService;
import com.education.di.interfaces.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * OrderProcessorTest - Tests Unitarios de OrderProcessor
 * 
 * CLASE CRUCIAL PARA ENTENDER TESTABILITY con DEPENDENCY INJECTION:
 * ================================================================
 * 
 * Esta clase demuestra el poder de la Inyección de Dependencias
 * para facilitar las pruebas unitarias.
 * 
 * ¿QUÉ ES UN TEST UNITARIO?
 * =========================
 * - Prueba una clase (o método) en AISLAMIENTO
 * - NO depende de sistemas externos (BD, APIs, archivos, etc.)
 * - Es RÁPIDO (ejecuta en milisegundos)
 * - Es DETERMINISTA (mismo input = mismo output)
 * - NO tiene efectos secundarios (no envía emails reales, no modifica BD)
 * 
 * EL PROBLEMA SIN DEPENDENCY INJECTION:
 * ======================================
 * 
 * ❌ SIN DI (Código acoplado):
 * ```java
 * public class OrderProcessor {
 *     private InventoryService inventoryService = new DatabaseInventoryService();
 *     private NotificationService notificationService = new EmailNotificationService();
 * }
 * ```
 * 
 * PROBLEMAS EN LOS TESTS:
 * 1. NO podemos usar mocks porque las dependencias se crean dentro de la clase
 * 2. Cada test conecta a una BASE DE DATOS REAL (lento, frágil, requiere setup)
 * 3. Cada test envía EMAILS REALES (malo para clientes, lento)
 * 4. Los tests no son unitarios, son de integración
 * 5. Los tests dependen del estado externo (no deterministicos)
 * 6. Los tests son LENTOS (segundos vs milisegundos)
 * 
 * ✅ CON DEPENDENCY INJECTION (Nuestra solución):
 * ================================================
 * 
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
 * VENTAJAS EN LOS TESTS:
 * 1. ✅ Inyectamos MOCKS de las interfaces
 * 2. ✅ NO conectamos a base de datos real
 * 3. ✅ NO enviamos emails reales
 * 4. ✅ Los tests son VERDADERAMENTE unitarios
 * 5. ✅ Los tests son DETERMINISTICAS (totalemte controlables)
 * 6. ✅ Los tests son RÁPIDOS (milisegundos)
 * 7. ✅ Podemos verificar QUÉ métodos se llamaron y con QUÉ parámetros
 * 
 * TDD (TEST DRIVEN DEVELOPMENT) - ¿QUÉ ES?
 * ========================================
 * 
 * TDD es una metodología de desarrollo donde:
 * 1. ESCRIBIMOS el TEST primero (rojo - falla)
 * 2. ESCRIBIMOS el código mínimo para que pase (verde - pasa)
 * 3. REFACTORIZAMOS el código (mejoramos sin romper el test)
 * 
 * "Red-Green-Refactor" Cycle:
 * 🔴 RED:   Escribimos un test que falla (porque el código no existe aún)
 * 🟢 GREEN: Escribimos el código mínimo para que el test pase
 * 🔄 REFACTOR: Mejoramos el código sin cambiar el comportamiento
 * 
 * BENEFICIOS DE TDD:
 * - Código más limpio y mantenible
 * - Mejor diseño (pensamos en el uso antes de implementar)
 * - Cobertura de tests cercana al 100%
 * - Seguridad al refactorizar (los tests detectan regresiones)
 * - Documentación viva (los tests muestran cómo usar el código)
 * 
 * MOCKITO - FRAMEWORK DE MOCKING:
 * ================================
 * 
 * Mockito es un framework que permite crear "mocks" - objetos simulados
 * que se comportan de la manera que nosotros queremos.
 * 
 * ¿PARA QUÉ SIRVE UN MOCK?
 * - Simular el comportamiento de una dependencia
 * - Verificar que se llamó un método (y con qué parámetros)
 * - Controlar el retorno de métodos (stubbing)
 * - Evitar efectos secundarios (no conectar a BD, no enviar emails)
 * 
 * NOTA PARA ALUMNOS:
 * En este test, OrderProcessor NO SABE que está usando mocks.
 * Para OrderProcessor, son simplemente implementaciones de InventoryService
 * y NotificationService que se comportan como le dimos instrucciones.
 * ¡Esta es la belleza de las interfaces y la inyección de dependencias!
 */
@ExtendWith(MockitoExtension.class) // Habilita las anotaciones de Mockito
@DisplayName("Tests de OrderProcessor") // Nombre descriptivo de la suite de tests
class OrderProcessorTest {
    
    /**
     * MOCK de InventoryService
     * 
     * ¿QUÉ ES @Mock?
     * Mockito crea automáticamente una instancia de una clase simulada
     * que implementa la interfaz InventoryService.
     * 
     * Esta instancia tiene todos los métodos de InventoryService pero:
     * - Por defecto, todos los métodos retornan null, 0, false, o colecciones vacías
     * - Podemos configurar el comportamiento con when().thenReturn()
     * - Podemos verificar si se llamó un método con verify()
     * 
     * IMPORTANTE: Este objeto NO es DatabaseInventoryService real.
     * Es una simulación controlada que NO conecta a ninguna base de datos.
     */
    @Mock
    private InventoryService inventoryService;
    
    /**
     * MOCK de NotificationService
     * 
     * Igual que inventoryService, pero para NotificationService.
     * Este objeto simula un servicio de notificaciones pero NO envía
     * emails reales ni se conecta a ningún servidor SMTP.
     * 
     * Podemos configurarlo para que grabe si se llamó a notifyCustomer(),
     * con qué parámetros, y podemos verificarlo en los tests.
     */
    @Mock
    private NotificationService notificationService;
    
    /**
     * OrderProcessor bajo prueba
     * 
     * NOTA PARA ALUMNOS: Observe que inyectamos los MOCKS en el constructor.
     * Esto es EXACTAMENTE lo mismo que hace MainApp.java, pero con mocks
     * en lugar de implementaciones reales.
     * 
     * OrderProcessor NO TIENE IDEA de que está siendo testado o que
     * las dependencias son mocks. Para OrderProcessor, son simplemente
     * implementaciones de las interfaces que necesita.
     */
    private OrderProcessor orderProcessor;
    
    /**
     * Configuración que se ejecuta antes de CADA test
     * 
     * @BeforeEach indica que JUnit debe ejecutar este método antes
     * de cada test individual.
     * 
     * ¿POR QUÉ ANTES DE CADA TEST?
     * - Para asegurar un estado limpio y predecible en cada test
     * - Un test no debe afectar al siguiente (independencia)
     * - Cada test debe poder ejecutarse en cualquier orden
     * 
     * TODO lo que inicialicemos aquí aplica solo al test actual.
     * Para el siguiente test, se vuelve a inicializar.
     */
    @BeforeEach
    void setUp() {
        // Inyectamos los MOCKS en OrderProcessor
        // ¡NOTA! Esto es Constructor Injection con mocks, no con implementaciones reales
        orderProcessor = new OrderProcessor(inventoryService, notificationService);
        
        // Reset de los mocks (limpia cualquier configuración previa)
        // MockitoExtension hace esto automáticamente, pero es buena práctica
        reset(inventoryService, notificationService);
    }
    
    // ============================================================================
    // TEST 1: Pedido Exitoso con Stock Suficiente
    // ============================================================================
    
    @Test
    @DisplayName("Debería procesar pedido exitosamente cuando hay stock suficiente")
    void shouldProcessOrderSuccessfullyWhenStockIsSufficient() {
        // ============================================================================
        // GIVEN - Preparamos el escenario
        // ============================================================================
        //
        // Aquí configuramos los mocks para que se comporten de la manera deseada.
        // Es como "grabar" cómo queremos que respondan las dependencias.
        
        String productId = "PROD-001";
        int quantity = 5;
        String customerEmail = "cliente@example.com";
        
        // Configuramos el mock de InventoryService para que retorne true
        // cuando se llame checkStock con cualquier productId y quantity
        when(inventoryService.checkStock(productId, quantity))
            .thenReturn(true);
        
        // ============================================================================
        // WHEN - Ejecutamos el código a probar
        // ============================================================================
        
        // Llamamos al método que estamos testeando
        boolean result = orderProcessor.processOrder(productId, quantity, customerEmail);
        
        // ============================================================================
        // THEN - Verificamos el resultado
        // ============================================================================
        //
        // Aquí verificamos que:
        // 1. El resultado fue el esperado (true = pedido procesado)
        // 2. Se llamaron los métodos correctos en las dependencias
        // 3. Se llamaron con los parámetros correctos
        // 4. El número de llamadas fue el esperado
        
        // VERIFICACIÓN 1: El resultado debe ser true
        assertTrue(result, "El pedido debería procesarse exitosamente cuando hay stock");
        
        // VERIFICACIÓN 2: Se debe haber llamado checkStock EXACTAMENTE una vez
        // con los parámetros correctos
        verify(inventoryService, times(1))
            .checkStock(productId, quantity);
        
        // VERIFICACIÓN 3: Se debe haber llamado reserveStock
        // (porque había stock suficiente)
        verify(inventoryService, times(1))
            .reserveStock(productId, quantity);
        
        // VERIFICACIÓN 4: Se debe haber notificado al cliente
        // Usamos ArgumentCaptor para capturar los parámetros con los que se llamó
        ArgumentCaptor<String> recipientCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> subjectCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(notificationService, times(1))
            .notifyCustomer(
                recipientCaptor.capture(),
                subjectCaptor.capture(),
                messageCaptor.capture()
            );
        
        // Verificamos que el email del cliente sea correcto
        assertEquals(customerEmail, recipientCaptor.getValue(),
            "Debería notificar al email del cliente correcto");
        
        // Verificamos que el asunto contenga "Confirmado"
        assertTrue(subjectCaptor.getValue().contains("Confirmado"),
            "El asunto debería indicar que el pedido fue confirmado");
        
        // Verificamos que el mensaje contenga información relevante
        String message = messageCaptor.getValue();
        assertTrue(message.contains(productId), 
            "El mensaje debería contener el ID del producto");
        assertTrue(message.contains(String.valueOf(quantity)),
            "El mensaje debería contener la cantidad");
        
        // VERIFICACIÓN 5: NO debería haberse notificado al admin
        // (verifyNoInteractions o verify con times(0))
        verify(notificationService, never()).notifyAdmin(anyString());
    }
    
    // ============================================================================
    // TEST 2: Pedido Rechazado por Stock Insuficiente
    // ============================================================================
    
    @Test
    @DisplayName("Debería rechazar pedido cuando no hay stock suficiente")
    void shouldRejectOrderWhenStockIsInsufficient() {
        // ============================================================================
        // GIVEN
        // ============================================================================
        
        String productId = "PROD-002";
        int quantity = 100;
        String customerEmail = "cliente2@example.com";
        
        // Configuramos el mock para que retorne false (stock insuficiente)
        when(inventoryService.checkStock(productId, quantity))
            .thenReturn(false);
        
        // ============================================================================
        // WHEN
        // ============================================================================
        
        boolean result = orderProcessor.processOrder(productId, quantity, customerEmail);
        
        // ============================================================================
        // THEN
        // ============================================================================
        
        // VERIFICACIÓN 1: El resultado debe ser false (pedido rechazado)
        assertFalse(result, "El pedido debería rechazarse cuando no hay stock suficiente");
        
        // VERIFICACIÓN 2: Se debe haber llamado checkStock
        verify(inventoryService, times(1))
            .checkStock(productId, quantity);
        
        // VERIFICACIÓN 3: NO se debe haber llamado reserveStock
        // (porque no había stock)
        verify(inventoryService, never())
            .reserveStock(anyString(), anyInt());
        
        // VERIFICACIÓN 4: Se debe haber notificado al cliente sobre el rechazo
        ArgumentCaptor<String> subjectCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(notificationService, times(1))
            .notifyCustomer(eq(customerEmail), subjectCaptor.capture(), anyString());
        
        // Verificamos que el asunto indique stock insuficiente
        assertTrue(subjectCaptor.getValue().contains("Stock Insuficiente"),
            "El asunto debería indicar stock insuficiente");
        
        // VERIFICACIÓN 5: NO se debe haber notificado al admin
        verify(notificationService, never()).notifyAdmin(anyString());
    }
    
    // ============================================================================
    // TEST 3: Producto No Existe en Inventario
    // ============================================================================
    
    @Test
    @DisplayName("Debería rechazar pedido cuando el producto no existe")
    void shouldRejectOrderWhenProductDoesNotExist() {
        // ============================================================================
        // GIVEN
        // ============================================================================
        
        String productId = "PROD-999"; // Producto inexistente
        int quantity = 1;
        String customerEmail = "cliente3@example.com";
        
        // Configuramos el mock para que retorne false (producto no encontrado)
        when(inventoryService.checkStock(productId, quantity))
            .thenReturn(false);
        
        // ============================================================================
        // WHEN
        // ============================================================================
        
        boolean result = orderProcessor.processOrder(productId, quantity, customerEmail);
        
        // ============================================================================
        // THEN
        // ============================================================================
        
        // El resultado debe ser false
        assertFalse(result, "El pedido debería rechazarse cuando el producto no existe");
        
        // Se debe haber llamado checkStock
        verify(inventoryService, times(1))
            .checkStock(productId, quantity);
        
        // No se debe haber llamado reserveStock
        verify(inventoryService, never())
            .reserveStock(anyString(), anyInt());
        
        // Se debe haber notificado al cliente
        verify(notificationService, times(1))
            .notifyCustomer(eq(customerEmail), anyString(), anyString());
    }
    
    // ============================================================================
    // TEST 4: Error al Procesar Pedido
    // ============================================================================
    
    @Test
    @DisplayName("Debería manejar errores y notificar al administrador")
    void shouldHandleErrorsAndNotifyAdmin() {
        // ============================================================================
        // GIVEN
        // ============================================================================
        
        String productId = "PROD-001";
        int quantity = 5;
        String customerEmail = "cliente4@example.com";
        
        // Configuramos el mock para que retorne true
        when(inventoryService.checkStock(productId, quantity))
            .thenReturn(true);
        
        // Configuramos el mock para que lance una excepción cuando reserveStock
        // Esto simula un error en la base de datos, por ejemplo
        doThrow(new RuntimeException("Error de conexión a base de datos"))
            .when(inventoryService)
            .reserveStock(productId, quantity);
        
        // ============================================================================
        // WHEN
        // ============================================================================
        
        boolean result = orderProcessor.processOrder(productId, quantity, customerEmail);
        
        // ============================================================================
        // THEN
        // ============================================================================
        
        // El resultado debe ser false (pedido falló)
        assertFalse(result, "El pedido debería fallar cuando ocurre un error");
        
        // Se debe haber llamado checkStock
        verify(inventoryService, times(1))
            .checkStock(productId, quantity);
        
        // VERIFICACIÓN CRÍTICA: Se debe haber llamado a notifyAdmin
        // con los detalles del error
        ArgumentCaptor<String> errorDetailsCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(notificationService, times(1))
            .notifyAdmin(errorDetailsCaptor.capture());
        
        // Verificamos que el mensaje de error contenga información relevante
        String errorDetails = errorDetailsCaptor.getValue();
        assertTrue(errorDetails.contains("Error de conexión a base de datos"),
            "El mensaje de error debería describir el problema");
        assertTrue(errorDetails.contains("Error procesando pedido"),
            "El mensaje de error debería indicar contexto del error");
    }
    
    // ============================================================================
    // TEST 5: Constructor con Dependencias Null (Inyección Inválida)
    // ============================================================================
    
    @Test
    @DisplayName("Debería lanzar IllegalArgumentException cuando se inyecta null")
    void shouldThrowExceptionWhenNullDependenciesInjected() {
        // Verificamos que inyectar null en InventoryService lanza excepción
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new OrderProcessor(null, notificationService),
            "Debería lanzar IllegalArgumentException si InventoryService es null"
        );
        
        assertTrue(exception.getMessage().contains("InventoryService"),
            "El mensaje de error debería mencionar InventoryService");
        
        // Verificamos que inyectar null en NotificationService lanza excepción
        exception = assertThrows(
            IllegalArgumentException.class,
            () -> new OrderProcessor(inventoryService, null),
            "Debería lanzar IllegalArgumentException si NotificationService es null"
        );
        
        assertTrue(exception.getMessage().contains("NotificationService"),
            "El mensaje de error debería mencionar NotificationService");
    }
    
    // ============================================================================
    // TEST 6: Múltiples Pedidos Incrementan el Contador
    // ============================================================================
    
    @Test
    @DisplayName("Debería incrementar el contador de pedidos procesados")
    void shouldIncrementProcessedOrdersCount() {
        // Configuramos el mock para que siempre retorne true
        when(inventoryService.checkStock(anyString(), anyInt()))
            .thenReturn(true);
        
        // Procesamos varios pedidos
        orderProcessor.processOrder("PROD-001", 1, "email1@example.com");
        orderProcessor.processOrder("PROD-002", 2, "email2@example.com");
        orderProcessor.processOrder("PROD-003", 3, "email3@example.com");
        
        // Verificamos que el contador sea correcto
        assertEquals(3, orderProcessor.getOrdersProcessedCount(),
            "El contador debería reflejar el número de pedidos procesados");
        
        // Verificamos que se llamó checkStock 3 veces
        verify(inventoryService, times(3))
            .checkStock(anyString(), anyInt());
        
        // Verificamos que se llamó reserveStock 3 veces
        verify(inventoryService, times(3))
            .reserveStock(anyString(), anyInt());
        
        // Verificamos que se llamó notifyCustomer 3 veces
        verify(notificationService, times(3))
            .notifyCustomer(anyString(), anyString(), anyString());
    }
}