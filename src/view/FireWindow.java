package view;

import javax.swing.*;

/**
 * Ventana principal de la aplicación que contiene el panel del fuego
 */
public class FireWindow extends JFrame {
    /**
     * Constructor de la ventana
     * @param firePanel Panel que renderiza el fuego
     * @param title Título de la ventana
     */
    public FireWindow(FirePanel firePanel, String title) {
        super(title);
        
        setupWindow(firePanel);
    }
    
    /**
     * Configura la ventana
     */
    private void setupWindow(FirePanel firePanel) {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        add(firePanel);
        
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    /**
     * Muestra la ventana
     */
    public void display() {
        setVisible(true);
    }
}
