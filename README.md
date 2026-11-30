# FotoExpress Student Rental 📷

Aplicación de consola en **Java 21** para la gestión del alquiler de cámaras analógicas a estudiantes universitarios, desarrollada bajo los principios de la **Programación Orientada a Objetos (POO)**.

---

## 1. Objetivo del Proyecto

El objetivo principal es implementar un sistema integral de alquiler de equipos fotográficos analógicos que permita registrar estudiantes, marcas, tiendas de servicio técnico, cámaras y películas compatibles, así como controlar los préstamos, devoluciones y la aplicación automática de penalizaciones ante devoluciones fuera de plazo.

El diseño y desarrollo demuestra los siguientes conceptos fundamentales de POO:
- **Clases y Objetos**: Modelado del dominio del problema en entidades autocontenidas.
- **Encapsulamiento**: Modificadores de acceso `private` en atributos con métodos accesores (`getters`/`setters`) y métodos de comportamiento público con validaciones.
- **Herencia**: Jerarquía de clases con `Persona` como superclase y `Estudiante` como subclase utilizando `super()`.
- **Constructores**: Inicialización segura y validada de atributos en todas las entidades.
- **Asociaciones entre Clases**: Relaciones entre `Camara`, `Marca`, `TiendaServicioTecnico`, `Pelicula`, `Estudiante` y `Alquiler`.
- **Enumeraciones (`enum`)**: Tipos estrictos para `SensibilidadISO` (50, 100, 200, 400, 800, 1600), `FormatoPelicula` (35mm, 110mm) y `EstadoAlquiler` (ACTIVO, FINALIZADO).
- **Colecciones (`List`, `ArrayList`)**: Manipulación de colecciones en memoria con encapsulamiento de vistas inmodificables.
- **Manejo de Fechas con la API de `java.time`**: Uso riguroso de `LocalDate` y `ChronoUnit` para el cálculo de días y meses.
- **Validaciones y Control de Excepciones**: Validación de entradas y control de reglas de negocio (`IllegalArgumentException`, `IllegalStateException`).

---

## 2. Funcionalidades del Sistema

1. **Gestión de Estudiantes**:
   - Registro de estudiantes con nombre, RUT único y universidad.
   - Consulta de estado (con alquiler activo, penalizado o habilitado).
2. **Gestión de Tiendas y Marcas**:
   - Registro de tiendas de servicio técnico con nombre y dirección.
   - Registro de marcas vinculadas a una tienda técnica.
   - Navegación de asociaciones: consulta de la dirección de la tienda técnica asignada a través de la marca de una cámara.
3. **Gestión de Cámaras y Películas**:
   - Registro de cámaras analógicas con marca, modelo, indicador de flash y control de disponibilidad.
   - Registro de películas fotográficas con marca, nombre, sensibilidad ISO permitida (50 a 1600) y formato (35mm o 110mm).
   - Asociación N a M: una cámara admite múltiples películas compatibles y una película puede ser compatible con múltiples cámaras.
   - Consulta de cámaras disponibles con detalle de películas compatibles y datos del servicio técnico.
4. **Control de Alquileres**:
   - Cada estudiante puede tener como máximo **1 alquiler activo**.
   - Cada alquiler corresponde a **1 sola cámara**.
   - Las cámaras alquiladas quedan automáticamente no disponibles para otros estudiantes.
   - Conservación íntegra del historial de alquileres (activos y finalizados).
5. **Control de Devoluciones y Penalizaciones**:
   - Plazo máximo estándar de alquiler: **8 días**.
   - Al devolver la cámara, se actualiza la disponibilidad de la cámara (queda disponible) y se libera el alquiler activo del estudiante.
   - **Devolución a tiempo ($\le 8$ días)**: no genera sanciones.
   - **Devolución con retraso ($> 8$ días)**: genera una **penalización automática de 3 meses**.
   - Durante la penalización, el estudiante está bloqueado y no puede alquilar.
   - Una vez cumplida la fecha de término de la penalización, el estudiante vuelve a estar automáticamente habilitado.

---

## 3. Estructura de Paquetes y Archivos

```
src/
└── com/
    └── fotoexpress/
        ├── Main.java                        # Interfaz de consola y menú interactivo
        ├── PruebasSistema.java              # Suite de pruebas automatizadas de validación
        ├── modelo/
        │   ├── Persona.java                 # Clase base (Nombre, RUT)
        │   ├── Estudiante.java              # Subclase hereda de Persona (Universidad, alquiler activo, penalización)
        │   ├── Camara.java                  # Entidad Cámara (Marca, modelo, flash, disponibilidad, películas)
        │   ├── Pelicula.java                # Entidad Película (Marca, nombre, ISO, Formato)
        │   ├── Marca.java                   # Entidad Marca (Nombre, tienda técnica)
        │   ├── TiendaServicioTecnico.java   # Entidad Tienda Técnica (Nombre, dirección)
        │   ├── Alquiler.java                # Registro de alquiler (Estudiante, cámara, fechas, estado)
        │   └── Penalizacion.java            # Registro de sanción (Fechas inicio y término, motivo, vigencia)
        ├── enumeraciones/
        │   ├── SensibilidadISO.java         # Enum ISO (50, 100, 200, 400, 800, 1600)
        │   ├── FormatoPelicula.java         # Enum Formato (35mm, 110mm)
        │   └── EstadoAlquiler.java          # Enum Estado (ACTIVO, FINALIZADO)
        └── servicio/
            ├── SistemaAlquiler.java         # Lógica de negocio, gestión de colecciones y validaciones
            └── ResultadoDevolucion.java     # DTO informativo con el balance de la devolución
```

---

## 4. Reglas del Sistema

| Regla | Descripción |
| :--- | :--- |
| **Límite de alquiler por estudiante** | Máximo 1 cámara en alquiler activo por estudiante simultáneamente. |
| **Disponibilidad de cámara** | Una cámara prestada no puede prestarse a otro estudiante. |
| **Duración máxima del alquiler** | 8 días corridos desde la fecha de inicio (`ChronoUnit.DAYS.between(inicio, devolucion) <= 8`). |
| **Cálculo de penalización** | Si la duración supera los 8 días (`dias > 8`), se aplica una sanción de 3 meses (`fechaDevolucion.plusMonths(3)`). |
| **Restricción de sanción** | Un estudiante con sanción vigente no puede solicitar nuevos alquileres. |
| **Rehabilitación automática** | Una vez alcanzada la fecha de término de la penalización, el estudiante queda nuevamente habilitado. |
| **Liberación al devolver** | La devolución libera la cámara (queda disponible) y remueve el alquiler activo del estudiante. |
| **Historial** | Todos los alquileres quedan registrados permanentemente en el historial. |

---

## 5. Cómo Ejecutar la Aplicación desde Eclipse

1. **Abrir Eclipse IDE**.
2. Ir a **File -> Open Projects from File System...** (o importar el workspace existente).
3. Seleccionar la carpeta `/home/ernesto/eclipse-workspace/FotoExpressStudentRental`.
4. Verificar que el JRE del proyecto sea **JavaSE-21** (configurado en `.classpath`).
5. En el explorador de paquetes (`Package Explorer`):
   - Desplegar `src -> com.fotoexpress`.
   - Clic derecho sobre `Main.java` -> **Run As -> Java Application**.
6. Para ejecutar la suite de pruebas unitarias y de validación de escenarios:
   - Clic derecho sobre `PruebasSistema.java` -> **Run As -> Java Application**.

### Ejecución desde Terminal (opcional)

```bash
# Compilar todo el proyecto:
javac -d bin -sourcepath src src/com/fotoexpress/Main.java src/com/fotoexpress/PruebasSistema.java

# Ejecutar la aplicación interactiva:
java -cp bin com.fotoexpress.Main

# Ejecutar la suite de pruebas automatizadas:
java -cp bin com.fotoexpress.PruebasSistema
```

---

## 6. Ejemplos de Uso

### A. Carga de Datos Inicial
El sistema se inicia automáticamente con datos precargados para pruebas:
- **Tiendas**: "Taller Óptico Central" (Santiago), "Servicio Fotográfico Costa" (Valparaíso).
- **Marcas**: Canon, Nikon, Pentax, Olympus, Kodak, Fujifilm.
- **Cámaras**:
  - Canon AE-1 Program (Flash: Sí, Películas 35mm).
  - Nikon FM2 (Flash: Sí, Películas 35mm).
  - Pentax Auto 110 (Flash: No, Películas 110mm).
  - Olympus OM-10 (Flash: Sí, Películas 35mm).
- **Estudiantes**:
  - Camila Soto (RUT: 19.876.543-2, Univ. de Chile).
  - Ignacio Rojas (RUT: 20.123.456-7, Pontificia Univ. Católica).
  - Valentina Silva (RUT: 21.345.678-9, Univ. de Santiago).

### B. Registrar un Alquiler
1. Seleccionar la opción `7` en el menú principal.
2. Ingresar el RUT del estudiante (ej. `19.876.543-2`).
3. Ingresar el ID de la cámara disponible (ej. `1`).
4. Ingresar la fecha de inicio o presionar `ENTER` para usar la fecha actual.
5. El sistema confirma la creación del alquiler con ID #1 e indica el plazo límite de 8 días.

### C. Devolución a Tiempo (Sin Penalización)
1. Seleccionar la opción `8` en el menú principal.
2. Ingresar el RUT del estudiante (`19.876.543-2`).
3. Ingresar la fecha de devolución dentro de los 8 días posteriores al inicio.
4. El sistema notifica:
   ```
   Devolución registrada a tiempo. Días transcurridos: 7 (dentro del plazo de 8 días). No se aplican penalizaciones.
   Cámara devuelta: AE-1 Program (ID: 1)
   Estado de disponibilidad de la cámara: Disponible
   Estado de alquiler del estudiante: Sin alquiler activo
   ```

### D. Devolución Tardía (Con Penalización de 3 Meses)
1. Si un estudiante devuelve la cámara tras 14 días (ej. Alquiler: 2026-11-01, Devolución: 2026-11-15):
2. El sistema calcula `14 días > 8 días` y notifica:
   ```
   Devolución registrada con retraso. Días transcurridos: 14 (máximo: 8 días).
   Se ha aplicado una PENALIZACIÓN de 3 meses, desde 2026-11-15 hasta el 2027-02-15.
   [!] ADVERTENCIA: El estudiante no podrá realizar nuevos préstamos hasta: 2027-02-15
   ```
3. Si el estudiante intenta volver a alquilar antes del `2027-02-15`, el sistema denegará la operación indicando la vigencia de la sanción.
