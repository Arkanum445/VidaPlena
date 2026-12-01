/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class FrmMenuPrincipal extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmMenuPrincipal.class.getName());
    private PnlPacientes panelPacientes;
    private PnlEspecialidades panelEspecialidades;
    private PnlMedicos panelMedicos;
    private PnlHorarios panelHorarios;
    private PnlCitas panelCitas;
    private PnlReportes panelReportes;
    private PnlUsuarios panelUsuarios;
    private PnlInicio resumenInicio;

    /**
     * Creates new form FrmMenuPrincipal
     */
    public FrmMenuPrincipal() {
        initComponents();
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        seguridad.SesionUsuario usuario = seguridad.SesionUsuario.getActual();

        if (usuario == null) {
            throw new IllegalStateException("No existe una sesión activa.");
        }

        this.lblUsuarioSesion.setText(usuario.getNombreUsuario() + " | " + usuario.getRol());

        this.configurarMenuLateral();
        this.resumenInicio = new PnlInicio();

        this.pnlInicio.removeAll();
        this.pnlInicio.setLayout(new java.awt.BorderLayout());
        this.pnlInicio.add(this.resumenInicio, java.awt.BorderLayout.CENTER);

        this.pnlInicio.revalidate();
        this.pnlInicio.repaint();
        this.seleccionarBoton(this.btnInicio);
    }

    private void configurarMenuLateral() {

        boolean administrador = seguridad.SesionUsuario.esAdministrador();

        this.pnlMenuLateral.removeAll();
        this.pnlMenuLateral.setLayout(new java.awt.BorderLayout());
        this.pnlMenuLateral.setPreferredSize(new java.awt.Dimension(235, 750));
        this.pnlMenuLateral.setBackground(new java.awt.Color(6, 59, 73));
        this.pnlMenuLateral.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 12, 20, 12));

        javax.swing.JPanel pnlNavegacion = new javax.swing.JPanel();

        pnlNavegacion.setOpaque(false);
        pnlNavegacion.setLayout(new javax.swing.BoxLayout(pnlNavegacion, javax.swing.BoxLayout.Y_AXIS));

        // Identidad institucional
        javax.swing.JLabel lblLogo = new javax.swing.JLabel(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo.png")));

        lblLogo.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        javax.swing.JLabel lblCentro = new javax.swing.JLabel("CENTRO DE SALUD");
        lblCentro.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        lblCentro.setForeground(new java.awt.Color(205, 225, 230));
        lblCentro.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        javax.swing.JLabel lblNombre = new javax.swing.JLabel("VidaPlena");
        lblNombre.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 27));
        lblNombre.setForeground(java.awt.Color.WHITE);
        lblNombre.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        javax.swing.JLabel lblDescripcion = new javax.swing.JLabel("Gestión de citas médicas");
        lblDescripcion.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        lblDescripcion.setForeground(new java.awt.Color(160, 195, 205));
        lblDescripcion.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        pnlNavegacion.add(lblLogo);
        pnlNavegacion.add(javax.swing.Box.createVerticalStrut(5));
        pnlNavegacion.add(lblCentro);
        pnlNavegacion.add(lblNombre);
        pnlNavegacion.add(lblDescripcion);
        pnlNavegacion.add(javax.swing.Box.createVerticalStrut(20));

        // Separador
        javax.swing.JSeparator separador = new javax.swing.JSeparator();
        separador.setForeground(new java.awt.Color(52, 96, 108));
        separador.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 1));

        pnlNavegacion.add(separador);
        pnlNavegacion.add(javax.swing.Box.createVerticalStrut(15));

        javax.swing.JLabel lblMenu = new javax.swing.JLabel("MENÚ PRINCIPAL");
        lblMenu.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
        lblMenu.setForeground(new java.awt.Color(160, 195, 205));
        lblMenu.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        pnlNavegacion.add(lblMenu);
        pnlNavegacion.add(javax.swing.Box.createVerticalStrut(12));

        // Navegación según el rol
        javax.swing.JButton[] botones = {
            this.btnInicio,
            this.btnPacientes,
            this.btnCitas,
            this.btnEspecialidades,
            this.btnMedicos,
            this.btnHorarios,
            this.btnReportes,
            this.btnUsuarios
        };

        for (javax.swing.JButton boton : botones) {

            boolean exclusivoAdministrador = boton == this.btnEspecialidades || boton == this.btnMedicos || boton == this.btnHorarios
                    || boton == this.btnUsuarios;

            boolean permitido = administrador || !exclusivoAdministrador;

            boton.setVisible(permitido);

            if (!permitido) {
                continue;
            }

            boton.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
            boton.setPreferredSize(new java.awt.Dimension(211, 42));
            boton.setMinimumSize(new java.awt.Dimension(211, 42));
            boton.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 42));

            pnlNavegacion.add(boton);
            pnlNavegacion.add(javax.swing.Box.createVerticalStrut(8));
        }

        // Pie del menú
        javax.swing.JPanel pnlInferior = new javax.swing.JPanel();

        pnlInferior.setOpaque(false);
        pnlInferior.setLayout(new javax.swing.BoxLayout(pnlInferior, javax.swing.BoxLayout.Y_AXIS));

        this.btnCerrarSesion.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        this.btnCerrarSesion.setPreferredSize(new java.awt.Dimension(211, 42));
        this.btnCerrarSesion.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 42));

        javax.swing.JLabel lblVersion = new javax.swing.JLabel("VidaPlena · Versión 1.0");
        lblVersion.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 10));
        lblVersion.setForeground(new java.awt.Color(160, 195, 205));
        lblVersion.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        pnlInferior.add(this.btnCerrarSesion);
        pnlInferior.add(javax.swing.Box.createVerticalStrut(12));
        pnlInferior.add(lblVersion);

        this.pnlMenuLateral.add(pnlNavegacion, java.awt.BorderLayout.NORTH);
        this.pnlMenuLateral.add(pnlInferior, java.awt.BorderLayout.SOUTH);

        this.pnlMenuLateral.revalidate();
        this.pnlMenuLateral.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMenuLateral = new javax.swing.JPanel();
        btnInicio = new javax.swing.JButton();
        btnPacientes = new javax.swing.JButton();
        btnCitas = new javax.swing.JButton();
        btnEspecialidades = new javax.swing.JButton();
        btnMedicos = new javax.swing.JButton();
        btnHorarios = new javax.swing.JButton();
        btnReportes = new javax.swing.JButton();
        btnUsuarios = new javax.swing.JButton();
        btnCerrarSesion = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        pnlPrincipal = new javax.swing.JPanel();
        pnlCabecera = new javax.swing.JPanel();
        lblTituloSeccion = new javax.swing.JLabel();
        lblUsuarioSesion = new javax.swing.JLabel();
        pnlContenido = new javax.swing.JPanel();
        pnlInicio = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Centro de Salud VidaPlena");
        setMinimumSize(new java.awt.Dimension(1000, 650));
        setPreferredSize(new java.awt.Dimension(1200, 750));

        pnlMenuLateral.setBackground(new java.awt.Color(6, 59, 73));
        pnlMenuLateral.setPreferredSize(new java.awt.Dimension(235, 750));

        btnInicio.setBackground(new java.awt.Color(11, 73, 87));
        btnInicio.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnInicio.setForeground(new java.awt.Color(255, 255, 255));
        btnInicio.setText("Inicio");
        btnInicio.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnInicio.setFocusPainted(false);
        btnInicio.setPreferredSize(new java.awt.Dimension(205, 42));
        btnInicio.addActionListener(this::btnInicioActionPerformed);

        btnPacientes.setBackground(new java.awt.Color(11, 73, 87));
        btnPacientes.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnPacientes.setForeground(new java.awt.Color(255, 255, 255));
        btnPacientes.setText("Pacientes");
        btnPacientes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnPacientes.setFocusPainted(false);
        btnPacientes.setPreferredSize(new java.awt.Dimension(205, 42));
        btnPacientes.addActionListener(this::btnPacientesActionPerformed);

        btnCitas.setBackground(new java.awt.Color(11, 73, 87));
        btnCitas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCitas.setForeground(new java.awt.Color(255, 255, 255));
        btnCitas.setText("Citas");
        btnCitas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnCitas.setFocusPainted(false);
        btnCitas.setPreferredSize(new java.awt.Dimension(205, 42));
        btnCitas.addActionListener(this::btnCitasActionPerformed);

        btnEspecialidades.setBackground(new java.awt.Color(11, 73, 87));
        btnEspecialidades.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEspecialidades.setForeground(new java.awt.Color(255, 255, 255));
        btnEspecialidades.setText("Especialidades");
        btnEspecialidades.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnEspecialidades.setFocusPainted(false);
        btnEspecialidades.setPreferredSize(new java.awt.Dimension(205, 42));
        btnEspecialidades.addActionListener(this::btnEspecialidadesActionPerformed);

        btnMedicos.setBackground(new java.awt.Color(11, 73, 87));
        btnMedicos.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnMedicos.setForeground(new java.awt.Color(255, 255, 255));
        btnMedicos.setText("Médicos");
        btnMedicos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnMedicos.setFocusPainted(false);
        btnMedicos.setPreferredSize(new java.awt.Dimension(205, 42));
        btnMedicos.addActionListener(this::btnMedicosActionPerformed);

        btnHorarios.setBackground(new java.awt.Color(11, 73, 87));
        btnHorarios.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnHorarios.setForeground(new java.awt.Color(255, 255, 255));
        btnHorarios.setText("Horarios");
        btnHorarios.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnHorarios.setFocusPainted(false);
        btnHorarios.setPreferredSize(new java.awt.Dimension(205, 42));
        btnHorarios.addActionListener(this::btnHorariosActionPerformed);

        btnReportes.setBackground(new java.awt.Color(11, 73, 87));
        btnReportes.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnReportes.setForeground(new java.awt.Color(255, 255, 255));
        btnReportes.setText("Reportes");
        btnReportes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnReportes.setFocusPainted(false);
        btnReportes.setPreferredSize(new java.awt.Dimension(205, 42));
        btnReportes.addActionListener(this::btnReportesActionPerformed);

        btnUsuarios.setBackground(new java.awt.Color(11, 73, 87));
        btnUsuarios.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnUsuarios.setForeground(new java.awt.Color(255, 255, 255));
        btnUsuarios.setText("Usuarios");
        btnUsuarios.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnUsuarios.setFocusPainted(false);
        btnUsuarios.setPreferredSize(new java.awt.Dimension(205, 42));
        btnUsuarios.addActionListener(this::btnUsuariosActionPerformed);

        btnCerrarSesion.setBackground(new java.awt.Color(11, 73, 87));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrarSesion.setText("Cerrar sesión");
        btnCerrarSesion.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(55, 104, 116)));
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.setPreferredSize(new java.awt.Dimension(205, 42));
        btnCerrarSesion.addActionListener(this::btnCerrarSesionActionPerformed);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo.png"))); // NOI18N

        javax.swing.GroupLayout pnlMenuLateralLayout = new javax.swing.GroupLayout(pnlMenuLateral);
        pnlMenuLateral.setLayout(pnlMenuLateralLayout);
        pnlMenuLateralLayout.setHorizontalGroup(
            pnlMenuLateralLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLateralLayout.createSequentialGroup()
                .addGroup(pnlMenuLateralLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlMenuLateralLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlMenuLateralLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnPacientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEspecialidades, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnMedicos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCitas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnReportes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnHorarios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlMenuLateralLayout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addComponent(jLabel1)))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        pnlMenuLateralLayout.setVerticalGroup(
            pnlMenuLateralLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLateralLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 32, Short.MAX_VALUE)
                .addComponent(btnInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42)
                .addComponent(btnPacientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnCitas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnEspecialidades, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnMedicos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnHorarios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnReportes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(73, 73, 73)
                .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        getContentPane().add(pnlMenuLateral, java.awt.BorderLayout.WEST);

        pnlPrincipal.setBackground(new java.awt.Color(245, 247, 250));
        pnlPrincipal.setLayout(new java.awt.BorderLayout());

        pnlCabecera.setBackground(new java.awt.Color(234, 244, 245));
        pnlCabecera.setPreferredSize(new java.awt.Dimension(245, 75));

        lblTituloSeccion.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTituloSeccion.setForeground(new java.awt.Color(4, 65, 78));
        lblTituloSeccion.setText("Inicio");

        lblUsuarioSesion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblUsuarioSesion.setForeground(new java.awt.Color(71, 85, 105));
        lblUsuarioSesion.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUsuarioSesion.setText("Usuario | Rol");
        lblUsuarioSesion.setPreferredSize(new java.awt.Dimension(280, 30));

        javax.swing.GroupLayout pnlCabeceraLayout = new javax.swing.GroupLayout(pnlCabecera);
        pnlCabecera.setLayout(pnlCabeceraLayout);
        pnlCabeceraLayout.setHorizontalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTituloSeccion)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 243, Short.MAX_VALUE)
                .addComponent(lblUsuarioSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );
        pnlCabeceraLayout.setVerticalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTituloSeccion)
                    .addComponent(lblUsuarioSesion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(35, Short.MAX_VALUE))
        );

        pnlPrincipal.add(pnlCabecera, java.awt.BorderLayout.NORTH);

        pnlContenido.setBackground(new java.awt.Color(245, 247, 250));
        pnlContenido.setLayout(new java.awt.CardLayout());

        javax.swing.GroupLayout pnlInicioLayout = new javax.swing.GroupLayout(pnlInicio);
        pnlInicio.setLayout(pnlInicioLayout);
        pnlInicioLayout.setHorizontalGroup(
            pnlInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 499, Short.MAX_VALUE)
        );
        pnlInicioLayout.setVerticalGroup(
            pnlInicioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 713, Short.MAX_VALUE)
        );

        pnlContenido.add(pnlInicio, "card2");

        pnlPrincipal.add(pnlContenido, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnInicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInicioActionPerformed

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();
        layout.first(this.pnlContenido);
        this.resumenInicio.cargarDatos();
        this.lblTituloSeccion.setText("Inicio");
        this.seleccionarBoton(this.btnInicio);
        this.pnlContenido.revalidate();
        this.pnlContenido.repaint();

    }//GEN-LAST:event_btnInicioActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, "¿Deseas cerrar la sesión actual?", "Cerrar sesión",
                javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE);

        if (opcion == javax.swing.JOptionPane.YES_OPTION) {
            FrmLogin login = new FrmLogin();

            seguridad.SesionUsuario.cerrar();

            login.setLocationRelativeTo(null);
            login.setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void btnPacientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPacientesActionPerformed
        if (this.panelPacientes == null) {
            this.panelPacientes = new PnlPacientes();
            this.pnlContenido.add(this.panelPacientes, "PACIENTES");
        } else {
            this.panelPacientes.cargarPacientes();
        }

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();

        layout.show(this.pnlContenido, "PACIENTES");
        this.lblTituloSeccion.setText("Pacientes");
        this.seleccionarBoton(this.btnPacientes);
    }//GEN-LAST:event_btnPacientesActionPerformed

    private void btnEspecialidadesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEspecialidadesActionPerformed
        if (!seguridad.SesionUsuario.esAdministrador()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No tienes permiso para administrar especialidades.");
            return;
        }

        if (this.panelEspecialidades == null) {
            this.panelEspecialidades = new PnlEspecialidades();
            this.pnlContenido.add(this.panelEspecialidades, "ESPECIALIDADES");
        } else {
            this.panelEspecialidades.cargarEspecialidades();
        }

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();

        layout.show(this.pnlContenido, "ESPECIALIDADES");
        this.lblTituloSeccion.setText("Especialidades");
        this.seleccionarBoton(this.btnEspecialidades);
    }//GEN-LAST:event_btnEspecialidadesActionPerformed

    private void btnMedicosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMedicosActionPerformed
        if (!seguridad.SesionUsuario.esAdministrador()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No tienes permiso para administrar médicos.");
            return;
        }

        if (this.panelMedicos == null) {
            this.panelMedicos = new PnlMedicos();
            this.pnlContenido.add(this.panelMedicos, "MEDICOS");
        } else {
            this.panelMedicos.cargarDatos();
        }

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();

        layout.show(this.pnlContenido, "MEDICOS");
        this.lblTituloSeccion.setText("Médicos");
        this.seleccionarBoton(this.btnMedicos);
    }//GEN-LAST:event_btnMedicosActionPerformed

    private void btnHorariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHorariosActionPerformed
        if (!seguridad.SesionUsuario.esAdministrador()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No tienes permiso para administrar horarios.");
            return;
        }

        if (this.panelHorarios == null) {
            this.panelHorarios = new PnlHorarios();
            this.pnlContenido.add(this.panelHorarios, "HORARIOS");
        } else {
            this.panelHorarios.cargarHorarios();
        }

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();

        layout.show(this.pnlContenido, "HORARIOS");
        this.lblTituloSeccion.setText("Horarios");
        this.seleccionarBoton(this.btnHorarios);
    }//GEN-LAST:event_btnHorariosActionPerformed

    private void btnCitasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCitasActionPerformed
        if (this.panelCitas == null) {
            this.panelCitas = new PnlCitas();
            this.pnlContenido.add(this.panelCitas, "CITAS");
        } else {
            this.panelCitas.cargarCitas();
        }

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();

        layout.show(this.pnlContenido, "CITAS");
        this.lblTituloSeccion.setText("Citas");
        this.seleccionarBoton(this.btnCitas);
    }//GEN-LAST:event_btnCitasActionPerformed

    private void btnReportesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportesActionPerformed
        if (this.panelReportes == null) {
            this.panelReportes = new PnlReportes();
            this.pnlContenido.add(this.panelReportes, "REPORTES");
        } else {
            this.panelReportes.cargarDatos();
        }

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();

        layout.show(this.pnlContenido, "REPORTES");
        this.lblTituloSeccion.setText("Reportes");
        this.seleccionarBoton(this.btnReportes);
    }//GEN-LAST:event_btnReportesActionPerformed

    private void btnUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsuariosActionPerformed
        if (!seguridad.SesionUsuario.esAdministrador()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No tienes permiso para administrar usuarios.");
            return;
        }

        if (this.panelUsuarios == null) {
            this.panelUsuarios = new PnlUsuarios();
            this.pnlContenido.add(this.panelUsuarios, "USUARIOS");
        } else {
            this.panelUsuarios.cargarUsuarios();
        }

        java.awt.CardLayout layout = (java.awt.CardLayout) this.pnlContenido.getLayout();

        layout.show(this.pnlContenido, "USUARIOS");
        this.lblTituloSeccion.setText("Usuarios");
        this.seleccionarBoton(this.btnUsuarios);
    }//GEN-LAST:event_btnUsuariosActionPerformed

    private void seleccionarBoton(javax.swing.JButton seleccionado) {
        javax.swing.JButton[] botones = {
            this.btnInicio, this.btnPacientes, this.btnCitas,
            this.btnEspecialidades, this.btnMedicos,
            this.btnHorarios, this.btnReportes, this.btnUsuarios
        };

        for (javax.swing.JButton boton : botones) {
            boolean activo = boton == seleccionado;

            boton.setBackground(activo ? new java.awt.Color(225, 243, 244) : new java.awt.Color(11, 73, 87));

            boton.setForeground(activo ? new java.awt.Color(4, 65, 78) : java.awt.Color.WHITE);

            boton.setFont(new java.awt.Font("Segoe UI", activo ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 14));

            boton.setFocusPainted(false);
            boton.setOpaque(true);
            boton.setContentAreaFilled(true);

            boton.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 4, 0, 0,
                    activo ? new java.awt.Color(19, 165, 171) : new java.awt.Color(11, 73, 87)),
                    javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 8)));
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnCitas;
    private javax.swing.JButton btnEspecialidades;
    private javax.swing.JButton btnHorarios;
    private javax.swing.JButton btnInicio;
    private javax.swing.JButton btnMedicos;
    private javax.swing.JButton btnPacientes;
    private javax.swing.JButton btnReportes;
    private javax.swing.JButton btnUsuarios;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel lblTituloSeccion;
    private javax.swing.JLabel lblUsuarioSesion;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlInicio;
    private javax.swing.JPanel pnlMenuLateral;
    private javax.swing.JPanel pnlPrincipal;
    // End of variables declaration//GEN-END:variables
}
