package com.education.di.interfaces;

/**
 * Interfaz InventoryService
 * 
 * Esta es la abstracción del servicio de inventario. Define el contrato
 * que deben cumplir todas las implementaciones que gestionan el stock.
 * 
 * ¿POR QUÉ USAR UNA INTERFAZ?
 * ========================================
 * 1. PRINCIPIO DE INVERSIÓN DE DEPENDENCIAS (DIP - SOLID):
 *    Las clases de alto nivel (OrderProcessor) deben depender de abstracciones,
 *    no de implementaciones concretas. Esto nos permite cambiar la implementación
 *    sin afectar la lógica de negocio.
 * 
 * 2. POLIMORFISMO:
 *    Podemos tener múltiples implementaciones (DatabaseInventoryService,
 *    FileInventoryService, CloudInventoryService, etc.) y交替las sin cambiar
 *    el código que las usa.
 * 
 * 3. TESTABILITY (TESTEABILIDAD):
 *    En los tests unitarios podemos crear implementaciones falsas (mocks/stubs)
 *    que implementen esta interfaz, aislando así el sistema probado de dependencias
 *    externas como bases de datos reales.
 * 
 * 4. DESACOPLAMIENTO:
 *    OrderProcessor no sabe ni le importa cómo se verifica el stock.
 *    Solo sabe que existe un método que puede llamar.
 * 
 * Ejemplo de uso:
 * ```java
 * // En producción:
 * InventoryService service = new DatabaseInventoryService();
 * boolean disponible = service.checkStock("Laptop", 5);
 * 
 * // En tests:
 * InventoryService mock = Mockito.mock(InventoryService.class);
 * when(mock.checkStock(anyString(), anyInt())).thenReturn(true);
 * ```
 */
public interface InventoryService {
    
    /**
     * Verifica si hay suficiente stock de un producto en el inventario.
     * 
     * @param productId Identificador único del producto
     * @param quantity Cantidad deseada del producto
     * @return true si hay suficiente stock, false en caso contrario
     * 
     * NOTA PARA ALUMNOS: Este método es simple y sin efectos secundarios,
     * lo que lo hace ideal para explicar que las interfaces deben ser
     * cohesivas y tener una sola responsabilidad.
     */
    boolean checkStock(String productId, int quantity);
    
    /**
     * Reduce el stock de un producto después de confirmar un pedido.
     * 
     * @param productId Identificador único del producto
     * @param quantity Cantidad a reservar/reducir del inventario
     * 
     * NOTA PARA ALUMNOS: Este método tiene efecto secundario (modifica el estado).
     * En una aplicación real, este método debería transaccionarse junto con
     * otras operaciones para mantener la consistencia de los datos.
     */
    void reserveStock(String productId, int quantity);
}