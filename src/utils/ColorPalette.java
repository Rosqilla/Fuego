package utils;

import model.ColorTemperature;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Gestiona la paleta de colores del fuego.
 * Crea una paleta procedural interpolando entre colores target definidos.
 */
public class ColorPalette {
    private final ArrayList<ColorTemperature> palette;
    private final int maxTemperature;
    
    /**
     * Constructor que crea una paleta con colores target predefinidos
     * @param maxTemp Temperatura máxima (normalmente 1023)
     */
    public ColorPalette(int maxTemp) {
        this.maxTemperature = maxTemp;
        this.palette = new ArrayList<>();
        createDefaultPalette();
    }
    
    /**
     * Crea la paleta por defecto con colores realistas de fuego
     */
    private void createDefaultPalette() {
        ArrayList<ColorTemperature> targetColors = new ArrayList<>();
        
        // Definir colores target (negro -> rojo intenso -> naranja brillante -> amarillo -> blanco)
        targetColors.add(new ColorTemperature(0, 0, 0, 0));           // Negro (sin fuego)
        targetColors.add(new ColorTemperature(50, 20, 0, 0));         // Casi negro
        targetColors.add(new ColorTemperature(120, 80, 0, 0));        // Rojo muy oscuro
        targetColors.add(new ColorTemperature(200, 140, 0, 0));       // Rojo oscuro
        targetColors.add(new ColorTemperature(300, 200, 0, 0));       // Rojo
        targetColors.add(new ColorTemperature(400, 255, 0, 0));       // Rojo brillante
        targetColors.add(new ColorTemperature(500, 255, 60, 0));      // Rojo-Naranja
        targetColors.add(new ColorTemperature(600, 255, 100, 0));     // Naranja
        targetColors.add(new ColorTemperature(700, 255, 140, 0));     // Naranja brillante
        targetColors.add(new ColorTemperature(800, 255, 180, 0));     // Naranja-Amarillo
        targetColors.add(new ColorTemperature(900, 255, 220, 50));    // Amarillo-Naranja
        targetColors.add(new ColorTemperature(1000, 255, 255, 100));  // Amarillo
        targetColors.add(new ColorTemperature(1023, 255, 255, 200));  // Amarillo claro (máximo calor)
        
        generateProceduralPalette(targetColors);
    }
    
    /**
     * Genera la paleta completa interpolando entre los colores target (para constructor personalizado)
     */
    private void generateProceduralPalette(ArrayList<ColorTemperature> targetColors) {
        // Agregar el primer color
        palette.add(targetColors.get(0));
        
        // Interpolar entre cada par de colores target consecutivos
        for (int i = 0; i < targetColors.size() - 1; i++) {
            ColorTemperature startColor = targetColors.get(i);
            ColorTemperature endColor = targetColors.get(i + 1);
            
            int startTemp = startColor.getTemperature();
            int endTemp = endColor.getTemperature();
            
            // Interpolar colores entre start y end (sin incluir el primero que ya está)
            for (int temp = startTemp + 1; temp <= endTemp; temp++) {
                float ratio = (float)(temp - startTemp) / (float)(endTemp - startTemp);
                
                int r = interpolate(startColor.getColor().getRed(), endColor.getColor().getRed(), ratio);
                int g = interpolate(startColor.getColor().getGreen(), endColor.getColor().getGreen(), ratio);
                int b = interpolate(startColor.getColor().getBlue(), endColor.getColor().getBlue(), ratio);
                
                palette.add(new ColorTemperature(temp, r, g, b));
            }
        }
        
        // Ordenar la paleta por temperatura
        Collections.sort(palette);
    }
    
    /**
     * Interpola linealmente entre dos valores
     */
    private int interpolate(int start, int end, float ratio) {
        return (int)(start + (end - start) * ratio);
    }
    
    /**
     * Obtiene el color correspondiente a una temperatura específica
     * Usa búsqueda binaria para eficiencia
     */
    public Color getColorForTemperature(int temperature) {
        // Asegurar que la temperatura está en rango válido
        if (temperature <= 0) {
            return palette.get(0).getColor();
        }
        if (temperature >= maxTemperature) {
            return palette.get(palette.size() - 1).getColor();
        }
        
        // Búsqueda binaria del color exacto o más cercano
        int index = binarySearch(temperature);
        
        if (index >= 0) {
            // Encontrado exactamente
            return palette.get(index).getColor();
        } else {
            // No encontrado exactamente, usar el más cercano
            int insertionPoint = -(index + 1);
            if (insertionPoint >= palette.size()) {
                return palette.get(palette.size() - 1).getColor();
            }
            return palette.get(insertionPoint).getColor();
        }
    }
    
    /**
     * Búsqueda binaria de temperatura en la paleta
     */
    private int binarySearch(int temperature) {
        int low = 0;
        int high = palette.size() - 1;
        
        while (low <= high) {
            int mid = (low + high) >>> 1;
            int midTemp = palette.get(mid).getTemperature();
            
            if (midTemp < temperature) {
                low = mid + 1;
            } else if (midTemp > temperature) {
                high = mid - 1;
            } else {
                return mid; // Encontrado
            }
        }
        return -(low + 1); // No encontrado
    }
}
