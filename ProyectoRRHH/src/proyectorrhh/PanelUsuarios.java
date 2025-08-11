package proyectorrhh;

import Conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import static Conexion.Conexion.crearAccion;

public final class PanelUsuarios extends javax.swing.JPanel {
    public PanelUsuarios() {
        initComponents();
        
        boxElegir.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "","Nuevo usuario",
                            "Actualizar usuario", "Eliminar usuario"}));
        boxTipoUsuario.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "","Administrador",
                            "Reclutador", "Operador"}));
        buscarUsuarios();
    }
    
    public void buscarUsuarios() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID Usuario");
        modelo.addColumn("Nombre");
        modelo.addColumn("Usuario");
        modelo.addColumn("Contraseña");
        modelo.addColumn("Correo");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Tipo Usuario");

        String sql = "SELECT u.idUsuario, CONCAT(e.nombres, ' ', e.apellidos) AS nombre, u.usuario, u.contraseña, " +
                     "e.email AS correo, e.telefono, u.tipoUsuario " +
                     "FROM usuarios u " +
                     "JOIN empleado e ON u.idEmpleado = e.idEmpleado " +
                     "WHERE u.estado = 'Activo'";

        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Object[] fila = new Object[7];
                fila[0] = rs.getInt("idUsuario");
                fila[1] = rs.getString("nombre");
                fila[2] = rs.getString("usuario");
                fila[3] = rs.getString("contraseña");
                fila[4] = rs.getString("correo");
                fila[5] = rs.getString("telefono");
                fila[6] = rs.getString("tipoUsuario");
                modelo.addRow(fila);
            }

            tablaUsuarios.setModel(modelo);
            tablaUsuarios.getColumnModel().getColumn(0).setPreferredWidth(100); // ID Usuario
            tablaUsuarios.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre
            tablaUsuarios.getColumnModel().getColumn(2).setPreferredWidth(100); // Usuario
            tablaUsuarios.getColumnModel().getColumn(3).setPreferredWidth(100); // Contraseña
            tablaUsuarios.getColumnModel().getColumn(4).setPreferredWidth(150); // Correo
            tablaUsuarios.getColumnModel().getColumn(5).setPreferredWidth(100); // Teléfono
            tablaUsuarios.getColumnModel().getColumn(6).setPreferredWidth(100); // Tipo Usuario

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void buscarInformacion(String gestion, int idEmpleado) {
        restaurarCampos();
        String sql = "SELECT u.idUsuario, CONCAT(e.nombres, ' ', e.apellidos) AS nombre, e.telefono, e.email, " +
                     "u.usuario, u.contraseña, u.tipoUsuario, u.estado " +
                     "FROM empleado e " +
                     "LEFT JOIN usuarios u ON e.idEmpleado = u.idEmpleado " +
                     "WHERE e.idEmpleado = ?";

        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idEmpleado);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String estadoUsuario = rs.getString("estado");
                String nombreCompleto = rs.getString("nombre");
                String telefono = rs.getString("telefono");
                String correo = rs.getString("email");
                String usuario = rs.getString("usuario");
                String contraseña = rs.getString("contraseña");
                String tipoUsuario = rs.getString("tipoUsuario");

                switch (gestion) {
                    case "Nuevo usuario":
                        if ("Activo".equals(estadoUsuario)) {
                            JOptionPane.showMessageDialog(null, "El empleado ya cuenta con un usuario activo.");
                        } else {
                            // Asignar valores a los JTextFields
                            txtID.setText(String.valueOf(idEmpleado));
                            txtNombre.setText(nombreCompleto);
                            txtTelefono.setText(telefono);
                            txtCorreo.setText(correo);
                            txtUsuario.setEnabled(true);
                            txtContraseña.setEnabled(true);
                            boxTipoUsuario.setEnabled(true);
                            btnCrear.setEnabled(true);
                        }
                        break;

                    case "Actualizar usuario":
                        if ("Activo".equals(estadoUsuario)) {
                            txtID.setText(String.valueOf(idEmpleado));
                            txtNombre.setText(nombreCompleto);
                            txtTelefono.setText(telefono);
                            txtCorreo.setText(correo);
                            txtUsuario.setText(usuario);
                            txtContraseña.setText(contraseña);
                            boxTipoUsuario.setSelectedItem(tipoUsuario);
                            txtUsuario.setEnabled(true);
                            txtContraseña.setEnabled(true);
                            boxTipoUsuario.setEnabled(true);
                            btnGuardar.setEnabled(true);
                        } else {
                            JOptionPane.showMessageDialog(null, "No hay un usuario activo para este empleado.");
                        }
                        break;

                    case "Eliminar usuario":
                        if ("Activo".equals(estadoUsuario)) {
                            txtID.setText(String.valueOf(idEmpleado));
                            txtNombre.setText(nombreCompleto);
                            txtTelefono.setText(telefono);
                            txtCorreo.setText(correo);
                            txtUsuario.setText(usuario);
                            txtContraseña.setText(contraseña);
                            boxTipoUsuario.setSelectedItem(tipoUsuario);
                            btnEliminar.setEnabled(true);
                        } else {
                            JOptionPane.showMessageDialog(null, "No hay un usuario activo para este empleado.");
                        }
                        break;

                    default:
                        JOptionPane.showMessageDialog(null, "Gestión no reconocida.");
                        break;
                }
            } else {
                JOptionPane.showMessageDialog(null, "El empleado con el ID proporcionado no existe.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void actualizarUsuario() {
        int idUsuario = Integer.parseInt(txtID.getText().trim());
        String usuario = txtUsuario.getText().trim();
        String contraseña = txtContraseña.getText().trim();
        String tipoUsuario = boxTipoUsuario.getSelectedItem().toString();

        if (usuario.isEmpty() || contraseña.isEmpty() || tipoUsuario.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos deben estar llenos.");
            return;
        }
        String sql = "UPDATE usuarios SET usuario = ?, contraseña = ?, tipoUsuario = ? WHERE idUsuario = ?";
        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario);
            pstmt.setString(2, contraseña);
            pstmt.setString(3, tipoUsuario);
            pstmt.setInt(4, idUsuario);

            int filasActualizadas = pstmt.executeUpdate();

            if (filasActualizadas > 0) {
                JOptionPane.showMessageDialog(null, "Usuario actualizado correctamente.");
                String detalleAccion = "Actualización de credenciales para el usuario: " + txtNombre.getText();
                crearAccion(idUsuario, "Actualización", detalleAccion);
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo actualizar el usuario.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar el usuario: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void crearNuevoUsuario() {
        int idEmpleado = Integer.parseInt(txtID.getText().trim());
        String nombreUsuario = txtUsuario.getText().trim();
        String contraseña = txtContraseña.getText().trim();
        String tipoUsuario = boxTipoUsuario.getSelectedItem().toString();

        if (nombreUsuario.isEmpty() || contraseña.isEmpty() || tipoUsuario.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos deben estar llenos.");
            return;
        }
        String sql = "INSERT INTO usuarios (idEmpleado, usuario, contraseña, tipoUsuario, estado) VALUES (?, ?, ?, ?, 'Activo')";
        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idEmpleado);
            pstmt.setString(2, nombreUsuario);
            pstmt.setString(3, contraseña);
            pstmt.setString(4, tipoUsuario);

            int filasInsertadas = pstmt.executeUpdate();
            if (filasInsertadas > 0) {
                JOptionPane.showMessageDialog(null, "Nuevo usuario creado correctamente.");
                String detalleAccion = "Nuevas credenciales para el usuario: " + txtNombre.getText();
                crearAccion(idEmpleado, "Nuevo usuario", detalleAccion);
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo crear el usuario.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al crear el usuario: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public void eliminarUsuario() {
        int idEmpleado = Integer.parseInt(txtId.getText().trim());

        String sql = "UPDATE usuarios SET estado = 'Inactivo' WHERE idEmpleado = ? AND estado = 'Activo'";

        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idEmpleado);
            int filasActualizadas = pstmt.executeUpdate();

            if (filasActualizadas > 0) {
                JOptionPane.showMessageDialog(null, "El usuario ha sido desactivado correctamente.");
                String detalleAccion = "Se eliminaron las credenciales para el usuario: " + txtNombre.getText();
                crearAccion(idEmpleado, "Usuario eliminado", detalleAccion);
            } else {
                JOptionPane.showMessageDialog(null, "No se encontró un usuario activo para el empleado especificado.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al desactivar el usuario: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    private void restaurarCampos() {
        txtID.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtUsuario.setText(""); txtUsuario.setEnabled(false);
        txtContraseña.setText(""); txtContraseña.setEnabled(false);
        txtCorreo.setText("");
        boxTipoUsuario.setSelectedIndex(0); boxTipoUsuario.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnGuardar.setEnabled(false);
        btnCrear.setEnabled(false);
        boxElegir.setSelectedIndex(0); 
        buscarUsuarios();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        boxElegir = new javax.swing.JComboBox<>();
        tipo = new javax.swing.JLabel();
        tipo2 = new javax.swing.JLabel();
        btnCargarInformación = new javax.swing.JButton();
        txtId = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaUsuarios = new javax.swing.JTable();
        txtTituloTabla = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        tipo1 = new javax.swing.JLabel();
        txtCorreo = new javax.swing.JTextField();
        tipo3 = new javax.swing.JLabel();
        tipo4 = new javax.swing.JLabel();
        tipo5 = new javax.swing.JLabel();
        txtContraseña = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        tipo6 = new javax.swing.JLabel();
        tipo7 = new javax.swing.JLabel();
        tipo8 = new javax.swing.JLabel();
        txtID = new javax.swing.JTextField();
        txtUsuario = new javax.swing.JTextField();
        boxTipoUsuario = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCrear = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Gestión de usuarios");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(10, 0, 310, 28);

        boxElegir.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(boxElegir);
        boxElegir.setBounds(130, 30, 180, 30);

        tipo.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo.setText("Codigo empleado (ID):");
        jPanel3.add(tipo);
        tipo.setBounds(330, 40, 141, 17);

        tipo2.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo2.setText("Tipo de gestión:");
        jPanel3.add(tipo2);
        tipo2.setBounds(20, 40, 120, 17);

        btnCargarInformación.setBackground(new java.awt.Color(255, 153, 255));
        btnCargarInformación.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/configuraciones (1).png"))); // NOI18N
        btnCargarInformación.setText("Cargar inoformacion");
        btnCargarInformación.setToolTipText("");
        btnCargarInformación.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarInformaciónActionPerformed(evt);
            }
        });
        jPanel3.add(btnCargarInformación);
        btnCargarInformación.setBounds(640, 20, 180, 40);

        txtId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jPanel3.add(txtId);
        txtId.setBounds(480, 30, 70, 30);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 830, 80));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaUsuarios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre", "Usuario", "Contraseña", "Correo", "Telefono", "Tipo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tablaUsuarios);
        if (tablaUsuarios.getColumnModel().getColumnCount() > 0) {
            tablaUsuarios.getColumnModel().getColumn(0).setResizable(false);
            tablaUsuarios.getColumnModel().getColumn(1).setResizable(false);
            tablaUsuarios.getColumnModel().getColumn(2).setResizable(false);
            tablaUsuarios.getColumnModel().getColumn(3).setResizable(false);
            tablaUsuarios.getColumnModel().getColumn(4).setResizable(false);
            tablaUsuarios.getColumnModel().getColumn(5).setResizable(false);
            tablaUsuarios.getColumnModel().getColumn(6).setResizable(false);
        }

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 820, 190));

        txtTituloTabla.setFont(new java.awt.Font("NSimSun", 1, 18)); // NOI18N
        txtTituloTabla.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTituloTabla.setText("---Todos los usuarios del sistema ---");
        jPanel1.add(txtTituloTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 820, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 220, 830, 230));

        jPanel2.setBackground(new java.awt.Color(87, 225, 179));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tipo1.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo1.setText("Correo:");
        jPanel2.add(tipo1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 100, -1, -1));

        txtCorreo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCorreo.setEnabled(false);
        jPanel2.add(txtCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 100, 220, -1));

        tipo3.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo3.setText("Tipo de usuario:");
        jPanel2.add(tipo3, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 70, -1, -1));

        tipo4.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo4.setText("Nombre:");
        jPanel2.add(tipo4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, -1, -1));

        tipo5.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo5.setText("Telefono:");
        jPanel2.add(tipo5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 70, -1, -1));

        txtContraseña.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtContraseña.setEnabled(false);
        jPanel2.add(txtContraseña, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 40, 220, -1));

        txtNombre.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNombre.setEnabled(false);
        jPanel2.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 40, 220, -1));

        txtTelefono.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTelefono.setEnabled(false);
        jPanel2.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 70, 220, -1));

        tipo6.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo6.setText("ID usuario:");
        jPanel2.add(tipo6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        tipo7.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo7.setText("Usuario:");
        jPanel2.add(tipo7, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 10, -1, -1));

        tipo8.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        tipo8.setText("Contraseña:");
        jPanel2.add(tipo8, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 40, -1, -1));

        txtID.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtID.setEnabled(false);
        jPanel2.add(txtID, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 10, 220, -1));

        txtUsuario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtUsuario.setEnabled(false);
        jPanel2.add(txtUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 10, 220, -1));

        boxTipoUsuario.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        boxTipoUsuario.setEnabled(false);
        jPanel2.add(boxTipoUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 70, 220, 30));

        btnGuardar.setBackground(new java.awt.Color(255, 153, 255));
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/opcion-de-guardar-archivo.png"))); // NOI18N
        btnGuardar.setText("Guardar cambios");
        btnGuardar.setToolTipText("");
        btnGuardar.setEnabled(false);
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        jPanel2.add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 110, -1, -1));

        btnEliminar.setBackground(new java.awt.Color(255, 153, 255));
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/marca-de-cruz-sobre-un-fondo-de-circulo-negro.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.setToolTipText("");
        btnEliminar.setEnabled(false);
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        jPanel2.add(btnEliminar, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 110, 130, -1));

        btnCrear.setBackground(new java.awt.Color(255, 153, 255));
        btnCrear.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/simbolo-correcto (1) (1).png"))); // NOI18N
        btnCrear.setText("Crear usuario");
        btnCrear.setToolTipText("");
        btnCrear.setEnabled(false);
        btnCrear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearActionPerformed(evt);
            }
        });
        jPanel2.add(btnCrear, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 110, 130, -1));

        add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 830, 140));
    }// </editor-fold>//GEN-END:initComponents

    private void btnCargarInformaciónActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarInformaciónActionPerformed
        // TODO add your handling code here:
        if (boxElegir.getSelectedIndex() == 0 || txtId.getText().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Seleccione una gestión válida para los usuarios.", 
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } else {
            try {
                String gestion = boxElegir.getSelectedItem().toString();
                int id = Integer.parseInt(txtId.getText().trim()); 
                buscarInformacion(gestion ,id);
                txtId.setText("");
            } catch (NumberFormatException e){
                javax.swing.JOptionPane.showMessageDialog(this, "El ID ingresado es incorrecto...\n"
                        + "Asegurese de ingresar un valor numerico entero para continuar.\n" + e, 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                restaurarCampos();
            }
        }   
    }//GEN-LAST:event_btnCargarInformaciónActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO add your handling code here:
        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, 
            "¿Está seguro que desea actualizarla informacion del usuario: " +
                    txtNombre.getText() + "?", "Atención", javax.swing.JOptionPane.OK_CANCEL_OPTION);

        if (opcion == javax.swing.JOptionPane.OK_OPTION) {
            actualizarUsuario();
            restaurarCampos();
        } else if (opcion == javax.swing.JOptionPane.CANCEL_OPTION) {

        }   
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, 
            "¿Está seguro que desea eliminar el usuario para: " +
                    txtNombre.getText() + "?", "Atención", javax.swing.JOptionPane.OK_CANCEL_OPTION);

        if (opcion == javax.swing.JOptionPane.OK_OPTION) {
            eliminarUsuario();
            restaurarCampos();
        } else if (opcion == javax.swing.JOptionPane.CANCEL_OPTION) {

        }     
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnCrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearActionPerformed
        // TODO add your handling code here:
        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, 
        "¿Está seguro que desea agregar al usuario: " +
                txtNombre.getText() + "?", "Atención", javax.swing.JOptionPane.OK_CANCEL_OPTION);

        if (opcion == javax.swing.JOptionPane.OK_OPTION) {
            crearNuevoUsuario();
            restaurarCampos();
        } else if (opcion == javax.swing.JOptionPane.CANCEL_OPTION) {
            
        }     
    }//GEN-LAST:event_btnCrearActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> boxElegir;
    private javax.swing.JComboBox<String> boxTipoUsuario;
    private javax.swing.JButton btnCargarInformación;
    private javax.swing.JButton btnCrear;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tablaUsuarios;
    private javax.swing.JLabel tipo;
    private javax.swing.JLabel tipo1;
    private javax.swing.JLabel tipo2;
    private javax.swing.JLabel tipo3;
    private javax.swing.JLabel tipo4;
    private javax.swing.JLabel tipo5;
    private javax.swing.JLabel tipo6;
    private javax.swing.JLabel tipo7;
    private javax.swing.JLabel tipo8;
    private javax.swing.JTextField txtContraseña;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtID;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JLabel txtTituloTabla;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
