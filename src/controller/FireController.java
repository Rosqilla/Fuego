package controller;

import model.FireModel;
import view.FirePanel;
import view.FireWindow;
import utils.ColorPalette;

import javax.swing.Timer;

/**
 * Controlador principal que coordina el modelo y la vista.
 * Maneja el loop de animación del fuego con 3 fases:
 * 1. Generar chispas
 * 2. Recalcular temperaturas
 * 3. Actualizar visualización
 */
public class FireController {
    // Configuración de la ventana
    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 800;
    
    // Configuración del fuego
    private static final int FIRE_WIDTH = 95;
    private static final int FIRE_HEIGHT = 119;
    private static final int PIXEL_SIZE = 4;
    
    // Posición del fuego
    private static final int FIRE_X = 210;
    private static final int FIRE_Y = 142;
    
    // Configuración de animación
    private static final int FRAME_DELAY = 17;
    
    private final FireModel fireModel;
    private final FireWindow fireWindow;
    private final FirePanel firePanel;
    private final Timer animationTimer;
    
    private boolean isRunning;
    
    /**
     * Constructor del controlador con configuración por defecto
     */
    public FireController() {
        this.isRunning = false;
        
        // Crear modelo
        this.fireModel = new FireModel(FIRE_WIDTH, FIRE_HEIGHT);
        
        // Crear paleta de colores
        ColorPalette colorPalette = new ColorPalette(FireModel.MAX_TEMPERATURE);
        
        // Crear vista
        this.firePanel = new FirePanel(fireModel, colorPalette, PIXEL_SIZE, FIRE_X, FIRE_Y, 
                                       WINDOW_WIDTH, WINDOW_HEIGHT);
        
        this.fireWindow = new FireWindow(firePanel, "Proyecto Fuego - Chimenea");
        
        // Crear timer para el loop de animación
        this.animationTimer = new Timer(FRAME_DELAY, e -> updateFrame());
    }
    
    /**
     * Actualiza un frame completo (las 3 fases)
     */
    private void updateFrame() {
        // Fase 1 y 2: Actualizar modelo (generar chispas + recalcular temperaturas)
        fireModel.updateFrame();
        
        // Fase 3: Actualizar visualización
        firePanel.updateFire();
    }
    
    /**
     * Inicia la animación del fuego
     */
    public void start() {
        if (!isRunning) {
            isRunning = true;
            fireWindow.display();
            animationTimer.start();
        }
    }
}
