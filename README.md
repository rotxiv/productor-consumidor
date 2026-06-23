# Buscador de Archivos - Patrón Productor-Consumidor

## Descripción del Proyecto

Aplicación de escritorio desarrollada en Java que implementa el **patrón Productor-Consumidor** para realizar búsquedas de palabras en archivos de forma concurrente y eficiente. La interfaz gráfica permite al usuario seleccionar una carpeta, ingresar una palabra clave y obtener un listado de archivos que contienen esa palabra.

### Características Principales

- **Interfaz Gráfica (Swing):** Interfaz intuitiva con tablas para visualizar archivos procesados y coincidencias encontradas
- **Concurrencia:** Implementa threading con productor-consumidor para procesar archivos de manera paralela
- **Monitoreo:** Sincronización segura entre hilos mediante la clase `Monitor`
- **Búsqueda Inteligente:** Marca archivos procesados y muestra coincidencias en tiempo real
- **Gestión de Estado:** Permite realizar nuevas búsquedas sin recargar la carpeta

## Estructura del Proyecto

```
├── src/
│   ├── App.java                  # Punto de entrada inicial
│   ├── business/
│   │   ├── Consumer.java         # Hilo consumidor que busca palabras en archivos
│   │   ├── FileListListener.java # Interfaz para notificaciones
│   │   ├── Monitor.java          # Sincronización entre productor y consumidor
│   │   └── Producer.java         # Hilo productor que genera listas de archivos
│   ├── data/
│   │   └── FolderScanner.java    # Escaneo recursivo de carpetas
│   └── presentation/
│       └── Principal.java        # Interfaz gráfica principal
├── bin/                          # Archivos compilados
├── lib/                          # Dependencias externas
└── README.md                     # Este archivo
```

## Componentes Principales

### Producer (Productor)
- Lee recursivamente una carpeta y sus subcarpetas
- Genera listas de archivos en batches
- Notifica al listener cuando produce nuevos archivos
- Marca en la tabla `tablaRutas` que los archivos han sido procesados

### Consumer (Consumidor)
- Busca una palabra clave en los archivos producidos
- Filtra archivos que contienen la palabra
- Notifica coincidencias en tiempo real a través del listener
- Actualiza la tabla `tablaCoincidencias`

### Monitor
- Sincroniza el acceso a la cola de archivos
- Evita condiciones de carrera entre productor y consumidor
- Gestiona el estado de finalización del proceso

### Principal (UI)
- Interfaz gráfica con dos tablas principales:
  - **Tabla de Rutas:** Muestra archivos con estado de procesamiento
  - **Tabla de Coincidencias:** Muestra archivos que contienen la palabra buscada
- Botones de control:
  - Seleccionar Carpeta
  - Iniciar Búsqueda
  - Nueva Búsqueda (resetea marcaciones)
  - Borrar Todo (limpia todo)

## Requisitos

- **Java 17 o superior**
- **JDK OpenJDK 17.0.2** (recomendado)

## Compilación

Desde la raíz del proyecto, compilar todos los archivos `.java`:

```bash
javac -d bin src/**/*.java
```

O con PowerShell:

```powershell
& 'C:\OpenJDK\jdk-17.0.2\bin\javac.exe' -d bin @(Get-ChildItem -Path src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
```

## Ejecución

### Opción 1: Ejecutar Principal (Interfaz Gráfica)

```bash
java -cp bin presentation.Principal
```

### Opción 2: Ejecutar App (Versión de consola)

```bash
java -cp bin App
```

## Uso de la Aplicación

1. **Seleccionar Carpeta:** Haz clic en "Seleccionar Carpeta" y elige un directorio
2. **Ingresa Palabra:** Escribe la palabra que deseas buscar
3. **Iniciar Búsqueda:** Haz clic en "Iniciar Búsqueda"
4. **Observar Resultados:**
   - La tabla izquierda muestra los archivos procesados (columna "Procesado" = TRUE)
   - La tabla derecha muestra los archivos que contienen la palabra
5. **Nueva Búsqueda:** Haz clic en "Nueva Búsqueda" para cambiar la palabra sin recargar carpeta
6. **Borrar Todo:** Limpia completamente todas las tablas y la carpeta seleccionada

## Patrón Productor-Consumidor

El proyecto implementa un patrón clásico de programación concurrente:

- **Productor:** Lee archivos y los añade a una cola compartida
- **Consumidor:** Procesa archivos de la cola, buscando la palabra clave
- **Monitor:** Garantiza acceso sincronizado a la cola mediante locks y condiciones

### Ventajas

- Desacoplamiento entre generación y procesamiento de archivos
- Mejor utilización de recursos (ambos hilos trabajan en paralelo)
- Escalabilidad (fácil agregar múltiples consumidores)

## Notas de Desarrollo

- Los archivos se procesan de forma relativa a la carpeta raíz seleccionada
- Las búsquedas diferencian entre directorios (sin procesamiento) y archivos (procesados)
- La interfaz se actualiza en el EDT (Event Dispatch Thread) para evitar problemas de concurrencia
- El proyecto usa `SwingUtilities.invokeLater()` para actualizar la UI de forma segura

## Autor

Proyecto desarrollado como parte del curso de **Sistemas Operativos** - Patrón Productor-Consumidor

## Licencia

Este proyecto es de código abierto y disponible bajo licencia MIT.
