/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class PnlPacientes extends javax.swing.JPanel {

    private final dao.PacienteDAO pacienteDAO = new dao.PacienteDAO();
    private final controlador.PacienteControlador pacienteControlador = new controlador.PacienteControlador();
    private java.util.List<modelo.Paciente> pacientes = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel modeloTabla;
    private java.util.List<modelo.Paciente> pacientesFiltrados = new java.util.ArrayList<>();

    /**
     * Creates new form PnlPacientes
     */
    public PnlPacientes() {
        initComponents();

        this.configurarTabla();
        this.configurarAnchosTabla();
        this.configurarBusqueda();
        this.cargarPacientes();
    }

    private void configurarTabla() {
        this.modeloTabla = new javax.swing.table.DefaultTableModel(
                new Object[]{
                    "Tipo documento",
                    "Número documento",
                    "Nombres",
                    "Apellido paterno",
                    "Apellido materno",
                    "Teléfono",
                    "Fecha nacimiento",
                    "Estado"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        this.tblPacientes.setModel(this.modeloTabla);
        this.tblPacientes.setRowHeight(30);
        this.tblPacientes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarAnchosTabla() {
        this.tblPacientes.getColumnModel().getColumn(0).setPreferredWidth(110); // Tipo documento
        this.tblPacientes.getColumnModel().getColumn(1).setPreferredWidth(130); // Número documento
        this.tblPacientes.getColumnModel().getColumn(2).setPreferredWidth(170); // Nombres
        this.tblPacientes.getColumnModel().getColumn(3).setPreferredWidth(150); // Apellido paterno
        this.tblPacientes.getColumnModel().getColumn(4).setPreferredWidth(150); // Apellido materno
        this.tblPacientes.getColumnModel().getColumn(5).setPreferredWidth(110); // Teléfono
        this.tblPacientes.getColumnModel().getColumn(6).setPreferredWidth(120); // Fecha nacimiento
        this.tblPacientes.getColumnModel().getColumn(7).setPreferredWidth(90);  // Estado
    }

    private void configurarBusqueda() {
        this.txtBuscarPaciente.getDocument().addDocumentListener( new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarPacientes();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarPacientes();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarPacientes();
            }
        });

        this.cboEstado.addActionListener(e -> this.filtrarPacientes());
    }

    public void cargarPacientes() {
        try {
            this.pacientes = this.pacienteDAO.listar();
            this.filtrarPacientes();

        } catch (java.sql.SQLException e) {
            this.pacientes.clear();
            this.filtrarPacientes();

            javax.swing.JOptionPane.showMessageDialog( this, "No se pudieron cargar los pacientes:\n" + e.getMessage(),
                    "Error de base de datos",javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarPacientes() {
        String criterio = this.txtBuscarPaciente.getText().trim();
        String estado = (String) this.cboEstado.getSelectedItem();

        Boolean activo = null;

        if ("Activos".equals(estado)) {
            activo = true;
        } else if ("Inactivos".equals(estado)) {
            activo = false;
        }

        java.util.List<modelo.Paciente> resultado = this.pacienteControlador.filtrar(this.pacientes, criterio, activo);
        this.pacientesFiltrados = resultado;
        this.modeloTabla.setRowCount(0);

        java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (modelo.Paciente paciente : resultado) {
            this.modeloTabla.addRow(new Object[]{
                paciente.getTipoDocumento(),
                paciente.getNumeroDocumento(),
                paciente.getNombres(),
                paciente.getApellidoPaterno(),
                paciente.getApellidoMaterno(),
                paciente.getTelefono() == null ? "" : paciente.getTelefono(),
                paciente.getFechaNacimiento().format(formato),
                paciente.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private java.awt.Frame obtenerVentanaPrincipal() {
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);

        return ventana instanceof java.awt.Frame ? (java.awt.Frame) ventana : null;
    }

    private modelo.Paciente obtenerSeleccionado() {
        int fila = this.tblPacientes.getSelectedRow();

        if (fila < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un paciente de la tabla.");
            return null;
        }

        int filaModelo = this.tblPacientes.convertRowIndexToModel(fila);
        return this.pacientesFiltrados.get(filaModelo);
    }

    private void nuevoPaciente() {
        DlgPaciente dialogo = new DlgPaciente(this.obtenerVentanaPrincipal(), true);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarPacientes();
        }
    }

    private void editarPaciente() {
        modelo.Paciente paciente = this.obtenerSeleccionado();

        if (paciente == null) {
            return;
        }

        DlgPaciente dialogo = new DlgPaciente(this.obtenerVentanaPrincipal(), true, paciente);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarPacientes();
        }
    }

    private void cambiarEstadoPaciente() {
        modelo.Paciente paciente = this.obtenerSeleccionado();

        if (paciente == null) {
            return;
        }

        boolean activar = !paciente.isActivo();

        String accion = activar ? "activar" : "desactivar";

        int respuesta = javax.swing.JOptionPane.showConfirmDialog(this,"¿Deseas " + accion + " al paciente "+ paciente.getNombreCompleto() + "?",
                "Confirmar cambio", javax.swing.JOptionPane.YES_NO_OPTION);

        if (respuesta != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try {
            this.pacienteDAO.cambiarEstado(paciente.getIdPaciente(), activar);

            this.cargarPacientes();

        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this,e.getMessage(),"Error",javax.swing.JOptionPane.ERROR_MESSAGE);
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
        btnNuevoPaciente = new javax.swing.JButton();
        pnlContenidoPacientes = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        txtBuscarPaciente = new javax.swing.JTextField();
        cboEstado = new javax.swing.JComboBox<>();
        lblBuscarPaciente = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        scpPacientes = new javax.swing.JScrollPane();
        tblPacientes = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnEditarPaciente = new javax.swing.JButton();
        btnCambiarEstado = new javax.swing.JButton();

        setPreferredSize(new java.awt.Dimension(1100, 700));
        setLayout(new java.awt.BorderLayout());

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setPreferredSize(new java.awt.Dimension(1100, 100));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Gestión de pacientes");
        lblTitulo.setPreferredSize(new java.awt.Dimension(300, 35));

        lblDescripcion.setText("Registro y administración de pacientes");
        lblDescripcion.setPreferredSize(new java.awt.Dimension(380, 25));

        btnNuevoPaciente.setBackground(new java.awt.Color(8, 127, 137));
        btnNuevoPaciente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNuevoPaciente.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoPaciente.setText("Nuevo paciente");
        btnNuevoPaciente.setPreferredSize(new java.awt.Dimension(165, 38));
        btnNuevoPaciente.addActionListener(this::btnNuevoPacienteActionPerformed);

        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 459, Short.MAX_VALUE)
                        .addComponent(btnNuevoPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(28, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnNuevoPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlContenidoPacientes.setBackground(new java.awt.Color(245, 247, 250));
        pnlContenidoPacientes.setPreferredSize(new java.awt.Dimension(1100, 600));
        pnlContenidoPacientes.setLayout(new java.awt.BorderLayout());

        pnlFiltros.setBackground(new java.awt.Color(245, 247, 250));
        pnlFiltros.setPreferredSize(new java.awt.Dimension(1100, 100));

        txtBuscarPaciente.setToolTipText("Buscar por DNI, nombres o apellidos");
        txtBuscarPaciente.setPreferredSize(new java.awt.Dimension(380, 38));

        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Activos", "Inactivos" }));
        cboEstado.setPreferredSize(new java.awt.Dimension(150, 38));

        lblBuscarPaciente.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente.setText("Buscar paciente por DNI, nombres o apellidos");

        lblEstado.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(4, 65, 78));
        lblEstado.setText("Estado");

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFiltrosLayout.createSequentialGroup()
                        .addComponent(txtBuscarPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(60, 60, 60)
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblEstado)
                            .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(lblBuscarPaciente))
                .addContainerGap(281, Short.MAX_VALUE))
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscarPaciente)
                    .addComponent(lblEstado))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30))
        );

        pnlContenidoPacientes.add(pnlFiltros, java.awt.BorderLayout.NORTH);

        scpPacientes.setBackground(new java.awt.Color(255, 255, 255));

        tblPacientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Tipo Documento", "Número documento", "Nombres", "Apellido Paterno", "Apellido Materno", "Teléfono", "Fecha nacimiento", ""
            }
        ));
        tblPacientes.setGridColor(new java.awt.Color(150, 165, 180));
        tblPacientes.setRowHeight(36);
        tblPacientes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPacientes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPacientes.setShowGrid(true);
        scpPacientes.setViewportView(tblPacientes);

        pnlContenidoPacientes.add(scpPacientes, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlAcciones.setPreferredSize(new java.awt.Dimension(1100, 70));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnEditarPaciente.setBackground(new java.awt.Color(235, 243, 247));
        btnEditarPaciente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEditarPaciente.setForeground(new java.awt.Color(4, 65, 78));
        btnEditarPaciente.setText("Editar Paciente");
        btnEditarPaciente.setPreferredSize(new java.awt.Dimension(150, 38));
        btnEditarPaciente.addActionListener(this::btnEditarPacienteActionPerformed);
        pnlAcciones.add(btnEditarPaciente);

        btnCambiarEstado.setBackground(new java.awt.Color(235, 243, 247));
        btnCambiarEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCambiarEstado.setForeground(new java.awt.Color(4, 65, 78));
        btnCambiarEstado.setText("Cambiar Estado");
        btnCambiarEstado.setPreferredSize(new java.awt.Dimension(150, 38));
        btnCambiarEstado.addActionListener(this::btnCambiarEstadoActionPerformed);
        pnlAcciones.add(btnCambiarEstado);

        pnlContenidoPacientes.add(pnlAcciones, java.awt.BorderLayout.PAGE_END);

        add(pnlContenidoPacientes, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevoPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoPacienteActionPerformed
        this.nuevoPaciente();
    }//GEN-LAST:event_btnNuevoPacienteActionPerformed

    private void btnEditarPacienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarPacienteActionPerformed
        this.editarPaciente();
    }//GEN-LAST:event_btnEditarPacienteActionPerformed

    private void btnCambiarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarEstadoActionPerformed
        this.cambiarEstadoPaciente();
    }//GEN-LAST:event_btnCambiarEstadoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCambiarEstado;
    private javax.swing.JButton btnEditarPaciente;
    private javax.swing.JButton btnNuevoPaciente;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JLabel lblBuscarPaciente;
    private javax.swing.JLabel lblDescripcion;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlContenidoPacientes;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JScrollPane scpPacientes;
    private javax.swing.JTable tblPacientes;
    private javax.swing.JTextField txtBuscarPaciente;
    // End of variables declaration//GEN-END:variables
}
