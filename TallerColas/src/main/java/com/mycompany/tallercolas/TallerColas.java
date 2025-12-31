package com.mycompany.tallercolas;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada del proyecto.
 * Abre la interfaz para enviar y recibir mensajes.
 */
public class TallerColas {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MessageClientGUI().setVisible(true));
    }
}
