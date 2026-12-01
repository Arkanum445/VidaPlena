/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class PnlMedicos extends javax.swing.JPanel {

    private final dao.MedicoDAO medicoDAO = new dao.MedicoDAO();
    private final dao.EspecialidadDAO especialidadDAO = new dao.EspecialidadDAO();
    private final controlador.MedicoControlador medicoControlador = new controlador.MedicoControlador();
    private java.util.List<modelo.Medico> medicos = new java.util.ArrayList<>();
    private java.util.List<modelo.Medico> medicosFiltrados = new java.util.ArrayList<>();
    private java.util.List<modelo.Especialidad> especialidadesActivas = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel modeloTabla;

    /**
     * Creates new form PnlMedicos
     */
    public PnlMedicos() {
        initComponents();
        this.configurarTabla();
        this.cargarDatos();
        this.configurarFiltros();
    }

    private void configurarTabla() {
        this.modeloTabla = new javax.swing.table.DefaultTableModel(
                new Object[]{
                    "Tipo documento",
                    "Número documento",
                    "Nombres",
                    "Apellido paterno",
                    "Apellido materno",
                    "Colegiatura",
                    "Especialidad",
                    "Teléfono",
                    "Estado"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        this.tblMedicos.setModel(this.modeloTabla);
        this.tblMedicos.setRowHeight(30);
        this.tblMedicos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        this.tblMedicos.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);

        this.tblMedicos.getTableHeader().setReorderingAllowed(false);

        int[] anchos = {
            120, 145, 170, 155, 155, 135, 210, 115, 100
        };

        for (int i = 0; i < anchos.length; i++) {
            this.tblMedicos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    public void cargarDatos() {
        try {
            this.especialidadesActivas.clear();
            this.cboEspecialidad.removeAllItems();
            this.cboEspecialidad.addItem("Todas las especialidades");

            for (modelo.Especialidad especialidad : this.especialidadDAO.listar()) {
                if (especialidad.isActiva()) {
                    this.especialidadesActivas.add(especialidad);
                    this.cboEspecialidad.addItem(especialidad.getNombre());
                }
            }

            this.cboEspecialidad.setSelectedIndex(0);

            this.medicos = this.medicoDAO.listar();
            this.filtrarMedicos();

        } catch (java.sql.SQLException e) {
            this.medicos.clear();
            this.especialidadesActivas.clear();
            this.modeloTabla.setRowCount(0);

            javax.swing.JOptionPane.showMessageDialog(this, "No se pudieron cargar los médicos:\n" + e.getMessage(),
                    "Error de base de datos",javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configurarFiltros() {
        this.txtBuscarMedico.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarMedicos();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarMedicos();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarMedicos();
            }
        });

        this.cboEspecialidad.addActionListener(e -> this.filtrarMedicos());
        this.cboEstado.addActionListener(e -> this.filtrarMedicos());
    }

    private void filtrarMedicos() {
        String criterio = this.txtBuscarMedico.getText().trim();

        String estado = (String) this.cboEstado.getSelectedItem();
        Boolean activo = null;

        if ("Activos".equals(estado)) {
            activo = true;
        } else if ("Inactivos".equals(estado)) {
            activo = false;
        }

        Integer idEspecialidad = null;
        int indice = this.cboEspecialidad.getSelectedIndex();

        if (indice > 0 && indice <= this.especialidadesActivas.size()) {
            idEspecialidad = this.especialidadesActivas.get(indice - 1).getIdEspecialidad();
        }

        this.medicosFiltrados = this.medicoControlador.filtrar(this.medicos, criterio, idEspecialidad, activo);

        this.modeloTabla.setRowCount(0);

        for (modelo.Medico medico : this.medicosFiltrados) {
            this.modeloTabla.addRow(new Object[]{
                medico.getTipoDocumento(),
                medico.getNumeroDocumento(),
                medico.getNombres(),
                medico.getApellidoPaterno(),
                medico.getApellidoMaterno(),
                medico.getNumeroColegiatura(),
                medico.getEspecialidad().getNombre(),
                medico.getTelefono() == null ? "" : medico.getTelefono(),
                medico.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private java.awt.Frame obtenerVentanaPrincipal() {
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);

        return ventana instanceof java.awt.Frame ? (java.awt.Frame) ventana : null;
    }

    private modelo.Medico obtenerSeleccionado() {
        int fila = this.tblMedicos.getSelectedRow();

        if (fila < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un médico de la tabla.");
            return null;
        }

        int filaModelo = this.tblMedicos.convertRowIndexToModel(fila);
        return this.medicosFiltrados.get(filaModelo);
    }

    private void nuevoMedico() {
        DlgMedico dialogo = new DlgMedico(this.obtenerVentanaPrincipal(), true);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarDatos();
        }
    }

    private void editarMedico() {
        modelo.Medico medico = this.obtenerSeleccionado();

        if (medico == null) {
            return;
        }

        DlgMedico dialogo = new DlgMedico(this.obtenerVentanaPrincipal(), true, medico);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarDatos();
        }
    }

    private void cambiarEstadoMedico() {
        modelo.Medico medico = this.obtenerSeleccionado();

        if (medico == null) {
            return;
        }

        boolean activar = !medico.isActivo();
        String accion = activar ? "activar" : "desactivar";

        int respuesta = javax.swing.JOptionPane.showConfirmDialog(this, "¿Deseas " + accion + " al médico "+ medico.getNombreCompleto() + "?",
                "Confirmar cambio",javax.swing.JOptionPane.YES_NO_OPTION);

        if (respuesta != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try {
            this.medicoDAO.cambiarEstado(medico.getIdMedico(), activar);
            this.cargarDatos();

        } catch (java.sql.SQLException | SecurityException e) {
            javax.swing.JOptionPane.showMessageDialog(this,e.getMessage(),
                    "Gestión de médicos",javax.swing.JOptionPane.WARNING_MESSAGE);

            this.cargarDatos();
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
        btnNuevoMedico = new javax.swing.JButton();
        pnlContenidoMedicos = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        txtBuscarMedico = new javax.swing.JTextField();
        cboEspecialidad = new javax.swing.JComboBox<>();
        cboEstado = new javax.swing.JComboBox<>();
        lblBuscarPaciente1 = new javax.swing.JLabel();
        lblBuscarPaciente2 = new javax.swing.JLabel();
        lblBuscarPaciente3 = new javax.swing.JLabel();
        scpMedicos = new javax.swing.JScrollPane();
        tblMedicos = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnEditarMedico = new javax.swing.JButton();
        btnCambiarEstado = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setPreferredSize(new java.awt.Dimension(400, 110));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Gestión de médicos");
        lblTitulo.setPreferredSize(new java.awt.Dimension(350, 36));

        lblDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDescripcion.setForeground(new java.awt.Color(113, 128, 150));
        lblDescripcion.setText("Registro y administración del personal médico");
        lblDescripcion.setPreferredSize(new java.awt.Dimension(470, 25));

        btnNuevoMedico.setBackground(new java.awt.Color(8, 127, 137));
        btnNuevoMedico.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoMedico.setText("Nuevo médico");
        btnNuevoMedico.setFocusPainted(false);
        btnNuevoMedico.setPreferredSize(new java.awt.Dimension(175, 40));
        btnNuevoMedico.addActionListener(this::btnNuevoMedicoActionPerformed);

        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblDescripcion, javax.swing.GroupLayout.DEFAULT_SIZE, 629, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNuevoMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevoMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlContenidoMedicos.setBackground(new java.awt.Color(245, 247, 250));
        pnlContenidoMedicos.setLayout(new java.awt.BorderLayout());

        pnlFiltros.setBackground(new java.awt.Color(255, 255, 255));
        pnlFiltros.setPreferredSize(new java.awt.Dimension(400, 85));

        txtBuscarMedico.setToolTipText("Buscar por nombre, apellido, documento o colegiatura");
        txtBuscarMedico.setPreferredSize(new java.awt.Dimension(400, 38));

        cboEspecialidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todas las especialidades" }));
        cboEspecialidad.setPreferredSize(new java.awt.Dimension(250, 38));

        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Activos", "Inactivos" }));
        cboEstado.setPreferredSize(new java.awt.Dimension(150, 38));

        lblBuscarPaciente1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente1.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente1.setText("Buscar por documento, nombre o colegiatura");

        lblBuscarPaciente2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente2.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente2.setText("Especialidad");

        lblBuscarPaciente3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente3.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente3.setText("Estado");

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuscarMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBuscarPaciente1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cboEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBuscarPaciente2))
                .addGap(18, 18, 18)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBuscarPaciente3)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap(9, Short.MAX_VALUE)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscarPaciente1)
                    .addComponent(lblBuscarPaciente2)
                    .addComponent(lblBuscarPaciente3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        pnlContenidoMedicos.add(pnlFiltros, java.awt.BorderLayout.NORTH);

        tblMedicos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tipo Documento", "Número documento", "Nombres", "Apellido Paterno", "Apellido Materno", "Colegiatura", "Especialidad", "Teléfono", "Estado"
            }
        ));
        tblMedicos.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblMedicos.setRowHeight(30);
        tblMedicos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblMedicos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scpMedicos.setViewportView(tblMedicos);

        pnlContenidoMedicos.add(scpMedicos, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlAcciones.setPreferredSize(new java.awt.Dimension(400, 70));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnEditarMedico.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEditarMedico.setText("Editar médico");
        btnEditarMedico.setPreferredSize(new java.awt.Dimension(160, 40));
        btnEditarMedico.addActionListener(this::btnEditarMedicoActionPerformed);
        pnlAcciones.add(btnEditarMedico);

        btnCambiarEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCambiarEstado.setText("Cambiar estado");
        btnCambiarEstado.setPreferredSize(new java.awt.Dimension(160, 40));
        btnCambiarEstado.addActionListener(this::btnCambiarEstadoActionPerformed);
        pnlAcciones.add(btnCambiarEstado);

        pnlContenidoMedicos.add(pnlAcciones, java.awt.BorderLayout.SOUTH);

        add(pnlContenidoMedicos, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevoMedicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoMedicoActionPerformed
        this.nuevoMedico();
    }//GEN-LAST:event_btnNuevoMedicoActionPerformed

    private void btnEditarMedicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarMedicoActionPerformed
        this.editarMedico();
    }//GEN-LAST:event_btnEditarMedicoActionPerformed

    private void btnCambiarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarEstadoActionPerformed
        this.cambiarEstadoMedico();
    }//GEN-LAST:event_btnCambiarEstadoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCambiarEstado;
    private javax.swing.JButton btnEditarMedico;
    private javax.swing.JButton btnNuevoMedico;
    private javax.swing.JComboBox<String> cboEspecialidad;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JLabel lblBuscarPaciente1;
    private javax.swing.JLabel lblBuscarPaciente2;
    private javax.swing.JLabel lblBuscarPaciente3;
    private javax.swing.JLabel lblDescripcion;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlContenidoMedicos;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JScrollPane scpMedicos;
    private javax.swing.JTable tblMedicos;
    private javax.swing.JTextField txtBuscarMedico;
    // End of variables declaration//GEN-END:variables
}
