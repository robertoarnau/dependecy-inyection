package com.education.di.implementations;

import com.education.di.interfaces.InventoryService;

import java.util.HashMap;
import java.util.Map;

/**
 * Implementación concreta de InventoryService que usa una base de datos
 * (en este ejemplo simulada con un Map en memoria).
 * 
 * PROPÓSITO DE ESTA CLASE:
 * ========================
 * Esta clase representa UNA forma posible de gestionar el inventario.
 * En el mundo real, esta clase se conectaría a una base de datos real
 * (MySQL, PostgreSQL, MongoDB, etc.) mediante JDBC, JPA, Hibernate, etc.
 * 
 * ¿POR QUÉ USAR UNA IMPLEMENTACIÓN Y NO DIRECTAMENTE LA INTERFAZ EN OrderProcessor?
 * ================================================================================
 * 
 * 1. INTERCAMBIABILIDAD:
 *    Mañana podemos cambiar a CloudInventoryService sin modificar OrderProcessor.
 *    Solo cambiamos cómo ensamblamos las dependencias en MainApp.java.
 * 
 * 2. COMPLEJIDAD ENCAPSULADA:
 *    Aquí es donde manejamos la complejidad de conectarnos a una base de datos,
 *    manejar transacciones, optimizar queries, etc. OrderProcessor no necesita
 *    conocer ninguno de estos detalles.
 * 
 * 3. PRUEBAS DE INTEGRACIÓN:
 *    Podemos tener DatabaseInventoryService para producción/integración,
 *    y MemoryInventoryService para tests rápidos.
 * 
 * 4. CUMPLIMIENTO DE DIP (Dependency Inversion Principle):
 *    OrderProcessor depende de la abstracción (InventoryService), no de
 *    esta implementación concreta. Esta clase depende de la abstracción
 *    hereda de ella.
 * 
 * NOTA IMPORTANTE PARA ALUMNOS:
 * Esta es una implementación SIMULADA para propósitos educativos.
 * En un entorno real, usaríamos un patrón Repository para la persistencia
 * y esta clase delegaría a ese repository. También usaríamos una conexión
 * a base de datos real, inyección de DataSource, etc.
 */
public class DatabaseInventoryService implements InventoryService {
    
    // Simulación de base de datos en memoria
    // En producción, esto sería una conexión JDBC real
    // Key: productId, Value: cantidad disponible
    private final Map<String, Integer> inventoryDatabase;
    
    /**
     * Constructor que inicializa la "base de datos" con algunos datos de ejemplo.
     * 
     * NOTA PARA ALUMNOS: En una aplicación real, este constructor recibiría
     * un DataSource o Repository para conectarse a la base de datos.
     * Esto cumpliría con DI también: el servicio de inventario depende de
     * una conexión a BD, que se le inyecta.
     */
    public DatabaseInventoryService() {
        this.inventoryDatabase = new HashMap<>();
        
        // Inicializamos con datos de ejemplo
        // Simulamos productos de un sistema de e-commerce
        initializeSampleData();
    }
    
    /**
     * Verifica si hay suficiente stock en la base de datos.
     * 
     * IMPLEMENTACIÓN:
     * - Consulta la base de datos simulada
     * - Retorna true si stock >= quantity
     * - Maneja el caso donde el producto no existe (retorna false)
     * 
     * NOTA PARA ALUMNOS: Este método hace una consulta simple.
     * En producción, esto sería una query SQL real:
     * SELECT stock FROM products WHERE id = ?
     * 
     * @param productId ID del producto a consultar
     * @param quantity  Cantidad deseada
     * @return true si hay stock suficiente, false en caso contrario
     */
    @Override
    public boolean checkStock(String productId, int quantity) {
        System.out.println("🔍 [DatabaseInventoryService] Consultando stock para producto: " + productId);
        
        // Consultamos la base de datos simulada
        Integer availableStock = inventoryDatabase.get(productId);
        
        if (availableStock == null) {
            System.out.println("❌ Producto '" + productId + "' no encontrado en inventario");
            return false;
        }
        
        // Verificamos si hay suficiente stock
        boolean hasStock = availableStock >= quantity;
        System.out.println("📦 Stock disponible: " + availableStock + ", solicitado: " + quantity);
        System.out.println(hasStock ? "✅ Stock suficiente" : "❌ Stock insuficiente");
        
        return hasStock;
    }
    
    /**
     * Reserva/reduce el stock en la base de datos.
     * 
     * IMPLEMENTACIÓN:
     * - Reduce la cantidad en la base de datos simulada
     * - Si el producto no existe, lo crea con stock negativo (error situation)
     * 
     * NOTA PARA ALUMNOS: En producción, esto sería una UPDATE SQL:
     * UPDATE products SET stock = stock - ? WHERE id = ?
     * 
     * Y DEBERÍA estar dentro de una TRANSACCIÓN para garantizar
     * atomicidad con otras operaciones (como el pedido).
     * Si la transacción falla, el stock no se reduce.
     * 
     * @param productId ID del producto a reservar
     * @param quantity  Cantidad a reservar
     */
    @Override
    public void reserveStock(String productId, int quantity) {
        System.out.println("🔄 [DatabaseInventoryService] Reservando " + quantity + " unidades de: " + productId);
        
        Integer currentStock = inventoryDatabase.getOrDefault(productId, 0);
        int newStock = currentStock - quantity;
        
        inventoryDatabase.put(productId, newStock);
        
        System.out.println("✅ Stock actualizado: anterior=" + currentStock + ", nuevo=" + newStock);
    }
    
    /**
     * Método auxiliar para inicializar datos de ejemplo.
     * 
     * NOTA PARA ALUMNOS: Esto es solo para demostración.
     * En una implementación real, los datos ya estarían en la base de datos.
     */
    private void initializeSampleData() {
        inventoryDatabase.put("PROD-001", 50);  // Laptop
        inventoryDatabase.put("PROD-002", 100); // Mouse
        inventoryDatabase.put("PROD-003", 25);  // Monitor
        inventoryDatabase.put("PROD-004", 75);  // Teclado
        
        System.out.println("📋 [DatabaseInventoryService] Base de datos inicializada con " 
                         + inventoryDatabase.size() + " productos");
    }
    
    /**
     * Método auxiliar para ver el estado actual del inventario.
     * Útil para debug y demostración.
     */
    public void printInventoryStatus() {
        System.out.println("\n📊 ESTADO ACTUAL DEL INVENTARIO:");
        System.out.println("=================================");
        inventoryDatabase.forEach((productId, stock) -> 
            System.out.println("  " + productId + ": " + stock + " unidades"));
        System.out.println("=================================\n");
    }
}