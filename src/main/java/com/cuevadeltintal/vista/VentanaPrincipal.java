package com.cuevadeltintal.vista;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

/**
 * Ventana principal del modulo de productos de La Cueva del Tintal.
 */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        super("La Cueva del Tintal - Modulo de Productos e Inventario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        PanelProductos panelProductos = new PanelProductos();
        PanelCategorias panelCategorias = new PanelCategorias();
        panelCategorias.setAlCambiarCategorias(panelProductos::cargarCategorias);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Productos", panelProductos);
        pestanas.addTab("Categorias", panelCategorias);

        JLabel lblTitulo = new JLabel("Sistema de Informacion - Bar La Cueva del Tintal", SwingConstants.CENTER);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(18f));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        setLayout(new BorderLayout());
        add(lblTitulo, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }
}
