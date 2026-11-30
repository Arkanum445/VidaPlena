/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class DlgHorario extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DlgHorario.class.getName());
    private final dao.HorarioDAO horarioDAO = new dao.HorarioDAO();
    private final dao.MedicoDAO medicoDAO = new dao.MedicoDAO();

    private final java.util.List<modelo.Medico> medicos = new java.util.ArrayList<>();

    private modelo.HorarioAtencion horarioOriginal;
    private boolean guardado;

    /**
     * Creates new form DlgHorario
     */
    public DlgHorario(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.cargarMedicos();
        this.configurarHoras();
        this.getRootPane().setDefaultButton(this.btnGuardarHorario);
        this.setLocationRelativeTo(parent);
    }

    public DlgHorario(java.awt.Frame parent, boolean modal, modelo.HorarioAtencion horario) {

        this(parent, modal);
        this.horarioOriginal = horario;

        this.setTitle("Editar horario ");
        this.lblTitulo.setText("Editar horario");
        this.lblSubtitulo.setText("Actualiza los turnos de atención del médico");
        this.btnGuardarHorario.setText("Guardar cambios");

        this.cargarDatos();
    }

    public boolean isGuardado() {
        return this.guardado;
    }

    private void cargarMedicos() {
        this.medicos.clear();
        this.cboMedico.removeAllItems();
        this.cboMedico.addItem("Seleccione médico");

        try {
            for (modelo.Medico medico : this.medicoDAO.listar()) {
                if (medico.isActivo() && medico.getEspecialidad().isActiva()) {

                    this.medicos.add(medico);

                    this.cboMedico.addItem(medico.getNombreCompleto() + " — " + medico.getEspecialidad().getNombre());
                }
            }

        } catch (java.sql.SQLException e) {
            this.btnGuardarHorario.setEnabled(false);

            javax.swing.JOptionPane.showMessageDialog(this, "No se pudieron cargar los médicos:\n" + e.getMessage(), "Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
        }

        this.cboMedico.setSelectedIndex(0);
    }

    private void configurarHoras() {
        this.cboHoraInicio.removeAllItems();
        this.cboHoraFin.removeAllItems();

        this.cboHoraInicio.addItem("Seleccione hora");
        this.cboHoraFin.addItem("Seleccione hora");

        for (int minutos = 6 * 60; minutos <= 22 * 60; minutos += 15) {
            String hora = java.time.LocalTime.of(minutos / 60, minutos % 60).toString();

            this.cboHoraInicio.addItem(hora);
            this.cboHoraFin.addItem(hora);
        }

        this.cboHoraInicio.setSelectedIndex(0);
        this.cboHoraFin.setSelectedIndex(0);
    }

    private void cargarDatos() {
        modelo.Medico original = this.horarioOriginal.getMedico();
        int indice = -1;

        for (int i = 0; i < this.medicos.size(); i++) {
            if (this.medicos.get(i).getIdMedico() == original.getIdMedico()) {
                indice = i;
                break;
            }
        }

        if (indice < 0) {
            this.medicos.add(original);
            this.cboMedico.addItem(original.getNombreCompleto() + " — (inactivo)");
            indice = this.medicos.size() - 1;
        }

        this.cboMedico.setSelectedIndex(indice + 1);

        this.cboDiaSemana.setSelectedIndex(this.horarioOriginal.getDiaSemana().getValue() - 1);

        this.cboHoraInicio.setSelectedItem(this.horarioOriginal.getHoraInicio().toString());

        this.cboHoraFin.setSelectedItem(this.horarioOriginal.getHoraFin().toString());

        this.cboDuracion.setSelectedItem(String.valueOf(this.horarioOriginal.getDuracionConsultaMinutos()));
    }

    private void guardarHorario() {
        try {
            int indice = this.cboMedico.getSelectedIndex();

            if (indice <= 0) {
                throw new IllegalArgumentException("Selecciona un médico.");
            }

            if (this.cboHoraInicio.getSelectedIndex() <= 0 || this.cboHoraFin.getSelectedIndex() <= 0) {

                throw new IllegalArgumentException("Selecciona las horas de inicio y fin.");
            }

            modelo.HorarioAtencion horario = new modelo.HorarioAtencion();

            horario.setMedico(this.medicos.get(indice - 1));

            horario.setDiaSemana(java.time.DayOfWeek.of(this.cboDiaSemana.getSelectedIndex() + 1));

            horario.setHoraInicio(java.time.LocalTime.parse((String) this.cboHoraInicio.getSelectedItem()));

            horario.setHoraFin(java.time.LocalTime.parse((String) this.cboHoraFin.getSelectedItem()));

            horario.setDuracionConsultaMinutos(Integer.parseInt(this.cboDuracion.getSelectedItem().toString()));

            if (this.horarioOriginal == null) {
                this.horarioDAO.insertar(horario);

            } else {
                horario.setIdHorario(this.horarioOriginal.getIdHorario());
                horario.setActivo(this.horarioOriginal.isActivo());
                this.horarioDAO.actualizar(horario);
            }

            this.guardado = true;

            javax.swing.JOptionPane.showMessageDialog(this, this.horarioOriginal == null ? "Horario registrado correctamente."
                    : "Horario actualizado correctamente.");

            this.dispose();

        } catch (IllegalArgumentException | java.sql.SQLException | SecurityException e) {

            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Validación de horario", javax.swing.JOptionPane.WARNING_MESSAGE);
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

        pnlPrincipal = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblMedico = new javax.swing.JLabel();
        lblHoraInicio = new javax.swing.JLabel();
        lblHoraFin = new javax.swing.JLabel();
        lblDiaSemana = new javax.swing.JLabel();
        lblDuracion = new javax.swing.JLabel();
        cboMedico = new javax.swing.JComboBox<>();
        cboDiaSemana = new javax.swing.JComboBox<>();
        cboHoraInicio = new javax.swing.JComboBox<>();
        cboHoraFin = new javax.swing.JComboBox<>();
        cboDuracion = new javax.swing.JComboBox<>();
        btnCancelar = new javax.swing.JButton();
        btnGuardarHorario = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Registrar horario");
        setModal(true);
        setPreferredSize(new java.awt.Dimension(630, 580));
        setResizable(false);

        pnlPrincipal.setBackground(new java.awt.Color(255, 255, 255));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Registrar horario");
        lblTitulo.setPreferredSize(new java.awt.Dimension(400, 36));

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(113, 128, 150));
        lblSubtitulo.setText("Configura los turnos de atención del médico");
        lblSubtitulo.setPreferredSize(new java.awt.Dimension(540, 24));

        lblMedico.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblMedico.setForeground(new java.awt.Color(4, 65, 78));
        lblMedico.setText("Médico");

        lblHoraInicio.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblHoraInicio.setForeground(new java.awt.Color(4, 65, 78));
        lblHoraInicio.setText("Hora de inicio");

        lblHoraFin.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblHoraFin.setForeground(new java.awt.Color(4, 65, 78));
        lblHoraFin.setText("Hora de fin");

        lblDiaSemana.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblDiaSemana.setForeground(new java.awt.Color(4, 65, 78));
        lblDiaSemana.setText("Día de atención");

        lblDuracion.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblDuracion.setForeground(new java.awt.Color(4, 65, 78));
        lblDuracion.setText("Duración por consulta");

        cboMedico.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboMedico.setForeground(new java.awt.Color(51, 65, 85));
        cboMedico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione médico" }));
        cboMedico.setPreferredSize(new java.awt.Dimension(550, 40));

        cboDiaSemana.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboDiaSemana.setForeground(new java.awt.Color(51, 65, 85));
        cboDiaSemana.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo" }));
        cboDiaSemana.setPreferredSize(new java.awt.Dimension(550, 40));

        cboHoraInicio.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboHoraInicio.setForeground(new java.awt.Color(51, 65, 85));
        cboHoraInicio.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione hora" }));
        cboHoraInicio.setPreferredSize(new java.awt.Dimension(265, 40));

        cboHoraFin.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboHoraFin.setForeground(new java.awt.Color(51, 65, 85));
        cboHoraFin.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione hora" }));
        cboHoraFin.setPreferredSize(new java.awt.Dimension(265, 40));

        cboDuracion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboDuracion.setForeground(new java.awt.Color(51, 65, 85));
        cboDuracion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "15", "20", "30", "45", "60" }));
        cboDuracion.setPreferredSize(new java.awt.Dimension(265, 40));

        btnCancelar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(4, 65, 78));
        btnCancelar.setText("Cancelar");
        btnCancelar.setPreferredSize(new java.awt.Dimension(115, 40));
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);

        btnGuardarHorario.setBackground(new java.awt.Color(8, 127, 137));
        btnGuardarHorario.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnGuardarHorario.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarHorario.setText("Guardar horario");
        btnGuardarHorario.setPreferredSize(new java.awt.Dimension(185, 40));
        btnGuardarHorario.addActionListener(this::btnGuardarHorarioActionPerformed);

        javax.swing.GroupLayout pnlPrincipalLayout = new javax.swing.GroupLayout(pnlPrincipal);
        pnlPrincipal.setLayout(pnlPrincipalLayout);
        pnlPrincipalLayout.setHorizontalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDiaSemana, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(cboDiaSemana, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlPrincipalLayout.createSequentialGroup()
                            .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(cboHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblDuracion, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cboDuracion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cboHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(pnlPrincipalLayout.createSequentialGroup()
                            .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnGuardarHorario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        pnlPrincipalLayout.setVerticalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(lblMedico)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblDiaSemana)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboDiaSemana, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHoraInicio, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblHoraFin))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblDuracion)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboDuracion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarHorario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarHorarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarHorarioActionPerformed
        this.guardarHorario();
    }//GEN-LAST:event_btnGuardarHorarioActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardarHorario;
    private javax.swing.JComboBox<String> cboDiaSemana;
    private javax.swing.JComboBox<String> cboDuracion;
    private javax.swing.JComboBox<String> cboHoraFin;
    private javax.swing.JComboBox<String> cboHoraInicio;
    private javax.swing.JComboBox<String> cboMedico;
    private javax.swing.JLabel lblDiaSemana;
    private javax.swing.JLabel lblDuracion;
    private javax.swing.JLabel lblHoraFin;
    private javax.swing.JLabel lblHoraInicio;
    private javax.swing.JLabel lblMedico;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlPrincipal;
    // End of variables declaration//GEN-END:variables
}
