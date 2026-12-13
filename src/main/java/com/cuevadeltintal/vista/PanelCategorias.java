package com.cuevadeltintal.vista;

import com.cuevadeltintal.controlador.CategoriaController;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.servicio.ValidacionException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Formulario CRUD de categorias de productos.
 */
public class PanelCategorias extends JPanel {

    private static final String[] COLUMNAS = {"Codigo", "Nombre", "Descripcion"};

    private final CategoriaController categoriaController = new CategoriaController();
    private final JTextField txtIdCategoria = new JTextField(6);
    private final JTextField txtNombre = new JTextField(25);
    private final JTextField txtDescripcion = new JTextField(25);
    private final DefaultTableModel modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tblCategorias = new JTable(modeloTabla);
    private Runnable alCambiarCategorias = () -> { };

    public PanelCategorias() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(crearFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tblCategorias), BorderLayout.CENTER);
        configurarTabla();
        cargarCategorias();
    }

    public void setAlCambiarCategorias(Runnable alCambiarCategorias) {
        this.alCambiarCategorias = alCambiarCategorias;
    }

    private JPanel crearFormulario() {
        txtIdCategoria.setEditable(false);
        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos de la categoria"));
        agregarCampo(panelCampos, 0, "Codigo:", txtIdCategoria);
        agregarCampo(panelCampos, 1, "Nombre:", txtNombre);
        agregarCampo(panelCampos, 2, "Descripcion:", txtDescripcion);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        btnGuardar.addActionListener(evento -> guardarCategoria());
        btnActualizar.addActionListener(evento -> actualizarCategoria());
        btnEliminar.addActionListener(evento -> eliminarCategoria());
        btnLimpiar.addActionListener(evento -> limpiarFormulario());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        JPanel panelFormulario = new JPanel(new BorderLayout());
        panelFormulario.add(panelCampos, BorderLayout.CENTER);
        panelFormulario.add(panelBotones, BorderLayout.SOUTH);
        return panelFormulario;
    }

    private void agregarCampo(JPanel panel, int fila, String etiqueta, JTextField campo) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 4, 4, 4);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = 0;
        restricciones.gridy = fila;
        panel.add(new JLabel(etiqueta), restricciones);
        restricciones.gridx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        panel.add(campo, restricciones);
    }

    private void configurarTabla() {
        tblCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCategorias.getSelectionModel().addListSelectionListener(evento -> {
            int filaSeleccionada = tblCategorias.getSelectedRow();
            if (!evento.getValueIsAdjusting() && filaSeleccionada >= 0) {
                txtIdCategoria.setText(String.valueOf(modeloTabla.getValueAt(filaSeleccionada, 0)));
                txtNombre.setText(String.valueOf(modeloTabla.getValueAt(filaSeleccionada, 1)));
                Object descripcion = modeloTabla.getValueAt(filaSeleccionada, 2);
                txtDescripcion.setText(descripcion == null ? "" : descripcion.toString());
            }
        });
    }

    private void cargarCategorias() {
        try {
            List<Categoria> categorias = categoriaController.listar();
            modeloTabla.setRowCount(0);
            for (Categoria categoria : categorias) {
                modeloTabla.addRow(new Object[]{
                    categoria.getIdCategoria(), categoria.getNombre(), categoria.getDescripcion()});
            }
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void guardarCategoria() {
        try {
            int idGenerado = categoriaController.registrar(txtNombre.getText(), txtDescripcion.getText());
            mostrarMensaje("Categoria registrada con codigo " + idGenerado);
            refrescar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void actualizarCategoria() {
        if (txtIdCategoria.getText().isBlank()) {
            mostrarError("Seleccione una categoria de la tabla");
            return;
        }
        try {
            categoriaController.actualizar(Integer.parseInt(txtIdCategoria.getText()),
                    txtNombre.getText(), txtDescripcion.getText());
            mostrarMensaje("Categoria actualizada correctamente");
            refrescar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarCategoria() {
        if (txtIdCategoria.getText().isBlank()) {
            mostrarError("Seleccione una categoria de la tabla");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "Desea eliminar la categoria " + txtNombre.getText() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            categoriaController.eliminar(Integer.parseInt(txtIdCategoria.getText()));
            mostrarMensaje("Categoria eliminada correctamente");
            refrescar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void refrescar() {
        limpiarFormulario();
        cargarCategorias();
        alCambiarCategorias.run();
    }

    private void limpiarFormulario() {
        txtIdCategoria.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        tblCategorias.clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "La Cueva del Tintal", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
