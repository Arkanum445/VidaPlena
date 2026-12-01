/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

/**
 *
 * @author edgar
 */
public class PnlUsuarios extends javax.swing.JPanel {

    private final dao.UsuarioDAO usuarioDAO = new dao.UsuarioDAO();
    private java.util.List<dao.UsuarioDAO.UsuarioResumen> usuarios = new java.util.ArrayList<>();
    private java.util.List<dao.UsuarioDAO.UsuarioResumen> usuariosFiltrados = new java.util.ArrayList<>();
    private javax.swing.table.DefaultTableModel modeloTabla;

    /**
     * Creates new form PnlUsuarios
     */
    public PnlUsuarios() {
        initComponents();
        this.cboRol.setSelectedIndex(0);
        this.cboEstado.setSelectedIndex(0);

        this.configurarTabla();
        this.configurarFiltros();
        this.cargarUsuarios();
    }

    private void configurarTabla() {
        this.modeloTabla = new javax.swing.table.DefaultTableModel(new Object[]{"Usuario", "Rol", "Estado"}, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        this.tblUsuarios.setModel(this.modeloTabla);
        this.tblUsuarios.setRowHeight(30);

        this.tblUsuarios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        this.tblUsuarios.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);

        this.tblUsuarios.setFillsViewportHeight(true);
        this.tblUsuarios.getTableHeader().setReorderingAllowed(false);

        this.tblUsuarios.getColumnModel().getColumn(0).setPreferredWidth(300);

        this.tblUsuarios.getColumnModel().getColumn(1).setPreferredWidth(220);

        this.tblUsuarios.getColumnModel().getColumn(2).setPreferredWidth(120);
    }

    public void cargarUsuarios() {
        try {
            this.usuarios = this.usuarioDAO.listar();
            this.filtrarUsuarios();

        } catch (java.sql.SQLException | SecurityException e) {
            this.usuarios.clear();
            this.filtrarUsuarios();

            javax.swing.JOptionPane.showMessageDialog(this, "No se pudieron cargar los usuarios:\n" + e.getMessage(),
                    "Gestión de usuarios", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void configurarFiltros() {
        this.txtBuscarUsuario.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarUsuarios();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarUsuarios();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarUsuarios();
            }
        });

        this.cboRol.addActionListener(e -> this.filtrarUsuarios());
        this.cboEstado.addActionListener(e -> this.filtrarUsuarios());
    }

    private void filtrarUsuarios() {
        String busqueda = this.normalizar(this.txtBuscarUsuario.getText());

        String rol = this.normalizar((String) this.cboRol.getSelectedItem());

        String estado = (String) this.cboEstado.getSelectedItem();

        this.usuariosFiltrados = new java.util.ArrayList<>();
        this.modeloTabla.setRowCount(0);

        for (dao.UsuarioDAO.UsuarioResumen usuario : this.usuarios) {

            if (!this.normalizar(usuario.getNombreUsuario()).contains(busqueda)) {
                continue;
            }

            if (!"todos los roles".equals(rol) && !this.normalizar(usuario.getRol()).equals(rol)) {
                continue;
            }

            if ("Activos".equals(estado) && !usuario.isActivo()) {
                continue;
            }

            if ("Inactivos".equals(estado) && usuario.isActivo()) {
                continue;
            }

            this.usuariosFiltrados.add(usuario);

            String nombreRol = "Recepcion".equalsIgnoreCase(usuario.getRol()) ? "Recepción" : usuario.getRol();

            this.modeloTabla.addRow(new Object[]{
                usuario.getNombreUsuario(),
                nombreRol,
                usuario.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private String normalizar(String texto) {
        String valor = texto == null ? "" : texto.trim().toLowerCase(java.util.Locale.ROOT);

        return java.text.Normalizer.normalize(valor, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }

    private java.awt.Frame obtenerVentanaPrincipal() {
        java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(this);

        return ventana instanceof java.awt.Frame ? (java.awt.Frame) ventana : null;
    }

    private dao.UsuarioDAO.UsuarioResumen obtenerSeleccionado() {
        int fila = this.tblUsuarios.getSelectedRow();

        if (fila < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un usuario de la tabla.");
            return null;
        }

        int filaModelo = this.tblUsuarios.convertRowIndexToModel(fila);
        return this.usuariosFiltrados.get(filaModelo);
    }

    private void nuevoUsuario() {
        DlgUsuario dialogo = new DlgUsuario(this.obtenerVentanaPrincipal(), true);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarUsuarios();
        }
    }

    private void editarUsuario() {
        dao.UsuarioDAO.UsuarioResumen usuario = this.obtenerSeleccionado();

        if (usuario == null) {
            return;
        }

        DlgUsuario dialogo = new DlgUsuario(this.obtenerVentanaPrincipal(), true, usuario);

        dialogo.setVisible(true);

        if (dialogo.isGuardado()) {
            this.cargarUsuarios();
        }
    }

    private void cambiarEstadoUsuario() {
        dao.UsuarioDAO.UsuarioResumen usuario = this.obtenerSeleccionado();

        if (usuario == null) {
            return;
        }

        boolean activar = !usuario.isActivo();

        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, "¿Deseas " + (activar ? "activar" : "desactivar")
                + " la cuenta " + usuario.getNombreUsuario() + "?", "Confirmar cambio", javax.swing.JOptionPane.YES_NO_OPTION);

        if (opcion != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        try {
            this.usuarioDAO.cambiarEstado(usuario.getIdUsuario(), activar);
            this.cargarUsuarios();

            javax.swing.JOptionPane.showMessageDialog(this, "Estado actualizado correctamente.");

        } catch (java.sql.SQLException | IllegalArgumentException | SecurityException e) {

            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Gestión de usuarios", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    private void restablecerClave() {
        dao.UsuarioDAO.UsuarioResumen usuario = this.obtenerSeleccionado();

        if (usuario == null) {
            return;
        }

        javax.swing.JPasswordField clave = new javax.swing.JPasswordField(20);
        javax.swing.JPasswordField confirmar = new javax.swing.JPasswordField(20);

        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(4, 1, 0, 8));

        panel.add(new javax.swing.JLabel("Nueva contraseña:"));
        panel.add(clave);
        panel.add(new javax.swing.JLabel("Confirmar contraseña:"));
        panel.add(confirmar);

        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, panel, "Restablecer contraseña de " + usuario.getNombreUsuario(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);

        if (opcion != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        char[] nueva = clave.getPassword();
        char[] repetida = confirmar.getPassword();

        try {
            if (!java.util.Arrays.equals(nueva, repetida)) {
                throw new IllegalArgumentException("Las contraseñas no coinciden.");
            }

            this.usuarioDAO.restablecerContrasena(usuario.getIdUsuario(), nueva);

            javax.swing.JOptionPane.showMessageDialog(this, "Contraseña restablecida correctamente.");

        } catch (java.sql.SQLException | IllegalArgumentException | SecurityException e) {

            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Gestión de usuarios", javax.swing.JOptionPane.WARNING_MESSAGE);

        } finally {
            java.util.Arrays.fill(nueva, '\0');
            java.util.Arrays.fill(repetida, '\0');
            clave.setText("");
            confirmar.setText("");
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

        lblDescripcion = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lbldescripcion = new javax.swing.JLabel();
        btnNuevoUsuario = new javax.swing.JButton();
        pnlContenidoUsuarios = new javax.swing.JPanel();
        pnlFiltros = new javax.swing.JPanel();
        txtBuscarUsuario = new javax.swing.JTextField();
        cboRol = new javax.swing.JComboBox<>();
        cboEstado = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        scpUsuarios = new javax.swing.JScrollPane();
        tblUsuarios = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnEditarUsuario = new javax.swing.JButton();
        btnCambiarEstado = new javax.swing.JButton();
        btnRestablecerClave = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        lblDescripcion.setBackground(new java.awt.Color(255, 255, 255));
        lblDescripcion.setPreferredSize(new java.awt.Dimension(400, 110));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(4, 65, 78));
        lblTitulo.setText("Gestión de usuarios");
        lblTitulo.setPreferredSize(new java.awt.Dimension(370, 36));

        lbldescripcion.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lbldescripcion.setForeground(new java.awt.Color(113, 128, 150));
        lbldescripcion.setText("Administración de cuentas y permisos de acceso");
        lbldescripcion.setPreferredSize(new java.awt.Dimension(510, 25));

        btnNuevoUsuario.setBackground(new java.awt.Color(8, 127, 137));
        btnNuevoUsuario.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNuevoUsuario.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoUsuario.setText("Nuevo usuario");
        btnNuevoUsuario.setFocusPainted(false);
        btnNuevoUsuario.setPreferredSize(new java.awt.Dimension(175, 40));
        btnNuevoUsuario.addActionListener(this::btnNuevoUsuarioActionPerformed);

        javax.swing.GroupLayout lblDescripcionLayout = new javax.swing.GroupLayout(lblDescripcion);
        lblDescripcion.setLayout(lblDescripcionLayout);
        lblDescripcionLayout.setHorizontalGroup(
            lblDescripcionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lblDescripcionLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(lblDescripcionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(lblDescripcionLayout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(lblDescripcionLayout.createSequentialGroup()
                        .addComponent(lbldescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 141, Short.MAX_VALUE)
                        .addComponent(btnNuevoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        lblDescripcionLayout.setVerticalGroup(
            lblDescripcionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(lblDescripcionLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(lblDescripcionLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbldescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevoUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        add(lblDescripcion, java.awt.BorderLayout.NORTH);

        pnlContenidoUsuarios.setBackground(new java.awt.Color(245, 247, 250));
        pnlContenidoUsuarios.setLayout(new java.awt.BorderLayout());

        pnlFiltros.setBackground(new java.awt.Color(245, 247, 250));
        pnlFiltros.setPreferredSize(new java.awt.Dimension(400, 80));

        txtBuscarUsuario.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBuscarUsuario.setForeground(new java.awt.Color(51, 65, 85));
        txtBuscarUsuario.setPreferredSize(new java.awt.Dimension(400, 38));

        cboRol.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboRol.setForeground(new java.awt.Color(51, 65, 85));
        cboRol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos los roles", "Administrador", "Recepción" }));
        cboRol.setPreferredSize(new java.awt.Dimension(230, 38));

        cboEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboEstado.setForeground(new java.awt.Color(51, 65, 85));
        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Activos", "Inactivos" }));
        cboEstado.setPreferredSize(new java.awt.Dimension(160, 38));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(4, 65, 78));
        jLabel1.setText("Rol");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(4, 65, 78));
        jLabel2.setText("Buscar por nombre de usuario");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(4, 65, 78));
        jLabel3.setText("Estado");

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuscarUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cboRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboRol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        pnlContenidoUsuarios.add(pnlFiltros, java.awt.BorderLayout.NORTH);

        tblUsuarios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Usuario", "Rol", "Estado"
            }
        ));
        tblUsuarios.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblUsuarios.setFillsViewportHeight(true);
        tblUsuarios.setRowHeight(30);
        tblUsuarios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblUsuarios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scpUsuarios.setViewportView(tblUsuarios);

        pnlContenidoUsuarios.add(scpUsuarios, java.awt.BorderLayout.CENTER);

        pnlAcciones.setBackground(new java.awt.Color(255, 255, 255));
        pnlAcciones.setPreferredSize(new java.awt.Dimension(400, 70));
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnEditarUsuario.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEditarUsuario.setText("Editar usuario");
        btnEditarUsuario.setPreferredSize(new java.awt.Dimension(150, 40));
        btnEditarUsuario.addActionListener(this::btnEditarUsuarioActionPerformed);
        pnlAcciones.add(btnEditarUsuario);

        btnCambiarEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCambiarEstado.setText("Cambiar estado");
        btnCambiarEstado.setPreferredSize(new java.awt.Dimension(160, 40));
        btnCambiarEstado.addActionListener(this::btnCambiarEstadoActionPerformed);
        pnlAcciones.add(btnCambiarEstado);

        btnRestablecerClave.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRestablecerClave.setText("Restablecer contraseña");
        btnRestablecerClave.setPreferredSize(new java.awt.Dimension(210, 40));
        btnRestablecerClave.addActionListener(this::btnRestablecerClaveActionPerformed);
        pnlAcciones.add(btnRestablecerClave);

        pnlContenidoUsuarios.add(pnlAcciones, java.awt.BorderLayout.PAGE_END);

        add(pnlContenidoUsuarios, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevoUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoUsuarioActionPerformed
        this.nuevoUsuario();
    }//GEN-LAST:event_btnNuevoUsuarioActionPerformed

    private void btnEditarUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarUsuarioActionPerformed
        this.editarUsuario();
    }//GEN-LAST:event_btnEditarUsuarioActionPerformed

    private void btnCambiarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCambiarEstadoActionPerformed
        this.cambiarEstadoUsuario();
    }//GEN-LAST:event_btnCambiarEstadoActionPerformed

    private void btnRestablecerClaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestablecerClaveActionPerformed
        this.restablecerClave();
    }//GEN-LAST:event_btnRestablecerClaveActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCambiarEstado;
    private javax.swing.JButton btnEditarUsuario;
    private javax.swing.JButton btnNuevoUsuario;
    private javax.swing.JButton btnRestablecerClave;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JComboBox<String> cboRol;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel lblDescripcion;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lbldescripcion;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlContenidoUsuarios;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JScrollPane scpUsuarios;
    private javax.swing.JTable tblUsuarios;
    private javax.swing.JTextField txtBuscarUsuario;
    // End of variables declaration//GEN-END:variables
}
