package com.cuevadeltintal.vista;

import com.cuevadeltintal.controlador.CategoriaController;
import com.cuevadeltintal.controlador.ProductoController;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.servicio.ValidacionException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Formulario CRUD de productos con su informacion de inventario.
 */
public class PanelProductos extends JPanel {

    private static final String[] COLUMNAS = {
        "Codigo", "Nombre", "Categoria", "Precio venta", "Cantidad", "Stock minimo", "Estado", "Alerta"};

    private final ProductoController productoController = new ProductoController();
    private final CategoriaController categoriaController = new CategoriaController();
    private final JTextField txtIdProducto = new JTextField(6);
    private final JTextField txtNombre = new JTextField(25);
    private final JTextField txtDescripcion = new JTextField(25);
    private final JComboBox<Categoria> cmbCategoria = new JComboBox<>();
    private final JTextField txtPrecioVenta = new JTextField(10);
    private final JTextField txtCantidadDisponible = new JTextField(10);
    private final JTextField txtStockMinimo = new JTextField(10);
    private final JCheckBox chkEstado = new JCheckBox("Activo", true);
    private final JTextField txtBuscar = new JTextField(20);
    private final DefaultTableModel modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tblProductos = new JTable(modeloTabla);

    public PanelProductos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(crearFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tblProductos), BorderLayout.CENTER);
        tblProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProductos.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting() && tblProductos.getSelectedRow() >= 0) {
                consultarProductoSeleccionado();
            }
        });
        cargarCategorias();
        cargarProductos(null);
    }

    public final void cargarCategorias() {
        try {
            cmbCategoria.removeAllItems();
            for (Categoria categoria : categoriaController.listar()) {
                cmbCategoria.addItem(categoria);
            }
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private JPanel crearFormulario() {
        txtIdProducto.setEditable(false);
        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos del producto"));
        agregarCampo(panelCampos, 0, 0, "Codigo:", txtIdProducto);
        agregarCampo(panelCampos, 0, 2, "Categoria:", cmbCategoria);
        agregarCampo(panelCampos, 1, 0, "Nombre:", txtNombre);
        agregarCampo(panelCampos, 1, 2, "Precio venta:", txtPrecioVenta);
        agregarCampo(panelCampos, 2, 0, "Descripcion:", txtDescripcion);
        agregarCampo(panelCampos, 2, 2, "Cantidad disponible:", txtCantidadDisponible);
        agregarCampo(panelCampos, 3, 0, "Estado:", chkEstado);
        agregarCampo(panelCampos, 3, 2, "Stock minimo:", txtStockMinimo);

        JButton btnGuardar = new JButton("Guardar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnListarTodos = new JButton("Listar todos");
        btnGuardar.addActionListener(evento -> guardarProducto());
        btnActualizar.addActionListener(evento -> actualizarProducto());
        btnEliminar.addActionListener(evento -> eliminarProducto());
        btnLimpiar.addActionListener(evento -> limpiarFormulario());
        btnBuscar.addActionListener(evento -> cargarProductos(txtBuscar.getText()));
        btnListarTodos.addActionListener(evento -> {
            txtBuscar.setText("");
            cargarProductos(null);
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(new JLabel("   Buscar por nombre:"));
        panelBotones.add(txtBuscar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnListarTodos);

        JPanel panelFormulario = new JPanel(new BorderLayout());
        panelFormulario.add(panelCampos, BorderLayout.CENTER);
        panelFormulario.add(panelBotones, BorderLayout.SOUTH);
        return panelFormulario;
    }

    private void agregarCampo(JPanel panel, int fila, int columna, String etiqueta, JComponent campo) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 4, 4, 4);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = columna;
        restricciones.gridy = fila;
        panel.add(new JLabel(etiqueta), restricciones);
        restricciones.gridx = columna + 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        panel.add(campo, restricciones);
    }

    private void cargarProductos(String filtroNombre) {
        try {
            List<Producto> productos = filtroNombre == null || filtroNombre.isBlank()
                    ? productoController.listar()
                    : productoController.buscarPorNombre(filtroNombre);
            modeloTabla.setRowCount(0);
            for (Producto producto : productos) {
                modeloTabla.addRow(new Object[]{
                    producto.getIdProducto(),
                    producto.getNombre(),
                    producto.getCategoria().getNombre(),
                    producto.getPrecioVenta(),
                    producto.getCantidadDisponible(),
                    producto.getStockMinimo(),
                    producto.isEstado() ? "Activo" : "Inactivo",
                    producto.tieneStockBajo() ? "Stock bajo" : ""});
            }
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void consultarProductoSeleccionado() {
        int idProducto = (int) modeloTabla.getValueAt(tblProductos.getSelectedRow(), 0);
        try {
            Optional<Producto> productoEncontrado = productoController.consultar(idProducto);
            productoEncontrado.ifPresent(this::mostrarProducto);
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarProducto(Producto producto) {
        txtIdProducto.setText(String.valueOf(producto.getIdProducto()));
        txtNombre.setText(producto.getNombre());
        txtDescripcion.setText(producto.getDescripcion() == null ? "" : producto.getDescripcion());
        txtPrecioVenta.setText(producto.getPrecioVenta().toPlainString());
        txtCantidadDisponible.setText(String.valueOf(producto.getCantidadDisponible()));
        txtStockMinimo.setText(String.valueOf(producto.getStockMinimo()));
        chkEstado.setSelected(producto.isEstado());
        for (int indice = 0; indice < cmbCategoria.getItemCount(); indice++) {
            if (cmbCategoria.getItemAt(indice).getIdCategoria() == producto.getCategoria().getIdCategoria()) {
                cmbCategoria.setSelectedIndex(indice);
                break;
            }
        }
    }

    private void guardarProducto() {
        try {
            int idGenerado = productoController.registrar((Categoria) cmbCategoria.getSelectedItem(),
                    txtNombre.getText(), txtDescripcion.getText(), txtPrecioVenta.getText(),
                    txtCantidadDisponible.getText(), txtStockMinimo.getText(), chkEstado.isSelected());
            mostrarMensaje("Producto registrado con codigo " + idGenerado);
            refrescar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void actualizarProducto() {
        if (txtIdProducto.getText().isBlank()) {
            mostrarError("Seleccione un producto de la tabla");
            return;
        }
        try {
            productoController.actualizar(Integer.parseInt(txtIdProducto.getText()),
                    (Categoria) cmbCategoria.getSelectedItem(), txtNombre.getText(), txtDescripcion.getText(),
                    txtPrecioVenta.getText(), txtCantidadDisponible.getText(), txtStockMinimo.getText(),
                    chkEstado.isSelected());
            mostrarMensaje("Producto actualizado correctamente");
            refrescar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarProducto() {
        if (txtIdProducto.getText().isBlank()) {
            mostrarError("Seleccione un producto de la tabla");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "Desea eliminar el producto " + txtNombre.getText() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            productoController.eliminar(Integer.parseInt(txtIdProducto.getText()));
            mostrarMensaje("Producto eliminado correctamente");
            refrescar();
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        }
    }

    private void refrescar() {
        limpiarFormulario();
        cargarProductos(txtBuscar.getText());
    }

    private void limpiarFormulario() {
        txtIdProducto.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecioVenta.setText("");
        txtCantidadDisponible.setText("");
        txtStockMinimo.setText("");
        chkEstado.setSelected(true);
        tblProductos.clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "La Cueva del Tintal", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
