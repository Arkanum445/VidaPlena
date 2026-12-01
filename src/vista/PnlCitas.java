/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class PnlCitas extends javax.swing.JPanel {

    private final dao.CitaDAO citaDAO = new dao.CitaDAO();
    private java.util.List<modelo.Cita> citas = new java.util.ArrayList<>();
    private java.util.List<modelo.Cita> citasFiltradas = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel modeloTabla;

    /**
     * Creates new form PnlCitas
     */
    public PnlCitas() {
        initComponents();
        this.spnFecha.setEditor(new javax.swing.JSpinner.DateEditor(this.spnFecha, "dd/MM/yyyy"));
        this.configurarTabla();
        this.configurarFiltros();
        this.cargarCitas();
    }

    private void configurarTabla() {
        this.modeloTabla = new javax.swing.table.DefaultTableModel(
                new Object[]{
                    "N.º cita",
                    "Fecha",
                    "Hora",
                    "DNI paciente",
                    "Paciente",
                    "Especialidad",
                    "Médico",
                    "Estado"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        this.tblCitas.setModel(this.modeloTabla);
        this.tblCitas.setRowHeight(30);
        this.tblCitas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        this.tblCitas.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);

        this.tblCitas.setFillsViewportHeight(true);
        this.tblCitas.getTableHeader().setReorderingAllowed(false);

        int[] anchos = {75, 110, 75, 120, 220, 170, 220, 130};

        for (int i = 0; i < anchos.length; i++) {
            this.tblCitas.getColumnModel() .getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    private void configurarFiltros() {
        this.txtBuscarCita.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarCitas();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarCitas();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarCitas();
            }
        });

        this.spnFecha.addChangeListener(e -> this.filtrarCitas());

        this.chkTodasFechas.addActionListener(e -> {
            this.spnFecha.setEnabled(!this.chkTodasFechas.isSelected());
            this.filtrarCitas();
        });

        this.cboEstado.addActionListener(e -> this.filtrarCitas());
    }

    public void cargarCitas() {
        try {
            this.citas = this.citaDAO.listar();
            this.filtrarCitas();

        } catch (java.sql.SQLException | IllegalArgumentException e) {
            this.citas.clear();
            this.filtrarCitas();

            javax.swing.JOptionPane.showMessageDialog(this,"No se pudieron cargar las citas:\n" + e.getMessage(),"Gestión de citas",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarCitas() {
        String criterio = this.normalizar(this.txtBuscarCita.getText());
        String[] palabras = criterio.split("\\s+");

        java.util.Date fechaSpinner = (java.util.Date) this.spnFecha.getValue();

        java.time.LocalDate fechaSeleccionada = fechaSpinner.toInstant() .atZone(java.time.ZoneId.systemDefault()) .toLocalDate();

        String estado = (String) this.cboEstado.getSelectedItem();

        this.citasFiltradas = new java.util.ArrayList<>();
        this.modeloTabla.setRowCount(0);

        java.time.format.DateTimeFormatter fechaFormato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

        java.time.format.DateTimeFormatter horaFormato = java.time.format.DateTimeFormatter.ofPattern("HH:mm");

        for (modelo.Cita cita : this.citas) {

            if (!this.chkTodasFechas.isSelected() && !cita.getFecha().equals(fechaSeleccionada)) {
                continue;
            }

            if ("Programadas".equals(estado) && cita.getEstado() != modelo.Cita.Estado.PROGRAMADA) {
                continue;
            }

            if ("Atendidas".equals(estado) && cita.getEstado() != modelo.Cita.Estado.ATENDIDA) {
                continue;
            }

            if ("Canceladas".equals(estado) && cita.getEstado() != modelo.Cita.Estado.CANCELADA) {
                continue;
            }

            if ("No asistió".equals(estado) && cita.getEstado() != modelo.Cita.Estado.NO_ASISTIO) {
                continue;
            }

            String datos = this.normalizar( cita.getPaciente().getNumeroDocumento() + " " + cita.getPaciente().getNombreCompleto() + " "
                    + cita.getMedico().getNombreCompleto() + " " + cita.getMedico().getEspecialidad().getNombre());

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

            this.citasFiltradas.add(cita);

            this.modeloTabla.addRow(new Object[]{
                cita.getIdCita(),
                cita.getFecha().format(fechaFormato),
                cita.getHoraInicio().format(horaFormato),
                cita.getPaciente().getNumeroDocumento(),
                cita.getPaciente().getNombreCompleto(),
                cita.getMedico().getEspecialidad().getNombre(),
                cita.getMedico().getNombreCompleto(),
                this.nombreEstado(cita.getEstado())
            });
        }
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto.trim().toLowerCase(java.util.Locale.ROOT);

        return java.text.Normalizer.normalize( valor, java.text.Normalizer.Form.NFD) .replaceAll("\\p{M}+", "");
    }

    private String nombreEstado(modelo.Cita.Estado estado) {
        switch (estado) {
            case PROGRAMADA:
                return "Programada";
            case ATENDIDA:
                return "Atendida";
            case CANCELADA:
                return "Cancelada";
            case NO_ASISTIO:
                return "No asistió";
            default:
                return "";
        }
    }

    private java.awt.Frame obtenerVentanaPrincipal() {
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);

        return ventana instanceof java.awt.Frame ? (java.awt.Frame) ventana : null;
    }

    private modelo.Cita obtenerSeleccionada() {
        int fila = this.tblCitas.getSelectedRow();

        if (fila < 0) {
            javax.swing.JOptionPane.showMessageDialog( this, "Selecciona una cita de la tabla.");
            return null;
        }

        int filaModelo = this.tblCitas.convertRowIndexToModel(fila);
        return this.citasFiltradas.get(filaModelo);
    }

    private void nuevaCita() {
        DlgCita dialogo = new DlgCita( this.obtenerVentanaPrincipal(), true);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarCitas();
        }
    }

    private void reprogramarCita() {
        modelo.Cita cita = this.obtenerSeleccionada();

        if (cita == null) {
            return;
        }

        if (cita.getEstado() != modelo.Cita.Estado.PROGRAMADA || !cita.getFecha().atTime(cita.getHoraInicio()) .isAfter(java.time.LocalDateTime.now())) {

            javax.swing.JOptionPane.showMessageDialog( this, "Solo puedes reprogramar citas futuras.");
            return;
        }

        DlgCita dialogo = new DlgCita( this.obtenerVentanaPrincipal(), true, cita);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarCitas();
        }
    }

    private void cambiarEstadoCita(modelo.Cita.Estado estado) {
        modelo.Cita cita = this.obtenerSeleccionada();

        if (cita == null) {
            return;
        }

        if (cita.getEstado() != modelo.Cita.Estado.PROGRAMADA) {
            javax.swing.JOptionPane.showMessageDialog( this, "La cita ya fue finalizada o cancelada.");
            return;
        }

        String mensaje;

        switch (estado) {
            case CANCELADA:
                mensaje = "¿Deseas cancelar la cita seleccionada?";
                break;

            case ATENDIDA:
                mensaje = "¿Confirmas que el paciente fue atendido por:\n"
                        + cita.getMedico().getNombreCompleto() + "?";
                break;

            case NO_ASISTIO:
                mensaje = "¿Confirmas que el paciente no asistió?";
                break;

            default:
                return;
        }

        int opcion = javax.swing.JOptionPane.showConfirmDialog(this,mensaje, "Confirmar operación", javax.swing.JOptionPane.YES_NO_OPTION);

        if (opcion != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try {
            this.citaDAO.cambiarEstado(cita.getIdCita(), estado);

            javax.swing.JOptionPane.showMessageDialog( this, "Estado de la cita actualizado correctamente.");

            this.cargarCitas();

        } catch (java.sql.SQLException | IllegalArgumentException | SecurityException e) {

            javax.swing.JOptionPane.showMessageDialog( this, e.getMessage(), "Gestión de citas", javax.swing.JOptionPane.WARNING_MESSAGE);

            this.cargarCitas();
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
        btnNuevaCita = new javax.swing.JButton();
        pnlContenidoCitas = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        txtBuscarCita = new javax.swing.JTextField();
        spnFecha = new javax.swing.JSpinner();
        chkTodasFechas = new javax.swing.JCheckBox();
        cboEstado = new javax.swing.JComboBox<>();
        lblBuscarPaciente = new javax.swing.JLabel();
        lblBuscarPaciente1 = new javax.swing.JLabel();
        lblBuscarPaciente2 = new javax.swing.JLabel();
        scpCitas = new javax.swing.JScrollPane();
        tblCitas = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnReprogramar = new javax.swing.JButton();
        btnCancelarCita = new javax.swing.JButton();
        btnMarcarAtendida = new javax.swing.JButton();
        btnMarcarInasistencia = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setPreferredSize(new java.awt.Dimension(400, 110));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Gestión de citas médicas");
        lblTitulo.setPreferredSize(new java.awt.Dimension(420, 36));

        lblDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDescripcion.setForeground(new java.awt.Color(113, 128, 150));
        lblDescripcion.setText("Programación, seguimiento y control de asistencia");
        lblDescripcion.setPreferredSize(new java.awt.Dimension(540, 25));

        btnNuevaCita.setBackground(new java.awt.Color(8, 127, 137));
        btnNuevaCita.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNuevaCita.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaCita.setText("Nueva cita");
        btnNuevaCita.setFocusPainted(false);
        btnNuevaCita.setPreferredSize(new java.awt.Dimension(165, 40));
        btnNuevaCita.addActionListener(this::btnNuevaCitaActionPerformed);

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 176, Short.MAX_VALUE)
                        .addComponent(btnNuevaCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 37, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnNuevaCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlContenidoCitas.setBackground(new java.awt.Color(245, 247, 250));
        pnlContenidoCitas.setLayout(new java.awt.BorderLayout());

        pnlFiltros.setBackground(new java.awt.Color(255, 255, 255));
        pnlFiltros.setPreferredSize(new java.awt.Dimension(400, 90));

        txtBuscarCita.setPreferredSize(new java.awt.Dimension(380, 38));

        spnFecha.setModel(new javax.swing.SpinnerDateModel());
        spnFecha.setPreferredSize(new java.awt.Dimension(150, 38));

        chkTodasFechas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        chkTodasFechas.setText("Todas las fechas");
        chkTodasFechas.setPreferredSize(new java.awt.Dimension(135, 30));

        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Programadas", "Atendidas", "Canceladas", "No asistió" }));
        cboEstado.setPreferredSize(new java.awt.Dimension(170, 38));

        lblBuscarPaciente.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente.setText("Fecha de cita");

        lblBuscarPaciente1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente1.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente1.setText("Buscar por documento, paciente, médico o especialidad");

        lblBuscarPaciente2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBuscarPaciente2.setForeground(new java.awt.Color(4, 65, 78));
        lblBuscarPaciente2.setText("Estado");

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuscarCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBuscarPaciente1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFiltrosLayout.createSequentialGroup()
                        .addComponent(spnFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(chkTodasFechas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblBuscarPaciente))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBuscarPaciente2)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap(10, Short.MAX_VALUE)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBuscarPaciente)
                    .addComponent(lblBuscarPaciente1)
                    .addComponent(lblBuscarPaciente2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkTodasFechas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        pnlContenidoCitas.add(pnlFiltros, java.awt.BorderLayout.NORTH);

        tblCitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "N.º cita", "Fecha", "Hora", "DNI paciente", "Paciente", "Especialidad", "Médico", "Estado"
            }
        ));
        tblCitas.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblCitas.setRowHeight(30);
        tblCitas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblCitas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scpCitas.setViewportView(tblCitas);

        pnlContenidoCitas.add(scpCitas, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlAcciones.setPreferredSize(new java.awt.Dimension(400, 70));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnReprogramar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnReprogramar.setText("Reprogramar");
        btnReprogramar.setPreferredSize(new java.awt.Dimension(155, 40));
        btnReprogramar.addActionListener(this::btnReprogramarActionPerformed);
        pnlAcciones.add(btnReprogramar);

        btnCancelarCita.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancelarCita.setText("Cancelar cita");
        btnCancelarCita.setPreferredSize(new java.awt.Dimension(145, 40));
        btnCancelarCita.addActionListener(this::btnCancelarCitaActionPerformed);
        pnlAcciones.add(btnCancelarCita);

        btnMarcarAtendida.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnMarcarAtendida.setText("Marcar atendida");
        btnMarcarAtendida.setPreferredSize(new java.awt.Dimension(165, 40));
        btnMarcarAtendida.addActionListener(this::btnMarcarAtendidaActionPerformed);
        pnlAcciones.add(btnMarcarAtendida);

        btnMarcarInasistencia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnMarcarInasistencia.setText("Marcar no asistió");
        btnMarcarInasistencia.setPreferredSize(new java.awt.Dimension(175, 40));
        btnMarcarInasistencia.addActionListener(this::btnMarcarInasistenciaActionPerformed);
        pnlAcciones.add(btnMarcarInasistencia);

        pnlContenidoCitas.add(pnlAcciones, java.awt.BorderLayout.PAGE_END);

        add(pnlContenidoCitas, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevaCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaCitaActionPerformed
        this.nuevaCita();
    }//GEN-LAST:event_btnNuevaCitaActionPerformed

    private void btnReprogramarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReprogramarActionPerformed
        this.reprogramarCita();
    }//GEN-LAST:event_btnReprogramarActionPerformed

    private void btnCancelarCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCitaActionPerformed
        this.cambiarEstadoCita(modelo.Cita.Estado.CANCELADA);
    }//GEN-LAST:event_btnCancelarCitaActionPerformed

    private void btnMarcarAtendidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarcarAtendidaActionPerformed
        this.cambiarEstadoCita(modelo.Cita.Estado.ATENDIDA);
    }//GEN-LAST:event_btnMarcarAtendidaActionPerformed

    private void btnMarcarInasistenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarcarInasistenciaActionPerformed
        this.cambiarEstadoCita(modelo.Cita.Estado.NO_ASISTIO);
    }//GEN-LAST:event_btnMarcarInasistenciaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelarCita;
    private javax.swing.JButton btnMarcarAtendida;
    private javax.swing.JButton btnMarcarInasistencia;
    private javax.swing.JButton btnNuevaCita;
    private javax.swing.JButton btnReprogramar;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JCheckBox chkTodasFechas;
    private javax.swing.JLabel lblBuscarPaciente;
    private javax.swing.JLabel lblBuscarPaciente1;
    private javax.swing.JLabel lblBuscarPaciente2;
    private javax.swing.JLabel lblDescripcion;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlContenidoCitas;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JScrollPane scpCitas;
    private javax.swing.JSpinner spnFecha;
    private javax.swing.JTable tblCitas;
    private javax.swing.JTextField txtBuscarCita;
    // End of variables declaration//GEN-END:variables
}
