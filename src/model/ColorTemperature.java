package model;

import java.awt.Color;

/**
 * DTO que representa un color asociado a una temperatura específica.
 * Usado para crear la paleta de colores del fuego.
 */
public class ColorTemperature implements Comparable<ColorTemperature> {
    private final int temperature;
    private final Color color;
    
    public ColorTemperature(int temperature, Color color) {
        this.temperature = temperature;
        this.color = color;
    }
    
    public ColorTemperature(int temperature, int r, int g, int b) {
        this.temperature = temperature;
        this.color = new Color(r, g, b);
    }
    
    public int getTemperature() {
        return temperature;
    }
    
    public Color getColor() {
        return color;
    }
    
    @Override
    public int compareTo(ColorTemperature other) {
        return Integer.compare(this.temperature, other.temperature);
    }
    
    @Override
    public String toString() {
        return "ColorTemperature{temp=" + temperature + ", color=RGB(" 
               + color.getRed() + "," + color.getGreen() + "," + color.getBlue() + ")}";
    }
}
