package proyectorrhh;

import Conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import static Conexion.Conexion.crearAccion;

public class PanelDespidos extends javax.swing.JPanel {
    
    public PanelDespidos() {
        initComponents();
        lblTipo.setVisible(false); lblId.setVisible(false);
        boxGestiones.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Renuncia", "Despido", "Fallecimiento",
        "Jubilación"}));  
    }
    
    public void limpiarCampos() {
        buscarId.setText("");
        boxGestiones.setSelectedIndex(0);
        
        dateBaja.setDate(null); dateBaja.setEnabled(false);
        btnDespedir.setEnabled(false); 
        
        txtDate.setText("Fecha finalización de contrato:");
        txtId.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtArea.setText("");
        txtPuesto.setText("");
        txtFechaInicio.setText("");
        txtTipo.setText("");
        txtDuracion.setText("");
        txtEstado.setText("");
        
        boxGestiones.setSelectedIndex(0); boxGestiones.setEnabled(false);
        
        checkEmpleado.setSelected(false); checkEmpleado.setEnabled(false);
        checkContrato.setSelected(false); checkContrato.setEnabled(false);
        checkCancelar.setSelected(false); checkCancelar.setEnabled(false);
    }
    
    public void buscarInformacionEmpleado(int id) {
        limpiarCampos();
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlEmpleado = "SELECT * FROM empleado WHERE idEmpleado = ?";
        String sqlContrato = "SELECT * FROM contrato WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtEmpleado = conn.prepareStatement(sqlEmpleado);
            pstmtEmpleado.setInt(1, id);
            ResultSet rsEmpleado = pstmtEmpleado.executeQuery();

            if (rsEmpleado.next()) {
                String estadoEmpleado = rsEmpleado.getString("estado");

                if ("Activo".equals(estadoEmpleado)) {
                    int idEmpleado = rsEmpleado.getInt("idEmpleado");
                    String nombres = rsEmpleado.getString("nombres");
                    String apellidos = rsEmpleado.getString("apellidos");
                    String departamento = rsEmpleado.getString("departamentoAsignado");
                    String puesto = rsEmpleado.getString("puestoAsignado");
                    Date contratacion = rsEmpleado.getDate("fechaContratacion");

                    // Asignar valores a los campos de texto
                    txtId.setText(String.valueOf(idEmpleado));
                    txtNombre.setText(nombres);
                    txtApellido.setText(apellidos);
                    txtArea.setText(departamento);
                    txtPuesto.setText(puesto);
                    txtFechaInicio.setText(String.valueOf(contratacion));

                    // Preparar y ejecutar la consulta para obtener todos los contratos del empleado
                    PreparedStatement pstmtContrato = conn.prepareStatement(sqlContrato);
                    pstmtContrato.setInt(1, idEmpleado);
                    ResultSet rsContrato = pstmtContrato.executeQuery();

                    boolean contratoEnEspera = false;
                    boolean contratoActivo = false;

                    while (rsContrato.next()) {
                        String estadoContrato = rsContrato.getString("estadoContrato");
                        String manipulado = rsContrato.getString("terminado");
                        String tipo = rsContrato.getString("tipoContrato");
                        String duracion = rsContrato.getString("duracionContrato");
                        Date fechaInicio = rsContrato.getDate("fechaContrato");
                        Date fechaFinal = rsContrato.getDate("fechaFinalContrato");
                        
                        if ("En espera".equals(estadoContrato) && "No".equals(manipulado)) {
                            txtDate.setText("Fecha en la que iniciaría el contrato");
                            dateBaja.setDate(fechaInicio);
                            txtTipo.setText(tipo);
                            txtDuracion.setText(duracion);
                            txtEstado.setText(estadoContrato);
                            contratoEnEspera = true;
                        } else if ("Activo".equals(estadoContrato) && "No".equals(manipulado)) {
                            txtDate.setText("Fecha en la que finaliza el contrato");
                            txtTipo.setText(tipo);
                            txtDuracion.setText(duracion);
                            txtEstado.setText(estadoContrato);
                            dateBaja.setMinSelectableDate(fechaInicio);
                            if (fechaFinal != null) {
                                dateBaja.setMaxSelectableDate(fechaFinal);
                            }
                            dateBaja.setDate(fechaFinal);
                            contratoActivo = true;
                        }
                    }

                    if (contratoEnEspera) {
                        // Si hay un contrato "En espera", solo habilitar opción de cancelación
                        checkCancelar.setEnabled(true);
                        checkContrato.setEnabled(false);
                        checkEmpleado.setEnabled(false);
                        dateBaja.setEnabled(false);
                        boxGestiones.setEnabled(false);
                    } else if (contratoActivo) {
                        // Si hay un contrato "Activo", permitir gestión de fecha de finalización y baja
                        checkContrato.setEnabled(true);
                        checkCancelar.setEnabled(false);
                        checkEmpleado.setEnabled(false);
                        dateBaja.setEnabled(true);
                        dateBaja.setMinSelectableDate(rsEmpleado.getDate("fechaContratacion"));
                        boxGestiones.setEnabled(true);
                    } else {
                        // Sin contratos en "En espera" o "Activo", permitir inhabilitar al empleado
                        checkEmpleado.setEnabled(true);
                        checkContrato.setEnabled(false);
                        checkCancelar.setEnabled(false);
                        dateBaja.setEnabled(false);
                        boxGestiones.setEnabled(false);
                    }
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "El empleado ya no se encuentra activo para la empresa.",
                            "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                    limpiarCampos();
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "ID no encontrado en la base de datos.\n" +
                        "Intente con uno diferente.",
                        "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                limpiarCampos();
            }

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e,
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    private void ejecutarAcciones(int idEmpleado) {
        if (checkEmpleado.isSelected()) {
            eliminarEmpleado(idEmpleado);
            limpiarCampos();
        } else if (checkContrato.isSelected()) {
            if (boxGestiones.getSelectedIndex() == 0 || dateBaja.getDate() == null) {
                javax.swing.JOptionPane.showMessageDialog(null, "Complete el campo de motivo y la fecha para continuar.", 
                        "Atención", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } else {
                Date fechaSeleccionada = dateBaja.getDate();
                Date fechaMinima = dateBaja.getMinSelectableDate();
                Date fechaMaxima = dateBaja.getMaxSelectableDate();
                
                if ((fechaMinima != null && fechaSeleccionada.before(fechaMinima)) || 
                    (fechaMaxima != null && fechaSeleccionada.after(fechaMaxima))) {
                    javax.swing.JOptionPane.showMessageDialog(null, 
                        "La fecha seleccionada excede la duración preestablecida del contrato.",
                        "Fecha inválida", javax.swing.JOptionPane.WARNING_MESSAGE);
                    dateBaja.setDate(null);
                } else {
                    terminarContrato(idEmpleado);
                    limpiarCampos();
                }
            }
        } else if (checkCancelar.isSelected()) {
            cancelarContrato(idEmpleado);
            limpiarCampos();
        } else {
            javax.swing.JOptionPane.showMessageDialog(null, "Seleccione una opción para continuar.",
                    "Atención", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }
        
    public void terminarContrato(int id) {
        Date fechaFinalizacion = dateBaja.getDate();
        String nombreCompleto = txtNombre.getText() + " " + txtApellido.getText();
        String fecha = String.valueOf(fechaFinalizacion);
        String motivo = boxGestiones.getSelectedItem().toString();
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();
        String sqlActualizarEstado = "UPDATE contrato SET terminado = 'Si', fechaFinalContrato = ? WHERE idEmpleado = ?";
        try {
            PreparedStatement pstmt = conn.prepareStatement(sqlActualizarEstado);
            pstmt.setDate(1, new java.sql.Date(fechaFinalizacion.getTime()));
            pstmt.setInt(2, id);
            int filasActualizadas = pstmt.executeUpdate();
            if (filasActualizadas > 0) {
                String detalleAccion = "Se ha programado terminar el contrato de " + nombreCompleto + " la fecha " + fecha + " con motivo de " + motivo;
                crearAccion(id, "Contrato terminado", detalleAccion);
                javax.swing.JOptionPane.showMessageDialog(null, "Contrato terminado correctamente.", "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } else {
                javax.swing.JOptionPane.showMessageDialog(null, "No se encontró el contrato para el empleado con el ID proporcionado.", "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al inactivar el contrato: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void eliminarEmpleado(int id) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();
        String nombreCompleto = txtNombre.getText() + " " + txtApellido.getText();
        String sqlActualizarEstado = "UPDATE empleado SET estado = 'Inactivo' WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmt = conn.prepareStatement(sqlActualizarEstado);
            pstmt.setInt(1, id);
            int filasActualizadas = pstmt.executeUpdate();

            if (filasActualizadas > 0) {
                String detalleAccion = "El empleado " + nombreCompleto + " ha sido eliminado del sistema." ;
                crearAccion(id, "Eliminar empleado", detalleAccion);
                javax.swing.JOptionPane.showMessageDialog(null, "Empleado eliminado correctamente.", 
                        "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } else {
                javax.swing.JOptionPane.showMessageDialog(null, "No se encontró el empleado con el ID proporcionado.", 
                        "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al inactivar el empleado: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void cancelarContrato(int id) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();
        String nombreCompleto = txtNombre.getText() + " " + txtApellido.getText();
        String sqlActualizarEstado = "UPDATE contrato SET terminado = 'Si', estadoContrato = 'Cancelado' WHERE idEmpleado = ?";
        try {
            PreparedStatement pstmt = conn.prepareStatement(sqlActualizarEstado);
            pstmt.setInt(1, id);
            int filasActualizadas = pstmt.executeUpdate();

            if (filasActualizadas > 0) {
                String detalleAccion = "El contrato que el empleado " + nombreCompleto + " tenia en espera para inicializar ha sido cancelado";
                crearAccion(id, "Contrato cancelado", detalleAccion);
                
                javax.swing.JOptionPane.showMessageDialog(null, "Contrato cancelado correctamente.", 
                        "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } else {
                javax.swing.JOptionPane.showMessageDialog(null, "No se encontró el contrato para el empleado con el ID proporcionado.", 
                        "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al cancelar el contrato: " + e.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnBuscarEmpleado = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        buscarId = new javax.swing.JTextField();
        lblId = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        txtDate = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        btnDespedir = new javax.swing.JButton();
        dateBaja = new com.toedter.calendar.JDateChooser();
        jLabel16 = new javax.swing.JLabel();
        txtPuesto = new javax.swing.JLabel();
        txtId = new javax.swing.JLabel();
        txtNombre = new javax.swing.JLabel();
        txtApellido = new javax.swing.JLabel();
        txtFechaInicio = new javax.swing.JLabel();
        txtArea = new javax.swing.JLabel();
        checkEmpleado = new javax.swing.JCheckBox();
        checkContrato = new javax.swing.JCheckBox();
        boxGestiones = new javax.swing.JComboBox<>();
        lblTipo = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        txtDuracion = new javax.swing.JLabel();
        txtTipo = new javax.swing.JLabel();
        txtEstado = new javax.swing.JLabel();
        checkCancelar = new javax.swing.JCheckBox();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Finalizaciones de Contrato");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(0, 0, 370, 28);

        btnBuscarEmpleado.setBackground(new java.awt.Color(255, 255, 102));
        btnBuscarEmpleado.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/lupa (1).png"))); // NOI18N
        btnBuscarEmpleado.setText("Aceptar");
        btnBuscarEmpleado.setToolTipText("");
        btnBuscarEmpleado.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBuscarEmpleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarEmpleadoActionPerformed(evt);
            }
        });
        jPanel3.add(btnBuscarEmpleado);
        btnBuscarEmpleado.setBounds(590, 40, 100, 30);

        jLabel7.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel7.setText("Código del empleado (ID):");
        jPanel3.add(jLabel7);
        jLabel7.setBounds(270, 40, 170, 30);

        buscarId.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        buscarId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jPanel3.add(buscarId);
        buscarId.setBounds(450, 40, 70, 30);

        lblId.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblId.setForeground(new java.awt.Color(255, 51, 51));
        lblId.setText("*Error");
        lblId.setToolTipText("");
        jPanel3.add(lblId);
        lblId.setBounds(520, 40, 35, 14);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 100));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel9.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel9.setText("Area asignada:");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 110, -1, -1));

        txtDate.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        txtDate.setText("Fecha finalización de contrato");
        jPanel1.add(txtDate, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 270, -1, -1));

        jLabel11.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel11.setText("Motivo de la baja:");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 20, -1, -1));

        jLabel12.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel12.setText("ID Empleado:");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 70, -1, -1));

        jLabel13.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel13.setText("Puesto asignado:");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 150, -1, -1));

        jLabel14.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel14.setText("Nombres:");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, -1));

        jLabel15.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel15.setText("Duración del contrato:");
        jPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 190, -1, -1));

        btnDespedir.setBackground(new java.awt.Color(134, 103, 191));
        btnDespedir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/marca-de-cruz-sobre-un-fondo-de-circulo-negro.png"))); // NOI18N
        btnDespedir.setEnabled(false);
        btnDespedir.setLabel("GENERAR BAJA");
        btnDespedir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDespedirActionPerformed(evt);
            }
        });
        jPanel1.add(btnDespedir, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 280, 180, 40));

        dateBaja.setEnabled(false);
        jPanel1.add(dateBaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 300, 190, -1));

        jLabel16.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel16.setText("Fecha que se agrego el empleado:");
        jPanel1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 70, -1, -1));

        txtPuesto.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtPuesto, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 150, 200, 20));

        txtId.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 70, 200, 20));

        txtNombre.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 110, 200, 20));

        txtApellido.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtApellido, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 150, 200, 20));

        txtFechaInicio.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtFechaInicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 70, 140, 20));

        txtArea.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtArea, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 110, 200, 20));

        checkEmpleado.setBackground(new java.awt.Color(87, 225, 179));
        checkEmpleado.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        checkEmpleado.setText("Eliminar empleado");
        checkEmpleado.setEnabled(false);
        jPanel1.add(checkEmpleado, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 280, -1, -1));

        checkContrato.setBackground(new java.awt.Color(87, 225, 179));
        checkContrato.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        checkContrato.setText("Terminar contrato");
        checkContrato.setEnabled(false);
        jPanel1.add(checkContrato, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 250, -1, -1));

        boxGestiones.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        boxGestiones.setEnabled(false);
        jPanel1.add(boxGestiones, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 10, 180, 30));

        lblTipo.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblTipo.setForeground(new java.awt.Color(255, 51, 51));
        lblTipo.setText("*Faltante");
        lblTipo.setToolTipText("");
        jPanel1.add(lblTipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 10, -1, -1));

        jLabel17.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel17.setText("Apellidos:");
        jPanel1.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, -1, -1));

        jLabel18.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel18.setText("Estado del contrato:");
        jPanel1.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 230, -1, -1));

        jLabel19.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel19.setText("Tipo contrato:");
        jPanel1.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 190, -1, -1));

        txtDuracion.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtDuracion, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 190, 200, 20));

        txtTipo.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtTipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 190, 200, 20));

        txtEstado.setFont(new java.awt.Font("Perpetua Titling MT", 3, 12)); // NOI18N
        jPanel1.add(txtEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 230, 200, 20));

        checkCancelar.setBackground(new java.awt.Color(87, 225, 179));
        checkCancelar.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        checkCancelar.setText("Cancelar contrato");
        checkCancelar.setEnabled(false);
        jPanel1.add(checkCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 310, -1, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 100, 830, 390));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarEmpleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarEmpleadoActionPerformed
        // TODO add your handling code here:
        boolean valid = true;
        int id = -1;
        try {
            id = Integer.parseInt(buscarId.getText().trim());
            lblId.setVisible(false);
        } catch (NumberFormatException e) {
            lblId.setVisible(true);
            valid = false;
        }
        if (valid) {
            buscarInformacionEmpleado(id);
            buscarId.setText("");
            btnDespedir.setEnabled(true);
        }
    }//GEN-LAST:event_btnBuscarEmpleadoActionPerformed
    
    private void btnDespedirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDespedirActionPerformed
        // TODO add your handling code here:
        int idEmpleado = Integer.parseInt(txtId.getText().trim());
        ejecutarAcciones(idEmpleado);
    }//GEN-LAST:event_btnDespedirActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> boxGestiones;
    private javax.swing.JButton btnBuscarEmpleado;
    private javax.swing.JButton btnDespedir;
    private javax.swing.JTextField buscarId;
    private javax.swing.JCheckBox checkCancelar;
    private javax.swing.JCheckBox checkContrato;
    private javax.swing.JCheckBox checkEmpleado;
    private com.toedter.calendar.JDateChooser dateBaja;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel txtApellido;
    private javax.swing.JLabel txtArea;
    private javax.swing.JLabel txtDate;
    private javax.swing.JLabel txtDuracion;
    private javax.swing.JLabel txtEstado;
    private javax.swing.JLabel txtFechaInicio;
    private javax.swing.JLabel txtId;
    private javax.swing.JLabel txtNombre;
    private javax.swing.JLabel txtPuesto;
    private javax.swing.JLabel txtTipo;
    // End of variables declaration//GEN-END:variables
}
