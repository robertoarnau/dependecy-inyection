# 🎓 Java Dependency Injection Learning

Proyecto educativo completo en Java diseñado para enseñar el patrón de **Inyección de Dependencias** (Dependency Injection - DI) y cómo facilita el testing, el desacoplamiento y el cumplimiento de principios SOLID.

## 📋 Índice

1. [¿Qué es la Inyección de Dependencias?](#qué-es-la-inyección-de-dependencias)
2. [Problema que Resuelve](#problema-que-resuelve)
3. [Principios SOLID Aplicados](#principios-solid-aplicados)
4. [Estructura del Proyecto](#estructura-del-proyecto)
5. [Requisitos Previos](#requisitos-previos)
6. [Instalación y Configuración](#instalación-y-configuración)
7. [Compilación y Ejecución](#compilación-y-ejecución)
8. [Ejecución de Tests](#ejecución-de-tests)
9. [Flujo de Datos](#flujo-de-datos)
10. [Conceptos Clave](#conceptos-clave)

---

## 🎯 ¿Qué es la Inyección de Dependencias?

La **Inyección de Dependencias (DI)** es un patrón de diseño que implementa el **Principio de Inversión de Dependencias (DIP)** de los principios SOLID.

### En palabras simples:

> **"No crees tus dependencias dentro de tu clase, pídelas desde fuera."**

### Comparación Visual:

#### ❌ SIN Inyección de Dependencias (MAL - Tightly Coupled):

```java
public class OrderProcessor {
    // OrderProcessor CREA sus propias dependencias
    // Esta fuertemente amarrado a implementaciones específicas
    private InventoryService inventoryService = new DatabaseInventoryService();
    private NotificationService notificationService = new EmailNotificationService();
    
    public void processOrder(...) {
        // Usa las dependencias que creó
        if (inventoryService.checkStock(...)) {
            inventoryService.reserveStock(...);
            notificationService.notifyCustomer(...);
        }
    }
}
```

**Problemas:**
- ❌ Difícil de probar (tests unitarios)
- ❌ Acoplado a implementaciones específicas
- ❌ No cumple con principios SOLID
- ❌ Difícil de cambiar implementaciones
- ❌ Tests lentos (conectan a BD real, envían emails reales)

#### ✅ CON Inyección de Dependencias (CORRECTO):

```java
public class OrderProcessor {
    // OrderProcessor DEPENDE DE INTERFACES (abstracciones)
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    
    // Las dependencias se INYECTAN por CONSTRUCTOR
    public OrderProcessor(InventoryService inventoryService,
                          NotificationService notificationService) {
        this.inventoryService = inventoryService;
        this.notificationService = notificationService;
    }
    
    public void processOrder(...) {
        // Usa las dependencias que le inyectaron
        if (inventoryService.checkStock(...)) {
            inventoryService.reserveStock(...);
            notificationService.notifyCustomer(...);
        }
    }
}
```

**Ventajas:**
- ✅ Fácil de probar (con mocks)
- ✅ Desacoplado de implementaciones
- ✅ Cumple con principios SOLID
- ✅ Fácil de cambiar implementaciones
- ✅ Tests rápidos (sin BD real, sin emails reales)

---

## 🚨 Problema que Resuelve

### 1. Acoplamiento Estrecho

**Sin DI:**

```java
// Cambiar de email a SMS requiere modificar OrderProcessor
public class OrderProcessor {
    private NotificationService notificationService = new EmailNotificationService();
    // Para cambiar a SMS: modificar esta línea
    // private NotificationService notificationService = new SMSNotificationService();
}
```

**Con DI:**

```java
// OrderProcessor NO necesita cambios
// Solo modificamos cómo creamos OrderProcessor
OrderProcessor orderProcessor = new OrderProcessor(
    inventoryService,
    new SMSNotificationService()  // Cambio aquí, no en OrderProcessor
);
```

### 2. Dificultad para Testing

**Sin DI:**

```java
@Test
void testProcessOrder() {
    OrderProcessor processor = new OrderProcessor(); // Crea dependencias reales
    // ❌ Conecta a base de datos real
    // ❌ Envía emails reales a clientes
    // ❌ Test lento, frágil, no determinista
    processor.processOrder(...);
}
```

**Con DI:**

```java
@Test
void testProcessOrder() {
    // ✅ Inyectamos MOCKS (no hay BD real, no hay emails reales)
    InventoryService mockInventory = Mockito.mock(InventoryService.class);
    NotificationService mockNotification = Mockito.mock(NotificationService.class);
    
    OrderProcessor processor = new OrderProcessor(mockInventory, mockNotification);
    
    // ✅ Configuramos el comportamiento de los mocks
    when(mockInventory.checkStock(any(), anyInt())).thenReturn(true);
    
    // ✅ Test rápido, determinista, sin efectos secundarios
    processor.processOrder(...);
}
```

---

## 📐 Principios SOLID Aplicados

### 1. S - Single Responsibility Principle (SRP)

**Responsabilidad Única:** Cada clase tiene UNA sola razón para cambiar.

- `OrderProcessor`: Procesa pedidos (coordina el flujo)
- `InventoryService`: Gestiona inventario (verifica y reserva stock)
- `NotificationService`: Envía notificaciones (emails, SMS, etc.)
- `MainApp`: Ensambla las dependencias (composition root)

### 2. O - Open/Closed Principle (OCP)

**Abierto para extensión, cerrado para modificación:**

```java
// OrderProcessor está CERRADO para modificación
// PERO ABIERTO para extensión a través de nuevas implementaciones
public class OrderProcessor {
    public OrderProcessor(InventoryService inventoryService, ...) {
        // Acepta CUALQUIER implementación de InventoryService
        this.inventoryService = inventoryService;
    }
}

// Podemos agregar nuevas implementaciones sin tocar OrderProcessor
new CloudInventoryService();  // Nueva implementación
new FileInventoryService();   // Nueva implementación
new CacheInventoryService();  // Nueva implementación
```

### 3. L - Liskov Substitution Principle (LSP)

**Subtipos deben ser sustituibles:**

```java
// Todas las implementaciones de InventoryService son intercambiables
InventoryService service1 = new DatabaseInventoryService();
InventoryService service2 = new CloudInventoryService();
InventoryService service3 = new FileInventoryService();

// OrderProcessor funciona con CUALQUIERA de ellas
OrderProcessor processor1 = new OrderProcessor(service1, notificationService);
OrderProcessor processor2 = new OrderProcessor(service2, notificationService);
OrderProcessor processor3 = new OrderProcessor(service3, notificationService);
```

### 4. I - Interface Segregation Principle (ISP)

**Interfaces pequeñas y cohesivas:**

```java
// ❌ MAL: Una interfaz gigante que hace todo
interface MegaService {
    void checkStock(...);
    void reserveStock(...);
    void sendEmail(...);
    void sendSMS(...);
    void log(...);
}

// ✅ BIEN: Interfaces pequeñas y específicas
interface InventoryService {
    boolean checkStock(String productId, int quantity);
    void reserveStock(String productId, int quantity);
}

interface NotificationService {
    void notifyCustomer(String recipient, String subject, String message);
    void notifyAdmin(String errorDetails);
}
```

### 5. D - Dependency Inversion Principle (DIP)

**Dependencias invertidas:**

```java
// ❌ MAL: Depende de implementaciones concretas
public class OrderProcessor {
    private DatabaseInventoryService inventoryService = new DatabaseInventoryService();
}

// ✅ BIEN: Depende de abstracciones (interfaces)
public class OrderProcessor {
    private final InventoryService inventoryService;  // Interfaz, no implementación
    
    public OrderProcessor(InventoryService inventoryService, ...) {
        this.inventoryService = inventoryService;  // Inyección de dependencia
    }
}
```

---

## 📁 Estructura del Proyecto

```
java-di-learning/
├── docker-compose.yml              # Orquestación de Docker y bind mount
├── Dockerfile                      # Imagen base (Java 17 + Maven)
├── pom.xml                         # Gestión de dependencias de Maven
├── .gitignore                      # Archivos ignorados por Git
├── README.md                       # Este archivo
│
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── education/
    │               └── di/
    │                   ├── MainApp.java           # Punto de entrada (Composition Root)
    │                   │
    │                   ├── interfaces/            # Abstracciones (Contratos)
    │                   │   ├── InventoryService.java
    │                   │   └── NotificationService.java
    │                   │
    │                   ├── implementations/       # Implementaciones concretas
    │                   │   ├── DatabaseInventoryService.java
    │                   │   └── EmailNotificationService.java
    │                   │
    │                   └── services/              # Lógica de negocio
    │                       └── OrderProcessor.java # Clase central con DI
    │
    └── test/
        └── java/
            └── com/
                └── education/
                    └── di/
                        └── services/
                            └── OrderProcessorTest.java # Tests unitarios con TDD
```

---

## 🔧 Requisitos Previos

### Opción 1: Con Docker (Recomendado)

Solo necesitas tener **Docker** y **Docker Compose** instalados en tu sistema.

- [Instalar Docker](https://docs.docker.com/get-docker/) para tu sistema operativo
- [Instalar Docker Compose](https://docs.docker.com/compose/install/)

**Ventajas de usar Docker:**
- ✅ Todos los alumnos tienen el mismo entorno
- ✅ Independiente del sistema operativo (Windows, Mac, Linux)
- ✅ No requiere instalar Java ni Maven localmente
- ✅ Evita el famoso "en mi máquina funciona"
- ✅ Bind mount permite editar en IDE y ver cambios en tiempo real en el contenedor

### Opción 2: Sin Docker

Si prefieres no usar Docker, necesitas instalar:

- **Java JDK 17** o superior
- **Maven 3.9** o superior

---

## 🚀 Instalación y Configuración

### Paso 1: Clonar el Repositorio

```bash
git clone https://github.com/robertoarnau/dependecy-inyection.git
cd dependecy-inyection
```

### Paso 2: Levantar el Entorno Docker

```bash
# Construir e iniciar el contenedor
docker-compose up -d --build
```

Este comando:
- Construye la imagen Docker (Java 17 + Maven)
- Inicia el contenedor `java-di-workshop`
- Crea el **bind mount** entre tu directorio local y `/app` en el contenedor

### Paso 3: Verificar el Entenedor

```bash
# Ver que el contenedor está corriendo
docker-compose ps

# Deberías ver:
# NAME                STATUS
# java-di-workshop    Up (running)
```

### Paso 4: Verificar Versiones de Java y Maven

```bash
# Ejecutar comando dentro del contenedor
docker-compose exec app mvn -version
```

Salida esperada:

```
Apache Maven 3.9.1 (...)
Maven home: /usr/share/maven
Java version: 17.0.7, vendor: Eclipse Adoptium
...
```

---

## 🏗️ Compilación y Ejecución

### Compilar el Proyecto

```bash
# Compilar el código fuente
docker-compose exec app mvn compile
```

Salida esperada:

```
[INFO] Building java-di-learning 1.0-SNAPSHOT
[INFO] --- compiler:3.11.0:compile (default-compile) @ java-di-learning
[INFO] Changes detected - recompiling the module!
[INFO] Compiling 5 source files to /app/target/classes
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

### Limpiar y Recompilar

```bash
# Limpia los archivos compilados y vuelve a compilar
docker-compose exec app mvn clean compile
```

### Ejecutar la Aplicación

```bash
# Ejecutar el método main de MainApp
docker-compose exec app mvn exec:java -Dexec.mainClass="com.education.di.MainApp"
```

Salida esperada:

```
╔════════════════════════════════════════════════════════════╗
║  Java Dependency Injection Learning - DEMO APLICACIÓN       ║
╚════════════════════════════════════════════════════════════╝

🔧 [MainApp] Ensamblando dependencias...

📋 [DatabaseInventoryService] Base de datos inicializada con 4 productos
✅ [OrderProcessor] Inicializado con dependencias inyectadas
✅ [MainApp] Dependencias ensambladas exitosamente

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
📋 ESCENARIO 1: Pedido Exitoso (Stock Disponible)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

🛒 PROCESANDO PEDIDO #ORD-1234567890-1
   ...
✅ Pedido #ORD-1234567890-1 PROCESADO EXITOSAMENTE
...
```

---

## 🧪 Ejecución de Tests

### Ejecutar Todos los Tests

```bash
# Ejecutar todos los tests unitarios
docker-compose exec app mvn test
```

Salida esperada:

```
[INFO] Running com.education.di.services.OrderProcessorTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Ver Reportes de Tests

Maven genera reportes de tests en `target/surefire-reports/`:

```bash
# Listar los reportes generados
docker-compose exec app ls -la target/surefire-reports/

# Ver un reporte específico
docker-compose exec app cat target/surefire-reports/OrderProcessorTest.txt
```

### Ejecutar un Test Específico

```bash
# Ejecutar solo un test específico
docker-compose exec app mvn test -Dtest=OrderProcessorTest#shouldProcessOrderSuccessfullyWhenStockIsSufficient
```

### Ejecutar Tests con Verbose

```bash
# Ver más detalles de la ejecución de tests
docker-compose exec app mvn test -X
```

---

## 📊 Flujo de Datos

### Diagrama de Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                      MainApp (Composition Root)             │
│  Ensambla las dependencias y crea OrderProcessor            │
└────────────────┬────────────────────────────────────────────┘
                 │
    ┌────────────┼────────────┐
    │            │            │
    ▼            ▼            ▼
┌─────────┐  ┌──────────┐  ┌─────────────────┐
│Implement│  │Implement │  │ OrderProcessor  │
│Inventory│  │ Notifica │  │ (Lógica de      │
│Service  │  │ Service  │  │  Negocio)       │
│         │  │          │  └─────────────────┘
└─────────┘  └──────────┘           │
  (BD)         (Email)              │
                                    │
                    ┌───────────────┼───────────────┐
                    │               │               │
                    ▼               ▼               ▼
              checkStock()   reserveStock()   notifyCustomer()
```

### Flujo Detallado del Procesamiento de un Pedido

```
1. MainApp ensambla dependencias:
   └─> new DatabaseInventoryService()  → inventoryService
   └─> new EmailNotificationService() → notificationService
   └─> new OrderProcessor(inventoryService, notificationService)

2. Usuario pide: processOrder("PROD-001", 5, "cliente@email.com")

3. OrderProcessor procesa el pedido:
   
   3.1. Verifica stock (DELEGA a InventoryService):
       └─> inventoryService.checkStock("PROD-001", 5)
           └─> Consulta base de datos simulada
               └─> Stock disponible: 50 >= 5 ✅
               └─> Retorna: true
   
   3.2. Si hay stock:
       └─> inventoryService.reserveStock("PROD-001", 5)
           └─> Actualiza base de datos: 50 - 5 = 45
       └─> notificationService.notifyCustomer(
                "cliente@email.com",
                "✅ Pedido Confirmado",
                "Su pedido ha sido confirmado..."
            )
           └─> Simula envío de email
               └─> Imprime en consola
       └─> Retorna: true (pedido procesado exitosamente)
   
   3.3. Si NO hay stock:
       └─> notificationService.notifyCustomer(
                "cliente@email.com",
                "❌ Stock Insuficiente",
                "Lamentamos informarle..."
            )
       └─> Retorna: false (pedido rechazado)
```

### Flujo en Tests Unitarios

```
1. Test setup (@BeforeEach):
   └─> Mockito.mock(InventoryService.class)       → inventoryService
   └─> Mockito.mock(NotificationService.class)    → notificationService
   └─> new OrderProcessor(inventoryService, notificationService)

2. Configuramos comportamiento de mocks (GIVEN):
   └─> when(inventoryService.checkStock("PROD-001", 5)).thenReturn(true)

3. Ejecutamos el método a probar (WHEN):
   └─> orderProcessor.processOrder("PROD-001", 5, "cliente@email.com")
       └─> verifica que checkStock retorna true ✅
       └─> llama a reserveStock(...)
       └─> llama a notifyCustomer(...)

4. Verificamos resultados (THEN):
   └─> assertTrue(result, "Debería retornar true")
   └─> verify(inventoryService, times(1)).checkStock("PROD-001", 5)
   └─> verify(inventoryService, times(1)).reserveStock("PROD-001", 5)
   └─> verify(notificationService, times(1)).notifyCustomer(...)
   └─> verify(notificationService, never()).notifyAdmin(...)

NOTA: No hay base de datos real ni emails enviados. Todo son mocks.
```

---

## 📚 Conceptos Clave

### 1. Constructor Injection

Es la forma más robusta de inyección de dependencias.

**Características:**
- ✅ Dependencias son inmutables (`final`)
- ✅ No pueden ser `null` (si validamos en el constructor)
- ✅ Obligatorias (no pueden olvidarse)
- ✅ Fácil de entender (visibles en el constructor)
- ✅ Thread-safe (una vez establecidas, no cambian)

### 2. Interfaces vs Implementaciones

**Interfaces (Abstracciones):**
- Definen el contrato (qué se puede hacer)
- No tienen implementación (cómo se hace)
- Permiten polimorfismo

**Implementaciones (Concretas):**
- Implementan el contrato definido por la interfaz
- Definen el comportamiento concreto
- Pueden ser intercambiadas

### 3. Composition Root

Es el lugar donde se ensamblan todas las dependencias de la aplicación.

**En este proyecto:**
- `MainApp.java` (método `main`) es el Composition Root
- Decide qué implementaciones usar
- Crea y conecta todos los objetos

**En frameworks DI:**
- Spring: Clases `@Configuration` o `@SpringBootApplication`
- Guice: Clases que extienden `AbstractModule`
- CDI: Clases con `@Produces` y `@ApplicationScoped`

### 4. Mocking en Tests

**¿Qué es un Mock?**
Un objeto simulado que imita el comportamiento de una dependencia real.

**¿Para qué sirve?**
- Simular el comportamiento de dependencias
- Evitar efectos secundarios (no usar BD real, no enviar emails)
- Controlar respuestas (cada test configura su propio comportamiento)
- Verificar interacciones (qué métodos se llamaron, con qué parámetros)

**Ejemplo con Mockito:**

```java
// Crear un mock
InventoryService mockInventory = Mockito.mock(InventoryService.class);

// Configurar comportamiento (stubbing)
when(mockInventory.checkStock("PROD-001", 5))
    .thenReturn(true);

// Usar el mock
OrderProcessor processor = new OrderProcessor(mockInventory, ...);
processor.processOrder("PROD-001", 5, "email@example.com");

// Verificar que se llamó el método
verify(mockInventory, times(1)).checkStock("PROD-001", 5);
```

### 5. TDD (Test Driven Development)

Metodología de desarrollo donde los tests se escriben ANTES del código.

**Ciclo Red-Green-Refactor:**

1. 🔴 **RED**: Escribir un test que falla (el código aún no existe)
2. 🟢 **GREEN**: Escribir el código mínimo para que el test pase
3. 🔄 **REFACTOR**: Mejorar el código sin cambiar el comportamiento

**Beneficios:**
- Código más limpio y mantenible
- Mejor diseño (pensamos en el uso antes de implementar)
- Cobertura de tests cercana al 100%
- Seguridad al refactorizar (los tests detectan regresiones)
- Documentación viva (los tests muestran cómo usar el código)

---

## 🎓 Lecciones Clave para Estudiantes

1. **Desacoplamiento:** Las clases no deberían crear sus propias dependencias. Pídelas desde fuera.
2. **Abstracción:** Depende de interfaces, no de implementaciones concretas.
3. **Inmutabilidad:** Usa `final` en las dependencias inyectadas por constructor.
4. **Probabilidad:** El código con DI es mucho más fácil de probar con mocks.
5. **Flexibilidad:** Cambiar implementaciones es trivial cuando usas DI.
6. **SOLID:** DI facilita el cumplimiento de principios SOLID, especialmente DIP y SRP.
7. **Testing:** Los tests unitarios deben ser rápidos, deterministas y_sin efectos secundarios.

---

## 🤝 Contribuciones

Este es un proyecto educativo. Las contribuciones son bienvenidas, especialmente:

- Más ejemplos de implementaciones
- Casos de uso adicionales
- Mejoras en los comentarios y documentación
- Ejemplos de integración con frameworks DI (Spring, Guice)

---

## 📄 Licencia

Este proyecto es puramente educativo. Siéntete libre de usarlo para enseñar y aprender.

---

## 📞 Soporte

Para preguntas o sugerencias, por favor abre un issue en el repositorio de GitHub.

---

## ✨ Recursos Adicionales

- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)
- [Dependency Injection Pattern](https://en.wikipedia.org/wiki/Dependency_injection)
- [Google Guice](https://github.com/google/guice)
- [Spring Framework](https://spring.io/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)

---

**¡Feliz aprendizaje! 🎓**