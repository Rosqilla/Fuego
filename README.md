# Proyecto Fuego - Chimenea en Java

Simulación realista de fuego en una chimenea con fondo de imagen y sistema de enfriamiento avanzado.

## Características

- **Array bidimensional de temperaturas**: Cada píxel tiene su propia temperatura (0-1023)
- **Sistema de chispas**: Generación aleatoria de bloques en la base del fuego (80% encendido, 20% apagado)
- **Propagación realista del calor**: Promedio ponderado de vecinos con convección ascendente
- **Buffer de enfriamiento**: Sistema de enfriamiento aleatorio con suavizado horizontal y puntos fríos
- **Transparencia según temperatura**: El fuego se transparenta según el calor, revelando la chimenea
- **Imagen de fondo**: Chimenea.jpg integrada con el fuego superpuesto
- **Paleta de colores procedural**: Interpolación RGB entre 13 colores target
- **Arquitectura MVC limpia**: Separación entre modelo, vista y controlador

## Estructura del Proyecto

```
Fuego 8.0/
├── src/
│   ├── Main.java                      # Punto de entrada (limpio, solo inicialización)
│   ├── model/
│   │   ├── ColorTemperature.java      # DTO para color-temperatura
│   │   └── FireModel.java             # Modelo del fuego con propagación y enfriamiento
│   ├── view/
│   │   ├── FirePanel.java             # Panel de renderizado con transparencia
│   │   └── FireWindow.java            # Ventana principal
│   ├── controller/
│   │   └── FireController.java        # Controlador con configuración y loop de animación
│   ├── utils/
│   │   └── ColorPalette.java          # Gestor de paleta de colores procedural
│   └── resources/
│       └── Chimenea.jpg               # Imagen de fondo (800×800)
```

## Cómo Funciona

### 3 Fases del Loop de Animación (60 FPS)

#### 1. **Generación de Chispas** (`generateSparks()`)
- Rellena las **últimas 2 filas** del buffer con temperatura
- 80% probabilidad → píxel encendido (1023)
- 20% probabilidad → píxel apagado (0)
- Se crean bloques aleatorios de 1-5 píxeles consecutivos
- Simula una base de fuego irregular

#### 2. **Recalculación de Temperaturas** (`recalculateTemperatures()`)

Para cada píxel (excepto bordes):

**PASO A - PROPAGACIÓN**: Promedio ponderado de 6 vecinos
```
temp = (
  izquierda × 1.2 +
  centro × 1.5 +
  derecha × 1.2 +
  abajo_izq × 0.7 +
  abajo_centro × 0.7 +
  abajo_derecha × 0.7
) / 6.2 - 1.5
```

**PASO B - ENFRIAMIENTO**: Buffer aleatorio suavizado
```
temp -= coolingBuffer[i + offset]
```
- Valores aleatorios: 60-130 (probabilidad 1/7)
- Suavizado **solo horizontal** (20 pasadas)
- **Puntos fríos** aleatorios (2% del buffer)
- Scroll circular para simular turbulencias

**PASO C - CONVECCIÓN**: Movimiento ascendente
```
pixelTemperature[i - fireWidth] = temp
```
- El resultado se escribe una fila **arriba**
- Simula el calor subiendo naturalmente

#### 3. **Actualización Visual** (`updateFire()`)
- Mapeo temperatura → color RGB (búsqueda binaria)
- Cálculo de transparencia: `alpha = min(255, temp×255/350)`
- Temperaturas bajas → transparente (se ve la chimenea)
- Temperaturas altas → opaco (fuego visible)
- Dibuja fondo + fuego con transparencia

### Paleta de Colores (13 Colores Target RGB)

Interpolación procedural entre:
```
   0: Negro (0, 0, 0)
  50: Casi negro (20, 0, 0)
 120: Rojo muy oscuro (80, 0, 0)
 200: Rojo oscuro (140, 0, 0)
 300: Rojo (200, 0, 0)
 400: Rojo brillante (255, 0, 0)
 500: Rojo-Naranja (255, 60, 0)
 600: Naranja (255, 100, 0)
 700: Naranja brillante (255, 140, 0)
 800: Naranja-Amarillo (255, 180, 0)
 900: Amarillo-Naranja (255, 220, 50)
1000: Amarillo (255, 255, 100)
1023: Amarillo claro (255, 255, 200)
```

## Compilación y Ejecución

### Requisitos
- Java 8 o superior
- Imagen `Chimenea.jpg` en `src/resources/` (800×800 píxeles)

### Opción 1: IDE (Recomendado)
1. Abrir el proyecto en VS Code / IntelliJ / Eclipse
2. Ejecutar `Main.java`

### Opción 2: Línea de Comandos

```powershell
# Compilar
cd "Fuego 8.0"
javac -d bin -sourcepath src src/Main.java

# Ejecutar
java -cp bin Main
```

**Nota**: La imagen se carga desde `src/resources/` en desarrollo o `/resources/` en el JAR compilado.

## Configuración

Los parámetros están en `FireController.java`:

```java
// Ventana
private static final int WINDOW_WIDTH = 800;
private static final int WINDOW_HEIGHT = 800;

// Fuego (resolución interna)
private static final int FIRE_WIDTH = 94;
private static final int FIRE_HEIGHT = 119;
private static final int PIXEL_SIZE = 4;        // Escalado de píxeles

// Posición del fuego
private static final int FIRE_X = 210;
private static final int FIRE_Y = 142;

// Animación
private static final int FRAME_DELAY = 17;      // ~60 FPS
```

## Personalización Avanzada

### 1. Cambiar Propagación del Calor

En `FireModel.java`, método `recalculateTemperatures()`:
```java
) / 6.2 - 1.5D;  // Cambiar el divisor (6.2) y atenuación (1.5)
```

### 2. Ajustar Enfriamiento

En `FireModel.java`, método `generateCoolingBuffer()`:
```java
coolingBuffer[i] = random.nextInt(7) == 0 ? 60 + random.nextInt(70) : 0;
// Cambiar: probabilidad (7), rango mínimo (60), rango (70)
```

### 3. Modificar Puntos Fríos

En `FireModel.java`, método `addColdSpots()`:
```java
int numColdSpots = sizeBuffer / 50;     // Cantidad (2%)
int radius = random.nextInt(3) + 2;     // Radio (2-4)
int intensity = 100 + random.nextInt(80); // Intensidad (100-180)
```

### 4. Cambiar Paleta de Colores

En `ColorPalette.java`, método `createDefaultPalette()`:
```java
targetColors.add(new ColorTemperature(temperatura, R, G, B));
```

### 5. Ajustar Transparencia

En `FirePanel.java`, método `updateFire()`:
```java
int alpha = Math.min(255, (temperature * 255) / 350);
// Cambiar 350 para más/menos transparencia
```

## Arquitectura

- **Main**: Punto de entrada limpio (solo inicialización)
- **FireController**: Configuración y coordinación del loop
- **FireModel**: Lógica de simulación del fuego
- **FirePanel**: Renderizado con transparencia
- **FireWindow**: Ventana Swing
- **ColorPalette**: Generación procedural de colores
- **ColorTemperature**: DTO inmutable

## Notas Técnicas

- Buffer de altura extra (+5 filas) para propagación suave
- Cooling buffer con scroll circular (doble tamaño)
- Suavizado solo horizontal (sin vertical) + puntos fríos
- Búsqueda binaria para lookup de colores (O(log n))
- Transparencia ARGB para superposición del fuego
