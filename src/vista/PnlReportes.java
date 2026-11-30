/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class PnlReportes extends javax.swing.JPanel {

    private final dao.CitaDAO citaDAO = new dao.CitaDAO();
    private final dao.EspecialidadDAO especialidadDAO = new dao.EspecialidadDAO();
    private final dao.MedicoDAO medicoDAO = new dao.MedicoDAO();

    private java.util.List<modelo.Cita> citas = new java.util.ArrayList<>();
    private java.util.List<modelo.Cita> citasFiltradas = new java.util.ArrayList<>();
    private java.util.List<modelo.Especialidad> especialidades = new java.util.ArrayList<>();
    private java.util.List<modelo.Medico> medicos = new java.util.ArrayList<>();
    private java.util.List<modelo.Medico> medicosCombo = new java.util.ArrayList<>();

    private javax.swing.table.DefaultTableModel modeloTabla;
    private boolean actualizando;

    /**
     * Creates new form PnlReportes
     */
    public PnlReportes() {
        initComponents();
        this.configurarFechas();
        this.configurarTabla();
        this.configurarEventos();
        this.cargarDatos();

        this.btnExportarPDF.setEnabled(true);
        this.btnGenerarComprobante.setEnabled(false);

        this.tblReportes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                this.btnGenerarComprobante.setEnabled(this.tblReportes.getSelectedRow() >= 0);
            }
        });
    }

    private void configurarFechas() {
        java.time.LocalDate hoy = java.time.LocalDate.now();
        java.time.ZoneId zona = java.time.ZoneId.systemDefault();

        this.spnFechaDesde.setValue(java.util.Date.from(hoy.minusDays(30).atStartOfDay(zona).toInstant()));

        this.spnFechaHasta.setValue(java.util.Date.from( hoy.atStartOfDay(zona).toInstant()));

        this.spnFechaDesde.setEditor(new javax.swing.JSpinner.DateEditor(this.spnFechaDesde, "dd/MM/yyyy"));

        this.spnFechaHasta.setEditor( new javax.swing.JSpinner.DateEditor( this.spnFechaHasta, "dd/MM/yyyy"));

        this.cboEstado.setSelectedItem("Todos");
    }

    private void configurarTabla() {
        this.modeloTabla = new javax.swing.table.DefaultTableModel(
                new Object[]{
                    "N.º cita", "Fecha", "Hora", "DNI paciente",
                    "Paciente", "Especialidad", "Médico", "Estado"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        this.tblReportes.setModel(this.modeloTabla);
        this.tblReportes.setRowHeight(30);
        this.tblReportes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        this.tblReportes.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);

        this.tblReportes.setFillsViewportHeight(true);
        this.tblReportes.getTableHeader().setReorderingAllowed(false);

        int[] anchos = {80, 110, 80, 120, 220, 180, 220, 120};

        for (int i = 0; i < anchos.length; i++) {
            this.tblReportes.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    public void cargarDatos() {
        try {
            this.citas = this.citaDAO.listar();
            this.especialidades = this.especialidadDAO.listar();
            this.medicos = this.medicoDAO.listar();

            this.actualizando = true;

            try {
                this.cboEspecialidad.removeAllItems();
                this.cboEspecialidad.addItem("Todas las especialidades");

                for (modelo.Especialidad especialidad : this.especialidades) {
                    this.cboEspecialidad.addItem(especialidad.getNombre());
                }

                this.cboEspecialidad.setSelectedIndex(0);
                this.actualizarMedicos();

            } finally {
                this.actualizando = false;
            }

            this.filtrarReportes();

        } catch (java.sql.SQLException | IllegalArgumentException e) {
            this.citas.clear();
            this.filtrarReportes();

            javax.swing.JOptionPane.showMessageDialog(this,"No se pudieron cargar los reportes:\n" + e.getMessage(),
                    "Reportes",javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarMedicos() {
        boolean anterior = this.actualizando;
        this.actualizando = true;

        try {
            this.medicosCombo.clear();
            this.cboMedico.removeAllItems();
            this.cboMedico.addItem("Todos los médicos");

            int indice = this.cboEspecialidad.getSelectedIndex();
            Integer idEspecialidad = null;

            if (indice > 0 && indice <= this.especialidades.size()) {
                idEspecialidad = this.especialidades.get(indice - 1).getIdEspecialidad();
            }

            for (modelo.Medico medico : this.medicos) {
                if (idEspecialidad == null|| medico.getEspecialidad().getIdEspecialidad() == idEspecialidad) {

                    this.medicosCombo.add(medico);
                    this.cboMedico.addItem(medico.getNombreCompleto() + " — " + medico.getNumeroDocumento());
                }
            }

            this.cboMedico.setSelectedIndex(0);

        } finally {
            this.actualizando = anterior;
        }
    }

    private void configurarEventos() {
        this.txtBuscarReporte.getDocument().addDocumentListener( new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarReportes();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarReportes();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarReportes();
            }
        });

        this.spnFechaDesde.addChangeListener(e -> this.filtrarReportes());

        this.spnFechaHasta.addChangeListener( e -> this.filtrarReportes());

        this.cboEstado.addActionListener( e -> this.filtrarReportes());

        this.cboEspecialidad.addActionListener(e -> {
            if (!this.actualizando) {
                this.actualizarMedicos();
                this.filtrarReportes();
            }
        });

        this.cboMedico.addActionListener( e -> this.filtrarReportes());
    }

    private void filtrarReportes() {
        if (this.actualizando || this.modeloTabla == null) {
            return;
        }

        java.time.ZoneId zona = java.time.ZoneId.systemDefault();

        java.time.LocalDate desde = ((java.util.Date) this.spnFechaDesde.getValue()).toInstant().atZone(zona).toLocalDate();

        java.time.LocalDate hasta = ((java.util.Date) this.spnFechaHasta.getValue()).toInstant().atZone(zona).toLocalDate();

        String[] palabras = this.normalizar(this.txtBuscarReporte.getText()).split("\\s+");

        String estado = (String) this.cboEstado.getSelectedItem();

        Integer idEspecialidad = null;
        int indiceEspecialidad = this.cboEspecialidad.getSelectedIndex();

        if (indiceEspecialidad > 0 && indiceEspecialidad <= this.especialidades.size()) {
            idEspecialidad = this.especialidades.get(indiceEspecialidad - 1).getIdEspecialidad();
        }

        Integer idMedico = null;
        int indiceMedico = this.cboMedico.getSelectedIndex();

        if (indiceMedico > 0 && indiceMedico <= this.medicosCombo.size()) {
            idMedico = this.medicosCombo.get(indiceMedico - 1).getIdMedico();
        }

        this.citasFiltradas = new java.util.ArrayList<>();
        this.modeloTabla.setRowCount(0);

        int programadas = 0;
        int atendidas = 0;
        int inasistencias = 0;

        java.time.format.DateTimeFormatter formatoFecha = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

        java.time.format.DateTimeFormatter formatoHora = java.time.format.DateTimeFormatter.ofPattern("HH:mm");

        if (!desde.isAfter(hasta)) {
            for (modelo.Cita cita : this.citas) {

                if (cita.getFecha().isBefore(desde)|| cita.getFecha().isAfter(hasta)) {
                    continue;
                }

                if (idEspecialidad != null && cita.getMedico().getEspecialidad().getIdEspecialidad() != idEspecialidad) {
                    continue;
                }

                if (idMedico != null&& cita.getMedico().getIdMedico() != idMedico) {
                    continue;
                }

                if ("Programadas".equals(estado)
                        && cita.getEstado() != modelo.Cita.Estado.PROGRAMADA) {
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

                String datos = this.normalizar(cita.getPaciente().getNumeroDocumento() + " " + cita.getPaciente().getNombreCompleto() + " "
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

                switch (cita.getEstado()) {
                    case PROGRAMADA:
                        programadas++;
                        break;
                    case ATENDIDA:
                        atendidas++;
                        break;
                    case NO_ASISTIO:
                        inasistencias++;
                        break;
                    default:
                        break;
                }

                this.modeloTabla.addRow(new Object[]{
                    cita.getIdCita(),
                    cita.getFecha().format(formatoFecha),
                    cita.getHoraInicio().format(formatoHora),
                    cita.getPaciente().getNumeroDocumento(),
                    cita.getPaciente().getNombreCompleto(),
                    cita.getMedico().getEspecialidad().getNombre(),
                    cita.getMedico().getNombreCompleto(),
                    this.nombreEstado(cita.getEstado())
                });
            }
        }

        this.lblTotalCitas.setText(String.valueOf(this.citasFiltradas.size()));

        this.lblProgramadas.setText(String.valueOf(programadas));
        this.lblAtendidas.setText(String.valueOf(atendidas));
        this.lblInasistencias.setText(String.valueOf(inasistencias));
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto.trim().toLowerCase(java.util.Locale.ROOT);

        return java.text.Normalizer.normalize(valor, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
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

    private java.io.File seleccionarArchivo(String nombre) {
        javax.swing.JFileChooser selector = new javax.swing.JFileChooser();

        selector.setDialogTitle("Guardar documento PDF");
        selector.setSelectedFile(new java.io.File(nombre));
        selector.setFileFilter( new javax.swing.filechooser.FileNameExtensionFilter("Documento PDF", "pdf"));

        if (selector.showSaveDialog(this)!= javax.swing.JFileChooser.APPROVE_OPTION) {
            return null;
        }

        java.io.File archivo = selector.getSelectedFile();

        if (!archivo.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            archivo = new java.io.File(archivo.getParentFile(), archivo.getName() + ".pdf");
        }

        if (archivo.exists()) {
            int opcion = javax.swing.JOptionPane.showConfirmDialog( this,"El archivo ya existe. ¿Deseas reemplazarlo?",
                    "Confirmar reemplazo",javax.swing.JOptionPane.YES_NO_OPTION);

            if (opcion != javax.swing.JOptionPane.YES_OPTION) {
                return null;
            }
        }

        return archivo;
    }

    private void exportarPDF() {
        if (this.citasFiltradas.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay citas para exportar.");
            return;
        }

        java.time.ZoneId zona = java.time.ZoneId.systemDefault();

        java.time.LocalDate desde = ((java.util.Date) this.spnFechaDesde.getValue()).toInstant().atZone(zona).toLocalDate();

        java.time.LocalDate hasta = ((java.util.Date) this.spnFechaHasta.getValue()).toInstant().atZone(zona).toLocalDate();

        if (desde.isAfter(hasta)) {
            javax.swing.JOptionPane.showMessageDialog(this, "La fecha inicial no puede superar la fecha final.");
            return;
        }

        java.io.File archivo = this.seleccionarArchivo("Reporte_Citas_VidaPlena.pdf");

        if (archivo == null) {
            return;
        }

        try {
            String filtros = "Estado: " + this.cboEstado.getSelectedItem()+ " | Especialidad: " + this.cboEspecialidad.getSelectedItem()
                    + " | Médico: " + this.cboMedico.getSelectedItem();

            if (!this.txtBuscarReporte.getText().isBlank()) {
                filtros += " | Búsqueda: " + this.txtBuscarReporte.getText().trim();
            }

            reportes.GeneradorPDF.exportarReporte(this.citasFiltradas, desde, hasta, filtros, archivo);

            javax.swing.JOptionPane.showMessageDialog(this, "Reporte PDF guardado correctamente.");

        } catch (java.io.IOException | IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Error al generar PDF",javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generarComprobante() {
        int fila = this.tblReportes.getSelectedRow();

        if (fila < 0) {
            javax.swing.JOptionPane.showMessageDialog( this, "Selecciona una cita de la tabla.");
            return;
        }

        int filaModelo = this.tblReportes.convertRowIndexToModel(fila);

        modelo.Cita cita = this.citasFiltradas.get(filaModelo);

        java.io.File archivo = this.seleccionarArchivo("Comprobante_Cita_" + cita.getIdCita() + ".pdf");

        if (archivo == null) {
            return;
        }

        try {
            reportes.GeneradorPDF.generarComprobante(cita, archivo);

            javax.swing.JOptionPane.showMessageDialog(this, "Comprobante guardado correctamente.");

        } catch (java.io.IOException | IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Error al generar comprobante",javax.swing.JOptionPane.ERROR_MESSAGE);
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
        btnExportarPDF = new javax.swing.JButton();
        pnlContenidoReportes = new javax.swing.JPanel();
        pnlSuperior = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        spnFechaDesde = new javax.swing.JSpinner();
        spnFechaHasta = new javax.swing.JSpinner();
        txtBuscarReporte = new javax.swing.JTextField();
        cboEstado = new javax.swing.JComboBox<>();
        cboEspecialidad = new javax.swing.JComboBox<>();
        cboMedico = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlTotal = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblTotalCitas = new javax.swing.JLabel();
        pnlProgramadas = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblProgramadas = new javax.swing.JLabel();
        pnlAtendidas = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        lblAtendidas = new javax.swing.JLabel();
        pnlInasistencias = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lblInasistencias = new javax.swing.JLabel();
        scpReportes = new javax.swing.JScrollPane();
        tblReportes = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnGenerarComprobante = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        pnlEncabezado.setBackground(new java.awt.Color(255, 255, 255));
        pnlEncabezado.setPreferredSize(new java.awt.Dimension(400, 115));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Reportes de citas médicas");
        lblTitulo.setPreferredSize(new java.awt.Dimension(420, 36));

        lblDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDescripcion.setForeground(new java.awt.Color(113, 128, 150));
        lblDescripcion.setText("Consulta y exportación de registros de atención");
        lblDescripcion.setPreferredSize(new java.awt.Dimension(480, 25));

        btnExportarPDF.setBackground(new java.awt.Color(8, 127, 137));
        btnExportarPDF.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnExportarPDF.setForeground(new java.awt.Color(255, 255, 255));
        btnExportarPDF.setText("Exportar PDF");
        btnExportarPDF.setPreferredSize(new java.awt.Dimension(165, 40));
        btnExportarPDF.addActionListener(this::btnExportarPDFActionPerformed);

        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 631, Short.MAX_VALUE)
                        .addComponent(btnExportarPDF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(17, 17, 17))))
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(36, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlEncabezadoLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnExportarPDF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        add(pnlEncabezado, java.awt.BorderLayout.NORTH);

        pnlContenidoReportes.setLayout(new java.awt.BorderLayout());

        pnlSuperior.setLayout(new java.awt.BorderLayout());

        pnlFiltros.setBackground(new java.awt.Color(245, 247, 250));
        pnlFiltros.setPreferredSize(new java.awt.Dimension(400, 205));

        spnFechaDesde.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnFechaDesde.setModel(new javax.swing.SpinnerDateModel());
        spnFechaDesde.setPreferredSize(new java.awt.Dimension(220, 38));

        spnFechaHasta.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnFechaHasta.setModel(new javax.swing.SpinnerDateModel());
        spnFechaHasta.setPreferredSize(new java.awt.Dimension(220, 38));

        txtBuscarReporte.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBuscarReporte.setPreferredSize(new java.awt.Dimension(850, 38));
        txtBuscarReporte.addActionListener(this::txtBuscarReporteActionPerformed);

        cboEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Programadas", "Atendidas", "Canceladas", "No asistió" }));
        cboEstado.setPreferredSize(new java.awt.Dimension(220, 38));

        cboEspecialidad.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboEspecialidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todas las especialidades" }));
        cboEspecialidad.setPreferredSize(new java.awt.Dimension(510, 38));

        cboMedico.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboMedico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos los médicos" }));
        cboMedico.setPreferredSize(new java.awt.Dimension(510, 38));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(4, 65, 78));
        jLabel1.setText("Fecha desde");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(4, 65, 78));
        jLabel2.setText("Fecha hasta");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(4, 65, 78));
        jLabel3.setText("Paciente o médico");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(4, 65, 78));
        jLabel4.setText("Estado");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(4, 65, 78));
        jLabel5.setText("Especialidad");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(4, 65, 78));
        jLabel6.setText("Médico");

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(spnFechaDesde, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlFiltrosLayout.createSequentialGroup()
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(spnFechaHasta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addGap(18, 18, 18)
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(txtBuscarReporte, javax.swing.GroupLayout.PREFERRED_SIZE, 788, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFiltrosLayout.createSequentialGroup()
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                                .addComponent(cboEspecialidad, 0, 1, Short.MAX_VALUE)
                                .addGap(18, 18, 18))
                            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(jLabel5)
                                .addGap(389, 389, 389)))
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(cboMedico, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addGap(9, 9, 9)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(spnFechaDesde, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnFechaHasta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBuscarReporte, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6))
                .addGap(5, 5, 5)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEspecialidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboMedico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlSuperior.add(pnlFiltros, java.awt.BorderLayout.NORTH);

        pnlIndicadores.setBackground(new java.awt.Color(245, 247, 250));
        pnlIndicadores.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 15, 18, 15));
        pnlIndicadores.setPreferredSize(new java.awt.Dimension(400, 140));
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 4, 16, 0));

        pnlTotal.setBackground(new java.awt.Color(235, 243, 247));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(90, 100, 120));
        jLabel7.setText("Total citas");

        lblTotalCitas.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblTotalCitas.setForeground(new java.awt.Color(0, 70, 100));
        lblTotalCitas.setText("0");

        javax.swing.GroupLayout pnlTotalLayout = new javax.swing.GroupLayout(pnlTotal);
        pnlTotal.setLayout(pnlTotalLayout);
        pnlTotalLayout.setHorizontalGroup(
            pnlTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(lblTotalCitas))
                .addContainerGap(229, Short.MAX_VALUE))
        );
        pnlTotalLayout.setVerticalGroup(
            pnlTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotalCitas)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        pnlIndicadores.add(pnlTotal);

        pnlProgramadas.setBackground(new java.awt.Color(237, 244, 236));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(90, 100, 120));
        jLabel8.setText("Programadas");

        lblProgramadas.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblProgramadas.setForeground(new java.awt.Color(0, 70, 100));
        lblProgramadas.setText("0");

        javax.swing.GroupLayout pnlProgramadasLayout = new javax.swing.GroupLayout(pnlProgramadas);
        pnlProgramadas.setLayout(pnlProgramadasLayout);
        pnlProgramadasLayout.setHorizontalGroup(
            pnlProgramadasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlProgramadasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlProgramadasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(lblProgramadas))
                .addContainerGap(206, Short.MAX_VALUE))
        );
        pnlProgramadasLayout.setVerticalGroup(
            pnlProgramadasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlProgramadasLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblProgramadas)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        pnlIndicadores.add(pnlProgramadas);

        pnlAtendidas.setBackground(new java.awt.Color(255, 248, 230));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(90, 100, 120));
        jLabel9.setText("Atendidas");

        lblAtendidas.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblAtendidas.setForeground(new java.awt.Color(0, 70, 100));
        lblAtendidas.setText("0");

        javax.swing.GroupLayout pnlAtendidasLayout = new javax.swing.GroupLayout(pnlAtendidas);
        pnlAtendidas.setLayout(pnlAtendidasLayout);
        pnlAtendidasLayout.setHorizontalGroup(
            pnlAtendidasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAtendidasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlAtendidasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addComponent(lblAtendidas))
                .addContainerGap(229, Short.MAX_VALUE))
        );
        pnlAtendidasLayout.setVerticalGroup(
            pnlAtendidasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAtendidasLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAtendidas)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        pnlIndicadores.add(pnlAtendidas);

        pnlInasistencias.setBackground(new java.awt.Color(248, 236, 236));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(90, 100, 120));
        jLabel10.setText("Inasistencias");

        lblInasistencias.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblInasistencias.setForeground(new java.awt.Color(0, 70, 100));
        lblInasistencias.setText("0");

        javax.swing.GroupLayout pnlInasistenciasLayout = new javax.swing.GroupLayout(pnlInasistencias);
        pnlInasistencias.setLayout(pnlInasistenciasLayout);
        pnlInasistenciasLayout.setHorizontalGroup(
            pnlInasistenciasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInasistenciasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlInasistenciasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(lblInasistencias))
                .addContainerGap(213, Short.MAX_VALUE))
        );
        pnlInasistenciasLayout.setVerticalGroup(
            pnlInasistenciasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInasistenciasLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblInasistencias)
                .addContainerGap(33, Short.MAX_VALUE))
        );

        pnlIndicadores.add(pnlInasistencias);

        pnlSuperior.add(pnlIndicadores, java.awt.BorderLayout.SOUTH);

        pnlContenidoReportes.add(pnlSuperior, java.awt.BorderLayout.NORTH);

        tblReportes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "N.° Cita", "Fecha", "Hora", "DNI Paciente", "Paciente", "Especialidad", "Médico", "Estado"
            }
        ));
        tblReportes.setRowHeight(30);
        tblReportes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblReportes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scpReportes.setViewportView(tblReportes);

        pnlContenidoReportes.add(scpReportes, java.awt.BorderLayout.CENTER);

        pnlAcciones.setPreferredSize(new java.awt.Dimension(400, 70));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnGenerarComprobante.setText("Generar comprobante");
        btnGenerarComprobante.setPreferredSize(new java.awt.Dimension(200, 40));
        btnGenerarComprobante.addActionListener(this::btnGenerarComprobanteActionPerformed);
        pnlAcciones.add(btnGenerarComprobante);

        pnlContenidoReportes.add(pnlAcciones, java.awt.BorderLayout.SOUTH);

        add(pnlContenidoReportes, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarReporteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarReporteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarReporteActionPerformed

    private void btnExportarPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPDFActionPerformed
        this.exportarPDF();
    }//GEN-LAST:event_btnExportarPDFActionPerformed

    private void btnGenerarComprobanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarComprobanteActionPerformed
        this.generarComprobante();
    }//GEN-LAST:event_btnGenerarComprobanteActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportarPDF;
    private javax.swing.JButton btnGenerarComprobante;
    private javax.swing.JComboBox<String> cboEspecialidad;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JComboBox<String> cboMedico;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblAtendidas;
    private javax.swing.JLabel lblDescripcion;
    private javax.swing.JLabel lblInasistencias;
    private javax.swing.JLabel lblProgramadas;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalCitas;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlAtendidas;
    private javax.swing.JPanel pnlContenidoReportes;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JPanel pnlInasistencias;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlProgramadas;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JScrollPane scpReportes;
    private javax.swing.JSpinner spnFechaDesde;
    private javax.swing.JSpinner spnFechaHasta;
    private javax.swing.JTable tblReportes;
    private javax.swing.JTextField txtBuscarReporte;
    // End of variables declaration//GEN-END:variables
}
