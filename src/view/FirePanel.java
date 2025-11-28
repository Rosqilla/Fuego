package view;

import model.FireModel;
import utils.ColorPalette;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.IOException;

/**
 * Panel que renderiza el fuego visualmente.
 * Dibuja cada píxel con el color correspondiente a su temperatura.
 */
public class FirePanel extends JPanel {
    private final FireModel fireModel;
    private final ColorPalette colorPalette;
    private final int pixelSize;
    private final int fireX;
    private final int fireY;
    private BufferedImage fireImage;
    private BufferedImage backgroundImage;
    
    /**
     * Constructor del panel de fuego
     * @param fireModel Modelo del fuego con las temperaturas
     * @param colorPalette Paleta de colores para mapear temperaturas
     * @param pixelSize Tamaño de cada píxel del fuego
     * @param fireX Posición X del fuego en el panel
     * @param fireY Posición Y del fuego en el panel
     * @param windowWidth Ancho total de la ventana
     * @param windowHeight Alto total de la ventana
     */
    public FirePanel(FireModel fireModel, ColorPalette colorPalette, int pixelSize, 
                     int fireX, int fireY, int windowWidth, int windowHeight) {
        this.fireModel = fireModel;
        this.colorPalette = colorPalette;
        this.pixelSize = pixelSize;
        this.fireX = fireX;
        this.fireY = fireY;
        
        setPreferredSize(new Dimension(windowWidth, windowHeight));
        setBackground(Color.BLACK);
        
        // Crear imagen buffer con soporte de transparencia
        fireImage = new BufferedImage(fireModel.getFireWidth(), 
                                       fireModel.getFireHeight(), 
                                       BufferedImage.TYPE_INT_ARGB);
        
        // Cargar imagen de fondo de la chimenea
        try {
            // Intentar cargar desde el classpath
            java.net.URL imageUrl = getClass().getResource("/resources/Chimenea.jpg");
            if (imageUrl != null) {
                backgroundImage = ImageIO.read(imageUrl);
                System.out.println("Imagen de chimenea cargada desde classpath");
            } else {
                // Si no está en classpath, intentar cargar directamente desde src
                java.io.File imageFile = new java.io.File("src/resources/Chimenea.jpg");
                if (imageFile.exists()) {
                    backgroundImage = ImageIO.read(imageFile);
                    System.out.println("Imagen de chimenea cargada desde: " + imageFile.getAbsolutePath());
                } else {
                    System.err.println("No se encontró la imagen de chimenea");
                    backgroundImage = null;
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar imagen de chimenea: " + e.getMessage());
            backgroundImage = null;
        }
    }
    
    /**
     * Actualiza la imagen del fuego con las temperaturas actuales.
     * Los píxeles oscuros (baja temperatura) se hacen transparentes.
     */
    public void updateFire() {
        int[] temperatures = fireModel.getPixelTemperature();
        
        for (int y = 0; y < fireModel.getFireHeight(); y++) {
            for (int x = 0; x < fireModel.getFireWidth(); x++) {
                int index = y * fireModel.getFireWidth() + x;
                int temperature = temperatures[index];
                
                Color color = colorPalette.getColorForTemperature(temperature);
                
                // Calcular alpha basado en temperatura (0-1023 -> 0-255)
                // Temperaturas bajas son más transparentes
                int alpha = Math.min(255, (temperature * 255) / 350);
                
                // Crear color con transparencia
                int rgba = (alpha << 24) | (color.getRGB() & 0x00FFFFFF);
                fireImage.setRGB(x, y, rgba);
            }
        }
        
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        
        // Dibujar imagen de fondo de la chimenea en toda la ventana (si existe)
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        }
        
        // Dibujar fuego en la posición especificada
        int firePixelWidth = fireModel.getFireWidth() * pixelSize;
        int firePixelHeight = fireModel.getFireHeight() * pixelSize;
        g2d.drawImage(fireImage, fireX, fireY, firePixelWidth, firePixelHeight, null);
    }
}
