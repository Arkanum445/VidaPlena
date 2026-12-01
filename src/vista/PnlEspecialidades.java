/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class PnlEspecialidades extends javax.swing.JPanel {

    private final dao.EspecialidadDAO especialidadDAO = new dao.EspecialidadDAO();
    private final controlador.EspecialidadControlador especialidadControlador = new controlador.EspecialidadControlador();
    private java.util.List<modelo.Especialidad> especialidades = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel modeloTabla;
    private java.util.List<modelo.Especialidad> especialidadesFiltradas = new java.util.ArrayList<>();

    /**
     * Creates new form PnlEspecialidades
     */
    public PnlEspecialidades() {
        initComponents();

        this.configurarTabla();
        this.configurarBusqueda();
        this.cargarEspecialidades();
    }

    private void configurarTabla() {
        this.modeloTabla = new javax.swing.table.DefaultTableModel(new Object[]{"Especialidad", "Descripción", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        this.tblEspecialidades.setModel(this.modeloTabla);
        this.tblEspecialidades.setRowHeight(30);
        this.tblEspecialidades.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        this.tblEspecialidades.getColumnModel().getColumn(0).setPreferredWidth(220);
        this.tblEspecialidades.getColumnModel().getColumn(1).setPreferredWidth(500);
        this.tblEspecialidades.getColumnModel().getColumn(2).setPreferredWidth(120);
    }

    private void configurarBusqueda() {
        this.txtBuscarEspecialidad.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarEspecialidades();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarEspecialidades();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarEspecialidades();
            }
        });
        this.cboEstado.addActionListener(e -> this.filtrarEspecialidades());
    }

    public void cargarEspecialidades() {
        try {
            this.especialidades = this.especialidadDAO.listar();
            this.filtrarEspecialidades();

        } catch (java.sql.SQLException e) {
            this.especialidades.clear();
            this.filtrarEspecialidades();
            javax.swing.JOptionPane.showMessageDialog(this, "No se pudieron cargar las especialidades:\n" + e.getMessage(),
                    "Error de base de datos", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarEspecialidades() {
        String criterio = this.txtBuscarEspecialidad.getText().trim();
        String estado = (String) this.cboEstado.getSelectedItem();

        Boolean activa = null;

        if ("Activos".equals(estado)) {
            activa = true;
        } else if ("Inactivos".equals(estado)) {
            activa = false;
        }

        java.util.List<modelo.Especialidad> resultado = this.especialidadControlador.filtrar(this.especialidades, criterio, activa);
        this.especialidadesFiltradas = resultado;
        this.modeloTabla.setRowCount(0);

        for (modelo.Especialidad especialidad : resultado) {
            this.modeloTabla.addRow(new Object[]{
                especialidad.getNombre(),
                especialidad.getDescripcion() == null ? "" : especialidad.getDescripcion(),
                especialidad.isActiva() ? "Activo" : "Inactivo"
            });
        }
    }

    private java.awt.Frame obtenerVentanaPrincipal() {
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);

        return ventana instanceof java.awt.Frame ? (java.awt.Frame) ventana : null;
    }

    private modelo.Especialidad obtenerSeleccionada() {
        int fila = this.tblEspecialidades.getSelectedRow();

        if (fila < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona una especialidad de la tabla.");
            return null;
        }

        int filaModelo = this.tblEspecialidades.convertRowIndexToModel(fila);
        return this.especialidadesFiltradas.get(filaModelo);
    }

    private void nuevaEspecialidad() {
        DlgEspecialidad dialogo = new DlgEspecialidad(this.obtenerVentanaPrincipal(), true);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarEspecialidades();
        }
    }

    private void editarEspecialidad() {
        modelo.Especialidad especialidad = this.obtenerSeleccionada();

        if (especialidad == null) {
            return;
        }

        DlgEspecialidad dialogo = new DlgEspecialidad(this.obtenerVentanaPrincipal(), true, especialidad);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarEspecialidades();
        }
    }

    private void cambiarEstadoEspecialidad() {
        modelo.Especialidad especialidad = this.obtenerSeleccionada();

        if (especialidad == null) {
            return;
        }

        boolean activar = !especialidad.isActiva();
        String accion = activar ? "activar" : "desactivar";

        int respuesta = javax.swing.JOptionPane.showConfirmDialog(this, "¿Deseas " + accion + " la especialidad "
                + especialidad.getNombre() + "?", "Confirmar cambio", javax.swing.JOptionPane.YES_NO_OPTION);

        if (respuesta != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try {
            this.especialidadDAO.cambiarEstado(especialidad.getIdEspecialidad(), activar);

            this.cargarEspecialidades();

        } catch (java.sql.SQLException | SecurityException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);

            this.cargarEspecialidades();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblDescripcion = new javax.swing.JLabel();
        btnNuevaEspecialidad = new javax.swing.JButton();
        pnlContenidoEspecialidades = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        txtBuscarEspecialidad = new javax.swing.JTextField();
        cboEstado = new javax.swing.JComboBox<>();
        lblBuscarPaciente = new javax.swing.JLabel();
        lblBuscarPaciente1 = new javax.swing.JLabel();
        scpEspecialidades = new javax.swing.JScrollPane();
        tblEspecialidades = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnEditarEspecialidad = new javax.swing.JButton();
        btnCambiarEstado = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setPreferredSize(new java.awt.Dimension(1000, 110));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Gestión de especialidades");
        lblTitulo.setPreferredSize(new java.awt.Dimension(400, 36));

        lblDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDescripcion.setForeground(new java.awt.Color(113, 128, 150));
        lblDescripcion.setText("Registro y administración de especialidades médicas");
        lblDescripcion.setPreferredSize(new java.awt.Dimension(460, 24));

        btnNuevaEspecialidad.setBackground(new java.awt.Color(8, 127, 137));
        btnNuevaEspecialidad.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNuevaEspecialidad.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaEspecialidad.setText("Nueva especialidad");
        btnNuevaEspecialidad.setFocusPainted(false);
        btnNuevaEspecialidad.setPreferredSize(new java.awt.Dimension(190, 40));
        btnNuevaEspecialidad.addActionListener(this::btnNuevaEspecialidadActionPerformed);

        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 66, Short.MAX_VALUE)
                        .addComponent(btnNuevaEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25))
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 318, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevaEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlContenidoEspecialidades.setBackground(new java.awt.Color(245, 247, 250));
        pnlContenidoEspecialidades.setLayout(new java.awt.BorderLayout());

        pnlFiltros.setPreferredSize(new java.awt.Dimension(762, 80));

        txtBuscarEspecialidad.setPreferredSize(new java.awt.Dimension(400, 38));

        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Activos", "Inactivos" }));
        cboEstado.setPreferredSize(new java.awt.Dimension(160, 38));

        lblBuscarPaciente.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente.setText("Estado");

        lblBuscarPaciente1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente1.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente1.setText("Buscar especialidad por nombre");

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuscarEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBuscarPaciente1))
                .addGap(42, 42, 42)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBuscarPaciente)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(154, Short.MAX_VALUE))
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap(12, Short.MAX_VALUE)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscarPaciente)
                    .addComponent(lblBuscarPaciente1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pnlContenidoEspecialidades.add(pnlFiltros, java.awt.BorderLayout.NORTH);

        tblEspecialidades.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Especialidad", "Descripción", "Estado"
            }
        ));
        tblEspecialidades.setRowHeight(30);
        tblEspecialidades.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblEspecialidades.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scpEspecialidades.setViewportView(tblEspecialidades);

        pnlContenidoEspecialidades.add(scpEspecialidades, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlAcciones.setPreferredSize(new java.awt.Dimension(1000, 70));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnEditarEspecialidad.setText("Editar especialidad");
        btnEditarEspecialidad.setPreferredSize(new java.awt.Dimension(175, 40));
        btnEditarEspecialidad.addActionListener(this::btnEditarEspecialidadActionPerformed);
        pnlAcciones.add(btnEditarEspecialidad);

        btnCambiarEstado.setText("Cambiar estado");
        btnCambiarEstado.setPreferredSize(new java.awt.Dimension(160, 40));
        btnCambiarEstado.addActionListener(this::btnCambiarEstadoActionPerformed);
        pnlAcciones.add(btnCambiarEstado);

        pnlContenidoEspecialidades.add(pnlAcciones, java.awt.BorderLayout.SOUTH);

        add(pnlContenidoEspecialidades, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevaEspecialidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaEspecialidadActionPerformed
        this.nuevaEspecialidad();
    }//GEN-LAST:event_btnNuevaEspecialidadActionPerformed

    private void btnEditarEspecialidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarEspecialidadActionPerformed
        this.editarEspecialidad();
    }//GEN-LAST:event_btnEditarEspecialidadActionPerformed

    private void btnCambiarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarEstadoActionPerformed
        this.cambiarEstadoEspecialidad();
    }//GEN-LAST:event_btnCambiarEstadoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCambiarEstado;
    private javax.swing.JButton btnEditarEspecialidad;
    private javax.swing.JButton btnNuevaEspecialidad;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JLabel lblBuscarPaciente;
    private javax.swing.JLabel lblBuscarPaciente1;
    private javax.swing.JLabel lblDescripcion;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlContenidoEspecialidades;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JScrollPane scpEspecialidades;
    private javax.swing.JTable tblEspecialidades;
    private javax.swing.JTextField txtBuscarEspecialidad;
    // End of variables declaration//GEN-END:variables
}
