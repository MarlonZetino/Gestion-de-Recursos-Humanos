package proyectorrhh;

import Conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import javax.swing.*;
import static Conexion.Conexion.crearAccion;

public class PanelActualizar extends javax.swing.JPanel {
    
    public PanelActualizar() {
        initComponents();
        selecEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Casado", "Soltero" }));
        selecNivelAcademico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Primario", "Básico", "Diversificado",
        "Universitario", "Magister", "Doctorado"}));            
    }
    public boolean validarInformacion() {
        if (txtDireccion.getText().trim().isEmpty() ||
                txtTelefono.getText().trim().isEmpty() ||
                txtCorreo.getText().trim().isEmpty() ||
                txtEmergencia.getText().trim().isEmpty() ||
                fechaNacimiento.getDate() == null) {
            return false;
        }
        if (selecEstado.getSelectedItem().toString().equals("") ||
                selecNivelAcademico.getSelectedItem().toString().equals("")) {
            return false;
        }
        return true;
    }
    
    public void restablecerCampos() {
        buscarId.setText("");
        
        txtId.setText(""); txtNombres.setText(""); fechaContratacion.setDate(null);
        
        txtDireccion.setText(""); txtDireccion.setEnabled(false);
        txtTelefono.setText(""); txtTelefono.setEnabled(false);
        selecEstado.setSelectedIndex(0); selecEstado.setEnabled(false);
        selecNivelAcademico.setSelectedIndex(0); selecNivelAcademico.setEnabled(false);
        fechaNacimiento.setDate(null); fechaNacimiento.setEnabled(false);
        txtCorreo.setText(""); txtCorreo.setEnabled(false);
        txtEmergencia.setText(""); txtEmergencia.setEnabled(false);
        
        btnActualizar.setEnabled(false);
    }

    public void activarCamposInformacion() {
        btnActualizar.setEnabled(true); 
        txtDireccion.setEnabled(true);
        txtTelefono.setEnabled(true);
        txtEmergencia.setEnabled(true);
        txtCorreo.setEnabled(true);
        selecEstado.setEnabled(true);
        selecNivelAcademico.setEnabled(true); 
        fechaNacimiento.setEnabled(true);
    }
    
    public void buscarInformacionEmpleado(int id) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlEmpleado = "SELECT * FROM Empleado WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtEmpleado = conn.prepareStatement(sqlEmpleado);
            pstmtEmpleado.setInt(1, id);
            ResultSet rsEmpleado = pstmtEmpleado.executeQuery();

            if (rsEmpleado.next()) {
                int idEmpleado = rsEmpleado.getInt("idEmpleado");
                String nombres = rsEmpleado.getString("nombres");
                String apellidos = rsEmpleado.getString("apellidos");
                String direccion = rsEmpleado.getString("direccion");
                String telefono = rsEmpleado.getString("telefono");
                String email = rsEmpleado.getString("email");
                String telefono2 = rsEmpleado.getString("telEmergencia");
                String estadoCivil = rsEmpleado.getString("estadoCivil");
                Date nacimiento = rsEmpleado.getDate("fechaNacimiento");
                Date contratacion = rsEmpleado.getDate("fechaContratacion");
                String nivelAcademico = rsEmpleado.getString("nivelAcademico");

                txtId.setText(String.valueOf(idEmpleado));
                txtNombres.setText(nombres + " " + apellidos);
                txtDireccion.setText(direccion);
                txtCorreo.setText(email);
                txtTelefono.setText(telefono);
                txtEmergencia.setText(telefono2);
                selecEstado.setSelectedItem(estadoCivil);
                fechaContratacion.setDate(contratacion);
                fechaNacimiento.setDate(nacimiento);
                selecNivelAcademico.setSelectedItem(nivelAcademico);
                activarCamposInformacion();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "ID no encontrado en la base de datos.\n" +
                        "Intente con uno diferente.", 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                restablecerCampos();
            }

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void actualizarInformacion(int id) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlActualizar = "UPDATE Empleado SET "
                + "direccion = ?, "
                + "telefono = ?, "
                + "telEmergencia = ?, "
                + "email = ?, "
                + "estadoCivil = ?, "
                + "nivelAcademico = ?, "
                + "fechaNacimiento = ? "
                + "WHERE idEmpleado = ?";
        try {
            PreparedStatement pstmtActualizar = conn.prepareStatement(sqlActualizar);

            String direccion = txtDireccion.getText();
            String telefono = txtTelefono.getText();
            String telefonoEmergencia = txtEmergencia.getText();
            String email = txtCorreo.getText();
            String estadoCivil = (String) selecEstado.getSelectedItem();
            String nivelAcademico = (String) selecNivelAcademico.getSelectedItem();
            java.sql.Date fechaNac = new java.sql.Date(fechaNacimiento.getDate().getTime());

            pstmtActualizar.setString(1, direccion);
            pstmtActualizar.setString(2, telefono);
            pstmtActualizar.setString(3, telefonoEmergencia);
            pstmtActualizar.setString(4, email);
            pstmtActualizar.setString(5, estadoCivil);
            pstmtActualizar.setString(6, nivelAcademico);
            pstmtActualizar.setDate(7, fechaNac);
            pstmtActualizar.setInt(8, id);
            int filasActualizadas = pstmtActualizar.executeUpdate();
            if (filasActualizadas > 0) {
                String detalleAccion = "Actualización de informacion para el empleado: " + txtNombres.getText();
                crearAccion(id, "Actualización", detalleAccion);
                javax.swing.JOptionPane.showMessageDialog(this, "Información actualizada correctamente.", 
                        "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                restablecerCampos();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "No se pudo actualizar la información.\n" +
                        "Verifique el ID del empleado.", 
                        "Atención", javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelPersonal = new javax.swing.JPanel();
        fechaContratacion = new com.toedter.calendar.JDateChooser();
        jLabel8 = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        fechaNacimiento = new com.toedter.calendar.JDateChooser();
        txtTelefono = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtCorreo = new javax.swing.JTextField();
        selecEstado = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        txtEmergencia = new javax.swing.JTextField();
        txtId = new javax.swing.JTextField();
        selecNivelAcademico = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        btnActualizar = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnBuscarEmpleado = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        buscarId = new javax.swing.JTextField();

        setBackground(new java.awt.Color(204, 204, 255));
        setMaximumSize(new java.awt.Dimension(824, 445));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelPersonal.setBackground(new java.awt.Color(87, 225, 179));
        panelPersonal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        fechaContratacion.setEnabled(false);
        panelPersonal.add(fechaContratacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 10, 120, -1));

        jLabel8.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel8.setText("Nombre:");
        jLabel8.setName(""); // NOI18N
        panelPersonal.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 10, -1, -1));

        txtNombres.setEnabled(false);
        panelPersonal.add(txtNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, 280, -1));

        fechaNacimiento.setEnabled(false);
        panelPersonal.add(fechaNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 180, 440, -1));

        txtTelefono.setEnabled(false);
        panelPersonal.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 90, 440, -1));

        jLabel14.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel14.setText("Fecha de ingreso:");
        panelPersonal.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 10, -1, -1));

        txtCorreo.setEnabled(false);
        panelPersonal.add(txtCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 210, 440, -1));

        selecEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        selecEstado.setEnabled(false);
        panelPersonal.add(selecEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 120, 440, 30));

        jLabel18.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel18.setText("ID empleado:");
        panelPersonal.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        txtEmergencia.setEnabled(false);
        panelPersonal.add(txtEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 240, 440, -1));

        txtId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtId.setEnabled(false);
        panelPersonal.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 10, 50, -1));

        selecNivelAcademico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        selecNivelAcademico.setEnabled(false);
        panelPersonal.add(selecNivelAcademico, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 150, 440, 30));

        jLabel17.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel17.setText("Dirección:");
        panelPersonal.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 60, -1, -1));

        jLabel20.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel20.setText("Teléfono:");
        panelPersonal.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 90, -1, -1));

        jLabel22.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel22.setText("Email:");
        panelPersonal.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 210, -1, 20));

        jLabel23.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel23.setText("Nacimiento:");
        panelPersonal.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 180, -1, -1));

        jLabel24.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel24.setText("Nivel académico:");
        panelPersonal.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 150, -1, -1));

        jLabel25.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel25.setText("Estado civil:");
        panelPersonal.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 120, -1, -1));

        txtDireccion.setEnabled(false);
        panelPersonal.add(txtDireccion, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 60, 440, -1));

        jLabel27.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel27.setText("Tel. emergencia:");
        panelPersonal.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 240, -1, -1));

        btnActualizar.setBackground(new java.awt.Color(255, 255, 102));
        btnActualizar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/opcion-de-guardar-archivo.png"))); // NOI18N
        btnActualizar.setText("Actualizar Información");
        btnActualizar.setEnabled(false);
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });
        panelPersonal.add(btnActualizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 290, 180, 40));

        add(panelPersonal, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 90, 824, 360));

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Actualización de datos personales");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(0, 0, 470, 28);

        btnBuscarEmpleado.setBackground(new java.awt.Color(255, 255, 102));
        btnBuscarEmpleado.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/abrir-esquema-de-carpeta.png"))); // NOI18N
        btnBuscarEmpleado.setText("Mostrar");
        btnBuscarEmpleado.setToolTipText("");
        btnBuscarEmpleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarEmpleadoActionPerformed(evt);
            }
        });
        jPanel3.add(btnBuscarEmpleado);
        btnBuscarEmpleado.setBounds(720, 40, 90, 30);

        jLabel26.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel26.setText("ID del empleado para actualizar información:");
        jPanel3.add(jLabel26);
        jLabel26.setBounds(270, 50, 290, 17);

        buscarId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jPanel3.add(buscarId);
        buscarId.setBounds(570, 40, 60, 30);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 90));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarEmpleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarEmpleadoActionPerformed
        // TODO add your handling code here:
        try {
            int id = Integer.parseInt(buscarId.getText().trim());
            buscarInformacionEmpleado(id);       
            buscarId.setText("");
        } catch (NumberFormatException e){
            javax.swing.JOptionPane.showMessageDialog(this, "El ID ingresado es incorrecto...\n"
                    + "Asegurese de ingresar un valor numerico entero para continuar.\n" + e, 
                                "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            restablecerCampos();
        }
    }//GEN-LAST:event_btnBuscarEmpleadoActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        // TODO add your handling code here:
        if (validarInformacion()) {
         int opcion = javax.swing.JOptionPane.showConfirmDialog(this, 
            "Esta seguro que desea actualizar la información para el empleado " + txtId.getText(), 
            "Atención", 
            javax.swing.JOptionPane.OK_CANCEL_OPTION);
        
            if (opcion == javax.swing.JOptionPane.OK_OPTION) {
                int idActualizar = Integer.parseInt(txtId.getText().trim());
                actualizarInformacion(idActualizar); 
                
            } else if (opcion == javax.swing.JOptionPane.CANCEL_OPTION) {
            } 
        } else {
            JOptionPane.showMessageDialog(null, "Por favor, complete todos los campos.");
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnBuscarEmpleado;
    private javax.swing.JTextField buscarId;
    private com.toedter.calendar.JDateChooser fechaContratacion;
    private com.toedter.calendar.JDateChooser fechaNacimiento;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel panelPersonal;
    private javax.swing.JComboBox<String> selecEstado;
    private javax.swing.JComboBox<String> selecNivelAcademico;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtEmergencia;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
