package vallegrande.edu.pe.sistematransporte.view;

import vallegrande.edu.pe.sistematransporte.controller.VehiculoController;
import vallegrande.edu.pe.sistematransporte.model.Vehiculo;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class Vista extends JFrame {

    // Paleta de colores
    private static final Color BG       = new Color(240, 245, 255);
    private static final Color PRIMARY  = new Color(37,  99,  235);
    private static final Color SUCCESS  = new Color(22,  163, 74);
    private static final Color DANGER   = new Color(220, 38,  38);
    private static final Color SURFACE  = Color.WHITE;
    private static final Color TXT_DARK = new Color(30,  30,  50);
    private static final Font  FONT_MAIN = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_BOLD = new Font("Segoe UI", Font.BOLD,  13);

    JComboBox<String> cbTipo;
    JTextField txtMarca, txtModelo, txtBuscar;
    JTable tabla;
    DefaultTableModel modelo;
    JLabel lblContador;

    VehiculoController c = new VehiculoController();

    public Vista() {
        setTitle("🚗 Sistema de Transporte");
        setSize(520, 460);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        add(panelSuperior(), BorderLayout.NORTH);
        add(panelCentro(),   BorderLayout.CENTER);
        add(panelInferior(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Panel superior: formulario + botones ──────────────────────────────────
    private JPanel panelSuperior() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 210, 230)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill   = GridBagConstraints.HORIZONTAL;

        // Fila 0 – etiquetas
        g.gridy = 0;
        g.gridx = 0; panel.add(label("Tipo"),   g);
        g.gridx = 1; panel.add(label("Marca"),  g);
        g.gridx = 2; panel.add(label("Modelo"), g);

        // Fila 1 – campos
        cbTipo   = new JComboBox<>(new String[]{"Bus", "Taxi", "Motocicleta"});
        txtMarca  = campo(); txtModelo = campo();
        estilo(cbTipo);

        g.gridy = 1;
        g.gridx = 0; panel.add(cbTipo,    g);
        g.gridx = 1; panel.add(txtMarca,  g);
        g.gridx = 2; panel.add(txtModelo, g);

        // Fila 2 – botones
        JButton btnAdd    = boton("➕ Agregar", SUCCESS);
        JButton btnEdit   = boton("✏️ Editar",  PRIMARY);
        JButton btnDelete = boton("🗑 Eliminar", DANGER);

        g.gridy = 2;
        g.gridx = 0; panel.add(btnAdd,    g);
        g.gridx = 1; panel.add(btnEdit,   g);
        g.gridx = 2; panel.add(btnDelete, g);

        // Eventos
        btnAdd.addActionListener(e -> agregar());
        btnEdit.addActionListener(e -> editar());
        btnDelete.addActionListener(e -> eliminar());

        return panel;
    }

    // ── Panel central: buscador + tabla ───────────────────────────────────────
    private JPanel panelCentro() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 16, 0, 16));

        // Buscador
        JPanel busPanel = new JPanel(new BorderLayout(6, 0));
        busPanel.setBackground(BG);
        busPanel.add(label("🔍 Buscar por marca:"), BorderLayout.WEST);
        txtBuscar = campo();
        busPanel.add(txtBuscar, BorderLayout.CENTER);
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filtrar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });
        panel.add(busPanel, BorderLayout.NORTH);

        // Tabla
        modelo = new DefaultTableModel(new String[]{"Tipo", "Marca", "Modelo"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setFont(FONT_MAIN);
        tabla.setRowHeight(28);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(TXT_DARK);
        tabla.setBackground(SURFACE);

        // Centrar celdas
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 3; i++) tabla.getColumnModel().getColumn(i).setCellRenderer(center);

        // Header
        JTableHeader header = tabla.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 32));
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        // Filas alternadas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!sel) setBackground(row % 2 == 0 ? SURFACE : new Color(248, 250, 255));
                return this;
            }
        });

        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(new Color(200, 210, 230)));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // ── Panel inferior: contador ──────────────────────────────────────────────
    private JPanel panelInferior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        lblContador = new JLabel("Total de vehículos: 0");
        lblContador.setFont(FONT_BOLD);
        lblContador.setForeground(PRIMARY);
        panel.add(lblContador);
        return panel;
    }

    // ── Lógica ────────────────────────────────────────────────────────────────
    private void agregar() {
        if (txtMarca.getText().isBlank() || txtModelo.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        c.agregar(new Vehiculo(
                cbTipo.getSelectedItem().toString(),
                txtMarca.getText().trim(),
                txtModelo.getText().trim()));
        limpiarCampos();
        actualizar();
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un vehículo."); return; }
        int conf = JOptionPane.showConfirmDialog(this,
                "¿Desea eliminar el vehículo seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) { c.eliminar(fila); actualizar(); }
    }

    private void editar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un vehículo."); return; }
        if (txtMarca.getText().isBlank() || txtModelo.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Complete los campos para editar.");
            return;
        }
        c.editar(fila, txtMarca.getText().trim(), txtModelo.getText().trim());
        limpiarCampos();
        actualizar();
    }

    private void filtrar() {
        String filtro = txtBuscar.getText().toLowerCase().trim();
        modelo.setRowCount(0);
        for (Vehiculo v : c.getLista()) {
            if (v.getMarca().toLowerCase().contains(filtro))
                modelo.addRow(new Object[]{v.getTipo(), v.getMarca(), v.getModelo()});
        }
    }

    private void actualizar() {
        modelo.setRowCount(0);
        for (Vehiculo v : c.getLista())
            modelo.addRow(new Object[]{v.getTipo(), v.getMarca(), v.getModelo()});
        lblContador.setText("Total de vehículos: " + c.getLista().size());
        txtBuscar.setText("");
    }

    private void limpiarCampos() {
        txtMarca.setText(""); txtModelo.setText(""); cbTipo.setSelectedIndex(0);
    }

    // ── Helpers de estilo ─────────────────────────────────────────────────────
    private JLabel label(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(FONT_BOLD); l.setForeground(TXT_DARK); return l;
    }

    private JTextField campo() {
        JTextField f = new JTextField(12);
        f.setFont(FONT_MAIN);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 230)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private void estilo(JComboBox<String> cb) {
        cb.setFont(FONT_MAIN);
        cb.setBackground(SURFACE);
    }

    private JButton boton(String txt, Color color) {
        JButton b = new JButton(txt);
        b.setFont(FONT_BOLD);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return b;
    }
}
