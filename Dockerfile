# Usamos una imagen base oficial con Maven y OpenJDK 17
# Esto asegura que todos los alumnos tengan las mismas herramientas,
# independientemente de su sistema operativo (Windows, Mac, Linux).
FROM maven:3.9-eclipse-temurin-17

# Establecemos el directorio de trabajo dentro del contenedor
WORKDIR /app

# Copiamos el archivo de configuración de Maven primero
# Esto permite que Docker haga caché de esta capa si pom.xml no cambia
# optimizando las reconstrucciones de imagen.
COPY pom.xml .

# NOTA IMPORTANTE: No copiamos el código fuente (src) aquí con COPY.
# En su lugar, usaremos un BIND MOUNT en docker-compose.yml.
# Esto permite que los cambios hechos en el IDE local se reflejen
# inmediatamente dentro del contenedor sin reconstruir la imagen.
# Es esencial para un flujo de desarrollo ágil y eficiente.

# Comando por defecto: Mantiene el contenedor vivo
# Usamos "tail -f /dev/null" en lugar de dejar el contenedor sin comando
# porque Docker requiere un proceso en ejecución para mantener el contenedor activo.
CMD ["tail", "-f", "/dev/null"]