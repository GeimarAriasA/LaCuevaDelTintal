package com.cuevadeltintal.principal;

import com.cuevadeltintal.conexion.ConexionDB;
import com.cuevadeltintal.vista.VentanaPrincipal;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicacion.
 */
public class Main {

    public static void main(String[] args) {
        if (!ConexionDB.probarConexion()) {
            JOptionPane.showMessageDialog(null,
                    "No fue posible conectarse a MySQL. Revise el archivo configuracion.properties.",
                    "Error de conexion", JOptionPane.ERROR_MESSAGE);
            return;
        }
        System.out.println("Conexion exitosa a La Cueva del Tintal");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
                System.err.println("No se pudo aplicar el estilo del sistema: " + e.getMessage());
            }
            new VentanaPrincipal().setVisible(true);
        });
    }
}
