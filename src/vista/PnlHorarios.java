/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class PnlHorarios extends javax.swing.JPanel {

    private final dao.HorarioDAO horarioDAO = new dao.HorarioDAO();
    private java.util.List<modelo.HorarioAtencion> horarios = new java.util.ArrayList<>();
    private java.util.List<modelo.HorarioAtencion> horariosFiltrados = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel modeloTabla;

    /**
     * Creates new form PnlHorarios
     */
    public PnlHorarios() {
        initComponents();
        this.configurarTabla();
        this.cargarHorarios();
        this.configurarFiltros();
    }

    private void configurarTabla() {
        this.modeloTabla = new javax.swing.table.DefaultTableModel(
                new Object[]{
                    "Médico",
                    "Especialidad",
                    "Día",
                    "Hora inicio",
                    "Hora fin",
                    "Duración (min)",
                    "Estado"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        this.tblHorarios.setModel(this.modeloTabla);
        this.tblHorarios.setRowHeight(30);
        this.tblHorarios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        this.tblHorarios.getTableHeader().setReorderingAllowed(false);

        int[] anchos = {260, 220, 110, 120, 120, 150, 100};

        for (int i = 0; i < anchos.length; i++) {
            this.tblHorarios.getColumnModel() .getColumn(i).setPreferredWidth(anchos[i]);
        }

        // Las columnas se adaptan al ancho disponible.
        this.tblHorarios.setAutoResizeMode( javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Extiende el fondo de la tabla hasta abajo.
        this.tblHorarios.setFillsViewportHeight(true);
        this.tblHorarios.setBackground(java.awt.Color.WHITE);
    }

    public void cargarHorarios() {
        try {
            this.horarios = this.horarioDAO.listar();
            this.filtrarHorarios();

        } catch (java.sql.SQLException | IllegalArgumentException e) {
            this.horarios.clear();
            this.filtrarHorarios();

            javax.swing.JOptionPane.showMessageDialog(this,"No se pudieron cargar los horarios:\n" + e.getMessage(),
                    "Gestión de horarios",javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configurarFiltros() {
        this.txtBuscarMedico.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarHorarios();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarHorarios();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarHorarios();
            }
        });

        this.cboDiaSemana.addActionListener(e -> this.filtrarHorarios());
        this.cboEstado.addActionListener(e -> this.filtrarHorarios());
    }

    private void filtrarHorarios() {
        String criterio = this.normalizar(this.txtBuscarMedico.getText());
        String[] palabras = criterio.split("\\s+");

        int diaSeleccionado = this.cboDiaSemana.getSelectedIndex();
        String estado = (String) this.cboEstado.getSelectedItem();

        this.horariosFiltrados = new java.util.ArrayList<>();
        this.modeloTabla.setRowCount(0);

        java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("HH:mm");

        for (modelo.HorarioAtencion horario : this.horarios) {
            modelo.Medico medico = horario.getMedico();

            if (diaSeleccionado > 0
                    && horario.getDiaSemana().getValue() != diaSeleccionado) {
                continue;
            }

            if ("Activos".equals(estado) && !horario.isActivo()) {
                continue;
            }

            if ("Inactivos".equals(estado) && horario.isActivo()) {
                continue;
            }

            String datos = this.normalizar(medico.getNombreCompleto() + " "+ medico.getNumeroDocumento() + " "
                    + medico.getNumeroColegiatura());

            boolean coincide = true;

            for (String palabra : palabras) {
                if (!datos.contains(palabra)) {
                    coincide = false;
                    break;
                }
            }

            if (!coincide) {
                continue;
            }

            this.horariosFiltrados.add(horario);

            this.modeloTabla.addRow(new Object[]{
                medico.getNombreCompleto(),
                medico.getEspecialidad().getNombre(),
                this.nombreDia(horario.getDiaSemana()),
                horario.getHoraInicio().format(formato),
                horario.getHoraFin().format(formato),
                horario.getDuracionConsultaMinutos(),
                horario.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto.trim().toLowerCase(java.util.Locale.ROOT);

        return java.text.Normalizer.normalize( valor, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }

    private String nombreDia(java.time.DayOfWeek dia) {
        String[] dias = {
            "", "Lunes", "Martes", "Miércoles", "Jueves",
            "Viernes", "Sábado", "Domingo"
        };

        return dias[dia.getValue()];
    }

    private java.awt.Frame obtenerVentanaPrincipal() {
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);

        return ventana instanceof java.awt.Frame ? (java.awt.Frame) ventana : null;
    }

    private modelo.HorarioAtencion obtenerSeleccionado() {
        int fila = this.tblHorarios.getSelectedRow();

        if (fila < 0) {
            javax.swing.JOptionPane.showMessageDialog( this, "Selecciona un horario de la tabla.");
            return null;
        }

        int filaModelo = this.tblHorarios.convertRowIndexToModel(fila);

        return this.horariosFiltrados.get(filaModelo);
    }

    private void nuevoHorario() {
        DlgHorario dialogo = new DlgHorario(this.obtenerVentanaPrincipal(), true);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarHorarios();
        }
    }

    private void editarHorario() {
        modelo.HorarioAtencion horario = this.obtenerSeleccionado();

        if (horario == null) {
            return;
        }

        DlgHorario dialogo = new DlgHorario(this.obtenerVentanaPrincipal(), true, horario);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarHorarios();
        }
    }

    private void cambiarEstadoHorario() {
        modelo.HorarioAtencion horario = this.obtenerSeleccionado();

        if (horario == null) {
            return;
        }

        boolean activar = !horario.isActivo();
        String accion = activar ? "activar" : "desactivar";

        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, "¿Deseas " + accion + " este horario de "
                + horario.getMedico().getNombreCompleto() + "?","Confirmar cambio",javax.swing.JOptionPane.YES_NO_OPTION);

        if (opcion != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try {
            this.horarioDAO.cambiarEstado(horario.getIdHorario(), activar);

            this.cargarHorarios();

        } catch (java.sql.SQLException | IllegalArgumentException | SecurityException e) {

            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Gestión de horarios",
                    javax.swing.JOptionPane.WARNING_MESSAGE);

            this.cargarHorarios();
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
        btnNuevoHorario = new javax.swing.JButton();
        pnlContenidoHorarios = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        txtBuscarMedico = new javax.swing.JTextField();
        cboDiaSemana = new javax.swing.JComboBox<>();
        cboEstado = new javax.swing.JComboBox<>();
        lblBuscarPaciente3 = new javax.swing.JLabel();
        lblBuscarPaciente4 = new javax.swing.JLabel();
        lblBuscarPaciente5 = new javax.swing.JLabel();
        scpHorarios = new javax.swing.JScrollPane();
        tblHorarios = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnEditarHorario = new javax.swing.JButton();
        btnCambiarEstado = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setPreferredSize(new java.awt.Dimension(400, 110));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Gestión de horarios");
        lblTitulo.setPreferredSize(new java.awt.Dimension(390, 36));

        lblDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDescripcion.setForeground(new java.awt.Color(113, 128, 150));
        lblDescripcion.setText("Configuración de los turnos de atención médica");
        lblDescripcion.setPreferredSize(new java.awt.Dimension(480, 25));

        btnNuevoHorario.setBackground(new java.awt.Color(8, 127, 137));
        btnNuevoHorario.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNuevoHorario.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoHorario.setText("Nuevo horario");
        btnNuevoHorario.addActionListener(this::btnNuevoHorarioActionPerformed);

        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 114, Short.MAX_VALUE)
                        .addComponent(btnNuevoHorario)))
                .addContainerGap())
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlEncabezadoLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                        .addComponent(btnNuevoHorario)
                        .addGap(15, 15, 15))))
        );

        add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlContenidoHorarios.setLayout(new java.awt.BorderLayout());

        pnlFiltros.setPreferredSize(new java.awt.Dimension(734, 80));

        txtBuscarMedico.setPreferredSize(new java.awt.Dimension(380, 38));

        cboDiaSemana.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboDiaSemana.setForeground(new java.awt.Color(51, 65, 85));
        cboDiaSemana.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos los días", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo" }));
        cboDiaSemana.setPreferredSize(new java.awt.Dimension(180, 38));
        cboDiaSemana.addActionListener(this::cboDiaSemanaActionPerformed);

        cboEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboEstado.setForeground(new java.awt.Color(51, 65, 85));
        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Activos", "Inactivos" }));
        cboEstado.setPreferredSize(new java.awt.Dimension(150, 38));

        lblBuscarPaciente3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente3.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente3.setText("Buscar médico");

        lblBuscarPaciente4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente4.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente4.setText("Día de atención");

        lblBuscarPaciente5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente5.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente5.setText("Estado");

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuscarMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBuscarPaciente3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBuscarPaciente4)
                    .addComponent(cboDiaSemana, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBuscarPaciente5))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscarPaciente3)
                    .addComponent(lblBuscarPaciente4)
                    .addComponent(lblBuscarPaciente5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboDiaSemana, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBuscarMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(11, Short.MAX_VALUE))
        );

        pnlContenidoHorarios.add(pnlFiltros, java.awt.BorderLayout.NORTH);

        tblHorarios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Médico", "Especialidad", "Día", "Hora inicio", "Hora fin", "Duración (min)", "Estado"
            }
        ));
        tblHorarios.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblHorarios.setRowHeight(30);
        tblHorarios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblHorarios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scpHorarios.setViewportView(tblHorarios);

        pnlContenidoHorarios.add(scpHorarios, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlAcciones.setPreferredSize(new java.awt.Dimension(400, 70));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnEditarHorario.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEditarHorario.setText("Editar horario");
        btnEditarHorario.setPreferredSize(new java.awt.Dimension(160, 40));
        btnEditarHorario.addActionListener(this::btnEditarHorarioActionPerformed);
        pnlAcciones.add(btnEditarHorario);

        btnCambiarEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCambiarEstado.setText("Cambiar estado");
        btnCambiarEstado.setPreferredSize(new java.awt.Dimension(160, 40));
        btnCambiarEstado.addActionListener(this::btnCambiarEstadoActionPerformed);
        pnlAcciones.add(btnCambiarEstado);

        pnlContenidoHorarios.add(pnlAcciones, java.awt.BorderLayout.PAGE_END);

        add(pnlContenidoHorarios, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevoHorarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoHorarioActionPerformed
        this.nuevoHorario();
    }//GEN-LAST:event_btnNuevoHorarioActionPerformed

    private void btnEditarHorarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarHorarioActionPerformed
        this.editarHorario();
    }//GEN-LAST:event_btnEditarHorarioActionPerformed

    private void btnCambiarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarEstadoActionPerformed
        this.cambiarEstadoHorario();
    }//GEN-LAST:event_btnCambiarEstadoActionPerformed

    private void cboDiaSemanaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboDiaSemanaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboDiaSemanaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCambiarEstado;
    private javax.swing.JButton btnEditarHorario;
    private javax.swing.JButton btnNuevoHorario;
    private javax.swing.JComboBox<String> cboDiaSemana;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JLabel lblBuscarPaciente3;
    private javax.swing.JLabel lblBuscarPaciente4;
    private javax.swing.JLabel lblBuscarPaciente5;
    private javax.swing.JLabel lblDescripcion;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlContenidoHorarios;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JScrollPane scpHorarios;
    private javax.swing.JTable tblHorarios;
    private javax.swing.JTextField txtBuscarMedico;
    // End of variables declaration//GEN-END:variables
}
