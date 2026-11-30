/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class DlgCita extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DlgCita.class.getName());
    private final dao.PacienteDAO pacienteDAO = new dao.PacienteDAO();
    private final dao.EspecialidadDAO especialidadDAO = new dao.EspecialidadDAO();
    private final dao.MedicoDAO medicoDAO = new dao.MedicoDAO();
    private final dao.HorarioDAO horarioDAO = new dao.HorarioDAO();
    private final dao.CitaDAO citaDAO = new dao.CitaDAO();
    private final controlador.PacienteControlador pacienteControlador = new controlador.PacienteControlador();
    private final controlador.CitaControlador citaControlador = new controlador.CitaControlador();
    private java.util.List<modelo.Paciente> pacientes = new java.util.ArrayList<>();
    private java.util.List<modelo.Paciente> pacientesFiltrados = new java.util.ArrayList<>();
    private java.util.List<modelo.Especialidad> especialidades = new java.util.ArrayList<>();
    private java.util.List<modelo.Medico> medicos = new java.util.ArrayList<>();
    private java.util.List<modelo.Medico> medicosFiltrados = new java.util.ArrayList<>();
    private java.util.List<modelo.HorarioAtencion> horarios = new java.util.ArrayList<>();
    private java.util.List<modelo.Cita> citas = new java.util.ArrayList<>();
    private boolean actualizando;
    private modelo.Cita citaOriginal;
    private boolean guardado;

    /**
     * Creates new form DlgCita
     */
    public DlgCita(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.spnFechaCita.setValue(new java.util.Date());
        this.spnFechaCita.setEditor(new javax.swing.JSpinner.DateEditor(this.spnFechaCita, "dd/MM/yyyy"));
        this.cargarDatos();
        this.configurarEventos();
        this.setLocationRelativeTo(parent);
    }

    private void cargarDatos() {
        try {
            this.pacientes = this.pacienteDAO.listar();
            this.especialidades = new java.util.ArrayList<>();
            this.medicos = this.medicoDAO.listar();
            this.horarios = this.horarioDAO.listar();
            this.citas = this.citaDAO.listar();

            for (modelo.Especialidad especialidad : this.especialidadDAO.listar()) {
                if (especialidad.isActiva()) {
                    this.especialidades.add(especialidad);
                }
            }

            this.cargarPacientes();
            this.cargarEspecialidades();
            this.cargarMedicos();
            this.cargarHorasDisponibles();

        } catch (java.sql.SQLException | IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "No se pudieron cargar los datos:\n" + e.getMessage(),
                    "Programación de citas", javax.swing.JOptionPane.ERROR_MESSAGE);

            this.btnConfirmarCita.setEnabled(false);
        }
    }

    private void cargarPacientes() {
        this.actualizando = true;

        try {
            this.pacientesFiltrados = this.pacienteControlador.filtrar(this.pacientes,this.txtBuscarPaciente.getText(), true);

            this.cboPaciente.removeAllItems();
            this.cboPaciente.addItem("Seleccione paciente");

            for (modelo.Paciente paciente : this.pacientesFiltrados) {
                this.cboPaciente.addItem( paciente.getNumeroDocumento() + " — " + paciente.getNombreCompleto());
            }

            this.cboPaciente.setSelectedIndex(0);

        } finally {
            this.actualizando = false;
        }

        this.cargarHorasDisponibles();
    }

    private void cargarEspecialidades() {
        this.cboEspecialidad.removeAllItems();
        this.cboEspecialidad.addItem("Seleccione especialidad");

        for (modelo.Especialidad especialidad : this.especialidades) {
            this.cboEspecialidad.addItem(especialidad.getNombre());
        }

        this.cboEspecialidad.setSelectedIndex(0);
    }

    private void cargarMedicos() {
        this.actualizando = true;

        try {
            this.medicosFiltrados.clear();

            this.cboMedico.removeAllItems();
            this.cboMedico.addItem("Seleccione médico");

            int indice = this.cboEspecialidad.getSelectedIndex();

            if (indice <= 0) {
                return;
            }

            int idEspecialidad = this.especialidades.get(indice - 1) .getIdEspecialidad();

            for (modelo.Medico medico : this.medicos) {
                if (medico.isActivo() && medico.getEspecialidad().isActiva() && medico.getEspecialidad().getIdEspecialidad() == idEspecialidad) {

                    this.medicosFiltrados.add(medico);
                    this.cboMedico.addItem(medico.getNombreCompleto());
                }
            }

            this.cboMedico.setSelectedIndex(0);

        } finally {
            this.actualizando = false;
        }
    }

    private void cargarHorasDisponibles() {
        if (this.actualizando) {
            return;
        }

        this.cboHoraDisponible.removeAllItems();
        this.cboHoraDisponible.addItem("Seleccione horario");

        int indicePaciente = this.cboPaciente.getSelectedIndex();
        int indiceMedico = this.cboMedico.getSelectedIndex();

        if (indicePaciente <= 0 || indiceMedico <= 0) {
            return;
        }

        try {
            modelo.Paciente paciente = this.pacientesFiltrados.get(indicePaciente - 1);

            modelo.Medico medico = this.medicosFiltrados.get(indiceMedico - 1);

            java.util.Date valor = (java.util.Date) this.spnFechaCita.getValue();

            java.time.LocalDate fecha = valor.toInstant() .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

            if (fecha.isBefore(java.time.LocalDate.now())) {
                return;
            }

            java.util.List<modelo.Cita> ocupadas = new java.util.ArrayList<>();

            for (modelo.Cita cita : this.citas) {
                if (this.citaOriginal == null || cita.getIdCita() != this.citaOriginal.getIdCita()) {
                    ocupadas.add(cita);
                }
            }

            java.util.List<java.time.LocalTime> disponibles = this.citaControlador.obtenerHorasDisponibles(paciente, medico, fecha, this.horarios, ocupadas);

            java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("HH:mm");

            for (java.time.LocalTime hora : disponibles) {
                this.cboHoraDisponible.addItem(hora.format(formato));
            }

            this.cboHoraDisponible.setSelectedIndex(0);

        } catch (IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Disponibilidad de citas", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private void configurarEventos() {
        this.txtBuscarPaciente.getDocument().addDocumentListener(  new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                cargarPacientes();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                cargarPacientes();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                cargarPacientes();
            }
        });

        this.cboPaciente.addActionListener( e -> this.cargarHorasDisponibles());

        this.cboEspecialidad.addActionListener(e -> {
            this.cargarMedicos();
            this.cargarHorasDisponibles();
        });

        this.cboMedico.addActionListener( e -> this.cargarHorasDisponibles());

        this.spnFechaCita.addChangeListener( e -> this.cargarHorasDisponibles());
    }

    public DlgCita(java.awt.Frame parent, boolean modal, modelo.Cita cita) {

        this(parent, modal);
        this.citaOriginal = cita;

        this.setTitle("Reprogramar cita — VidaPlena");
        this.lblTitulo.setText("Reprogramar cita médica");
        this.lblSubtitulo.setText( "Selecciona una nueva fecha y un horario disponible");
        this.btnConfirmarCita.setText("Guardar cambios");

        this.txtBuscarPaciente.setText(cita.getPaciente().getNumeroDocumento());

        for (int i = 0; i < this.pacientesFiltrados.size(); i++) {
            if (this.pacientesFiltrados.get(i).getIdPaciente() == cita.getPaciente().getIdPaciente()) {
                this.cboPaciente.setSelectedIndex(i + 1);
                break;
            }
        }

        this.txtBuscarPaciente.setEnabled(false);
        this.cboPaciente.setEnabled(false);

        for (int i = 0; i < this.especialidades.size(); i++) {
            if (this.especialidades.get(i).getIdEspecialidad() == cita.getMedico().getEspecialidad().getIdEspecialidad()) {
                this.cboEspecialidad.setSelectedIndex(i + 1);
                break;
            }
        }

        for (int i = 0; i < this.medicosFiltrados.size(); i++) {
            if (this.medicosFiltrados.get(i).getIdMedico() == cita.getMedico().getIdMedico()) {
                this.cboMedico.setSelectedIndex(i + 1);
                break;
            }
        }

        java.time.ZoneId zona = java.time.ZoneId.systemDefault();

        this.spnFechaCita.setValue(java.util.Date.from(cita.getFecha().atStartOfDay(zona).toInstant()));

        this.txtObservaciones.setText( cita.getObservaciones() == null ? "" : cita.getObservaciones());

        this.cargarHorasDisponibles();

        String hora = cita.getHoraInicio().format( java.time.format.DateTimeFormatter.ofPattern("HH:mm"));

        this.cboHoraDisponible.setSelectedItem(hora);
    }

    public boolean isGuardado() {
        return this.guardado;
    }

    private void confirmarCita() {
        try {
            int indicePaciente = this.cboPaciente.getSelectedIndex();
            int indiceMedico = this.cboMedico.getSelectedIndex();
            int indiceHora = this.cboHoraDisponible.getSelectedIndex();

            if (indicePaciente <= 0) {
                throw new IllegalArgumentException("Selecciona un paciente.");
            }

            if (indiceMedico <= 0) {
                throw new IllegalArgumentException( "Selecciona un médico.");
            }

            if (indiceHora <= 0) {
                throw new IllegalArgumentException( "Selecciona un horario disponible.");
            }

            modelo.Paciente paciente = this.pacientesFiltrados.get(indicePaciente - 1);

            modelo.Medico medico = this.medicosFiltrados.get(indiceMedico - 1);

            java.util.Date valor = (java.util.Date) this.spnFechaCita.getValue();

            java.time.LocalDate fecha = valor.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

            java.time.LocalTime hora = java.time.LocalTime.parse((String) this.cboHoraDisponible.getSelectedItem());

            String observaciones = this.txtObservaciones.getText();

            if (this.citaOriginal == null) {
                this.citaDAO.registrar(paciente.getIdPaciente(),medico.getIdMedico(),fecha, hora, observaciones);
            } else {
                this.citaDAO.reprogramar( this.citaOriginal.getIdCita(), medico.getIdMedico(),fecha, hora, observaciones);
            }

            this.guardado = true;

            javax.swing.JOptionPane.showMessageDialog(this,this.citaOriginal == null? "Cita programada correctamente."
                    : "Cita reprogramada correctamente.");

            this.dispose();

        } catch (IllegalArgumentException | java.sql.SQLException | SecurityException e) {

            javax.swing.JOptionPane.showMessageDialog( this, e.getMessage(),"Gestión de citas",javax.swing.JOptionPane.WARNING_MESSAGE);

            try {
                this.citas = this.citaDAO.listar();
                this.horarios = this.horarioDAO.listar();
                this.cargarHorasDisponibles();
            } catch (java.sql.SQLException ex) {
                this.btnConfirmarCita.setEnabled(false);
            }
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
        txtBuscarPaciente = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cboPaciente = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cboEspecialidad = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cboMedico = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        spnFechaCita = new javax.swing.JSpinner();
        jLabel6 = new javax.swing.JLabel();
        cboHoraDisponible = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        scpObservaciones = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        btnConfirmarCita = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Programar cita");
        setModal(true);
        setPreferredSize(new java.awt.Dimension(820, 720));
        setResizable(false);

        pnlPrincipal.setBackground(new java.awt.Color(255, 255, 255));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Programar cita médica");
        lblTitulo.setPreferredSize(new java.awt.Dimension(480, 36));

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(113, 128, 150));
        lblSubtitulo.setText("Selecciona el paciente y un horario disponible");
        lblSubtitulo.setPreferredSize(new java.awt.Dimension(620, 24));

        txtBuscarPaciente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBuscarPaciente.setForeground(new java.awt.Color(51, 65, 85));
        txtBuscarPaciente.setPreferredSize(new java.awt.Dimension(690, 40));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(4, 65, 78));
        jLabel1.setText("Buscar paciente por DNI, nombre o apellido");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(4, 65, 78));
        jLabel2.setText("Paciente");

        cboPaciente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboPaciente.setForeground(new java.awt.Color(51, 65, 85));
        cboPaciente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione paciente" }));
        cboPaciente.setPreferredSize(new java.awt.Dimension(690, 40));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(4, 65, 78));
        jLabel3.setText("Especialidad");

        cboEspecialidad.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboEspecialidad.setForeground(new java.awt.Color(51, 65, 85));
        cboEspecialidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione especialidad" }));
        cboEspecialidad.setPreferredSize(new java.awt.Dimension(330, 40));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(4, 65, 78));
        jLabel4.setText("Médico");

        cboMedico.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboMedico.setForeground(new java.awt.Color(51, 65, 85));
        cboMedico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione médico" }));
        cboMedico.setPreferredSize(new java.awt.Dimension(330, 40));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(4, 65, 78));
        jLabel5.setText("Fecha de atención");

        spnFechaCita.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnFechaCita.setModel(new javax.swing.SpinnerDateModel());
        spnFechaCita.setPreferredSize(new java.awt.Dimension(330, 40));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(4, 65, 78));
        jLabel6.setText("Horario disponible");

        cboHoraDisponible.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboHoraDisponible.setForeground(new java.awt.Color(51, 65, 85));
        cboHoraDisponible.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione horario" }));
        cboHoraDisponible.setPreferredSize(new java.awt.Dimension(330, 40));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(4, 65, 78));
        jLabel7.setText("Observaciones (opcional)");

        scpObservaciones.setPreferredSize(new java.awt.Dimension(690, 80));

        txtObservaciones.setColumns(20);
        txtObservaciones.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtObservaciones.setForeground(new java.awt.Color(51, 65, 85));
        txtObservaciones.setRows(5);
        scpObservaciones.setViewportView(txtObservaciones);

        btnConfirmarCita.setBackground(new java.awt.Color(8, 127, 137));
        btnConfirmarCita.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnConfirmarCita.setForeground(new java.awt.Color(255, 255, 255));
        btnConfirmarCita.setText("Confirmar cita");
        btnConfirmarCita.setPreferredSize(new java.awt.Dimension(180, 40));
        btnConfirmarCita.addActionListener(this::btnConfirmarCitaActionPerformed);

        btnCancelar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(4, 65, 78));
        btnCancelar.setText("Cancelar");
        btnCancelar.setPreferredSize(new java.awt.Dimension(120, 40));
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);

        javax.swing.GroupLayout pnlPrincipalLayout = new javax.swing.GroupLayout(pnlPrincipal);
        pnlPrincipal.setLayout(pnlPrincipalLayout);
        pnlPrincipalLayout.setHorizontalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalLayout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnConfirmarCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(scpObservaciones, javax.swing.GroupLayout.DEFAULT_SIZE, 721, Short.MAX_VALUE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                            .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(spnFechaCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cboHoraDisponible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                            .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(cboEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalLayout.createSequentialGroup()
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(249, 249, 249))
                                .addComponent(cboMedico, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addComponent(cboPaciente, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 303, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtBuscarPaciente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        pnlPrincipalLayout.setVerticalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubtitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 14, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBuscarPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboPaciente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(spnFechaCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboHoraDisponible, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scpObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnConfirmarCita, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(51, 51, 51))
        );

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnConfirmarCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarCitaActionPerformed
        this.confirmarCita();
    }//GEN-LAST:event_btnConfirmarCitaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnConfirmarCita;
    private javax.swing.JComboBox<String> cboEspecialidad;
    private javax.swing.JComboBox<String> cboHoraDisponible;
    private javax.swing.JComboBox<String> cboMedico;
    private javax.swing.JComboBox<String> cboPaciente;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JScrollPane scpObservaciones;
    private javax.swing.JSpinner spnFechaCita;
    private javax.swing.JTextField txtBuscarPaciente;
    private javax.swing.JTextArea txtObservaciones;
    // End of variables declaration//GEN-END:variables
}
