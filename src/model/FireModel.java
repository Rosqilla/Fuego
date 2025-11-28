package model;

import java.util.Random;

/**
 * Modelo del fuego que mantiene el array bidimensional de temperaturas
 * y gestiona la lógica de propagación del calor y generación de chispas.
 */
public class FireModel {
    private final int fireWidth;
    private final int fireHeight;
    private final int fireHeightBuffer; // Alto con buffer extra para propagación
    private final int sizeBuffer;
    private final int[] pixelTemperature;
    private final int[] copyPixelTemperature; // Copia para evitar efecto cortina
    private final int[] coolingBuffer; // Buffer de enfriamiento (doble tamaño para scroll)
    private int coolingOffset; // Offset para el scroll del enfriamiento
    private final Random random;
    
    public static final int MAX_TEMPERATURE = 1023;
    public static final int MIN_TEMPERATURE = 0;
    
    /**
     * Constructor del modelo de fuego
     * @param width Ancho del fuego (número de columnas)
     * @param height Alto del fuego (número de filas)
     */
    public FireModel(int width, int height) {
        this.fireWidth = width;
        this.fireHeight = height;
        this.fireHeightBuffer = height + 5; // Buffer extra de 5 filas para propagación suave
        this.sizeBuffer = width * fireHeightBuffer;
        this.pixelTemperature = new int[sizeBuffer];
        this.copyPixelTemperature = new int[sizeBuffer];
        this.coolingBuffer = new int[2 * sizeBuffer]; // Doble tamaño para permitir scroll circular
        this.random = new Random();
        
        // Inicializar todo a 0
        initializeToZero();
        
        // Generar buffer de enfriamiento suavizado
        generateCoolingBuffer();
        
        this.coolingOffset = 0;
    }
    
    /**
     * Inicializa todas las temperaturas a 0
     */
    private void initializeToZero() {
        for (int i = 0; i < pixelTemperature.length; i++) {
            pixelTemperature[i] = 0;
        }
    }
    
    /**
     * Genera el buffer de enfriamiento aleatorio, lo suaviza horizontalmente y añade puntos fríos.
     * Este buffer se aplica de forma circular para simular turbulencias naturales.
     */
    private void generateCoolingBuffer() {
        // Generar valores aleatorios de enfriamiento moderado
        for (int i = 0; i < sizeBuffer; i++) {
            // 1/7 de probabilidad de tener enfriamiento entre 60 y 130
            coolingBuffer[i] = random.nextInt(7) == 0 ? 60 + random.nextInt(70) : 0;
            coolingBuffer[i + sizeBuffer] = coolingBuffer[i]; // Duplicar para scroll circular
        }
        // Suavizar el buffer con 20 pasadas de media aritmética horizontal
        smoothBuffer(coolingBuffer, fireWidth, 20);
        
        // Añadir puntos fríos aleatorios
        addColdSpots();
    }
    
    /**
     * Suaviza un buffer aplicando media aritmética de vecinos horizontales.
     * Promedia cada píxel solo con sus vecinos izquierda y derecha (sin vertical).
     * @param buffer Buffer a suavizar
     * @param width Ancho del buffer en píxeles
     * @param passes Número de pasadas de suavizado a aplicar
     */
    private void smoothBuffer(int[] buffer, int width, int passes) {
        int[] tempBuffer = new int[buffer.length];
        int[] delta = {0, -1, 1}; // Solo horizontal: centro, izquierda, derecha
        
        while (passes > 0) {
            System.arraycopy(buffer, 0, tempBuffer, 0, buffer.length);
            
            for (int i = 0; i < buffer.length; i++) {
                int count = 0;
                int sum = 0;
                
                for (int j = 0; j < delta.length; j++) {
                    if ((i + delta[j] >= 0) && (i + delta[j] < buffer.length)) {
                        sum += tempBuffer[i + delta[j]];
                        count++;
                    }
                }
                buffer[i] = sum / count;
            }
            passes--;
        }
    }
    
    /**
     * Añade puntos fríos aleatorios al buffer de enfriamiento.
     * Estos puntos simulan zonas de mayor enfriamiento de forma natural.
     */
    private void addColdSpots() {
        int numColdSpots = sizeBuffer / 50; // Aproximadamente 2% de puntos fríos
        
        for (int spot = 0; spot < numColdSpots; spot++) {
            int centerIndex = random.nextInt(sizeBuffer);
            int radius = random.nextInt(3) + 2; // Radio entre 2 y 4 píxeles
            int intensity = 100 + random.nextInt(80); // Intensidad entre 100 y 180
            
            // Aplicar punto frío en área circular
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (dx * dx + dy * dy <= radius * radius) {
                        int x = (centerIndex % fireWidth) + dx;
                        int y = (centerIndex / fireWidth) + dy;
                        
                        if (x >= 0 && x < fireWidth && y >= 0 && y < fireHeightBuffer) {
                            int index = y * fireWidth + x;
                            if (index >= 0 && index < sizeBuffer) {
                                float distance = (float)Math.sqrt(dx * dx + dy * dy);
                                float factor = 1.0f - (distance / radius);
                                int cooling = (int)(intensity * factor);
                                coolingBuffer[index] = Math.max(coolingBuffer[index], cooling);
                                coolingBuffer[index + sizeBuffer] = coolingBuffer[index];
                            }
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Genera la fuente de calor en la base del fuego.
     * Rellena las últimas 2 filas con bloques aleatorios de temperatura máxima o cero,
     * simulando una base de fuego irregular y realista.
     */
    public void generateSparks() {
        // Rellenar las dos últimas filas del buffer con bloques aleatorios
        int i = sizeBuffer - 2 * fireWidth;
        
        while (i < sizeBuffer) {
            // 80% de probabilidad de estar encendido (temperatura máxima), 20% apagado
            int temp = random.nextInt(5) == 0 ? 0 : MAX_TEMPERATURE;
            
            // Repetir este valor entre 1 y 5 píxeles consecutivos para crear bloques
            int repeat = random.nextInt(5) + 1;
            
            while (i < sizeBuffer && repeat > 0) {
                copyPixelTemperature[i] = temp;
                repeat--;
                i++;
            }
        }
    }
    
    /**
     * Recalcula las temperaturas del fuego aplicando tres efectos:
     * 1. Propagación del calor mediante fórmula ponderada de vecinos
     * 2. Enfriamiento progresivo mediante buffer suavizado con scroll
     * 3. Convección (movimiento ascendente del calor)
     */
    public void recalculateTemperatures() {
        // Procesar cada punto del buffer (excepto bordes)
        for (int i = fireWidth + 1; i < sizeBuffer - fireWidth - 1; i++) {
            // Verificar límites del array
            if (i + fireWidth >= copyPixelTemperature.length) {
                break;
            }
            
            // PASO 1: PROPAGACIÓN - Fórmula ponderada de vecinos con atenuación
            double temp = (
                copyPixelTemperature[i - 1] * 1.2D + 
                copyPixelTemperature[i] * 1.5D + 
                copyPixelTemperature[i + 1] * 1.2D + 
                copyPixelTemperature[i + fireWidth - 1] * 0.7D + 
                copyPixelTemperature[i + fireWidth] * 0.7D + 
                copyPixelTemperature[i + fireWidth + 1] * 0.7D
            ) / 6.2 - 1.5D;
            
            int p = (int) temp;
            
            // PASO 2: ENFRIAMIENTO - Restar valor del buffer de enfriamiento suavizado
            // El coolingBuffer tiene doble tamaño para permitir scroll circular
            int coolingIndex = (i + coolingOffset) % (2 * sizeBuffer);
            p -= coolingBuffer[coolingIndex];
            
            // Limitar al rango válido de temperatura
            if (p < 0) {
                p = 0;
            } else if (p > MAX_TEMPERATURE) {
                p = MAX_TEMPERATURE;
            }
            
            // PASO 3: CONVECCIÓN - Mover el calor una fila hacia arriba
            pixelTemperature[i - fireWidth] = p;
        }
        
        // Scroll del buffer de enfriamiento (1 línea por ciclo)
        coolingOffset += fireWidth;
        coolingOffset %= sizeBuffer;
        
        // Copiar para el siguiente ciclo
        System.arraycopy(pixelTemperature, 0, copyPixelTemperature, 0, sizeBuffer);
    }
    
    /**
     * Actualiza un frame completo: genera chispas y recalcula temperaturas
     */
    public void updateFrame() {
        generateSparks();
        recalculateTemperatures();
    }
    
    /**
     * Obtiene el array completo de temperaturas
     */
    public int[] getPixelTemperature() {
        return pixelTemperature;
    }
    
    public int getFireWidth() {
        return fireWidth;
    }
    
    public int getFireHeight() {
        return fireHeight;
    }
}
