package proyectorrhh;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Date;
import Conexion.Conexion;
import static Conexion.Conexion.buscarNuevoID;
import static Conexion.Conexion.crearAccion;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class PanelContratacion extends javax.swing.JPanel {

    public PanelContratacion() {
        initComponents();
        
        selecEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Casado", "Soltero" }));
        selecDepartamento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Recursos Humanos", "Contabilidad", "Ventas",
        "Producción"}));
        selecNivelAcademico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Primario", "Básico", "Diversificado",
        "Universitario", "Magister", "Doctorado"}));
        int nuevoID = buscarNuevoID();
        txtEmpleado.setText(String.valueOf(nuevoID));
    }
    
    public boolean ValidarInformacion() {
        if (txtNombres.getText().trim().isEmpty()) {
            return false;
        }
        if (txtApellidos.getText().trim().isEmpty()) {
            return false;
        }
        if (txtDpi.getText().trim().isEmpty()) {
            return false;
        }
        if (txtNombres.getText().trim().isEmpty()) {
            return false;
        }
        if (txtDireccion.getText().trim().isEmpty()) {
            return false;
        }
        if (txtTelefono.getText().trim().isEmpty()) {
            return false;
        }
        if (txtCorreo.getText().trim().isEmpty()) {
            return false;
        }
        if (!selecIgss.isSelected() && txtIGSS.getText().trim().isEmpty()) {
            return false;
        }
        if (txtNIT.getText().trim().isEmpty()) {
            return false;
        }
        if (txtEmergencia.getText().trim().isEmpty()) {
            return false;
        }
        if (txtTitulo.getText().trim().isEmpty()) {
            return false;
        }
        if (txtPuesto.getText().trim().isEmpty()) {
            return false;
        }
        if (txtSalario.getText().trim().isEmpty()) {
            return false;
        }
        try {
            double salario;
            salario = Double.parseDouble(txtSalario.getText().trim());
        } catch (NumberFormatException e) {
            return false;
        }
        if (selecEstado.getSelectedItem().toString().equals("")) {
            return false;
        }
        if (selecNivelAcademico.getSelectedItem().toString().equals("")) {
            return false;
        }
        if (selecDepartamento.getSelectedItem().toString().equals("")) { 
            return false;
        }
        if (dateIngreso.getDate() == null || dateNacimiento.getDate() == null) {
            return false;
        }
        return true;
    }
    
    public void restablecerCampos() {
        selecEstado.setSelectedIndex(0);
        selecNivelAcademico.setSelectedIndex(0);
        selecDepartamento.setSelectedIndex(0);
        dateIngreso.setDate(null);
        dateNacimiento.setDate(null);

        txtNombres.setText("");
        txtApellidos.setText("");
        txtDireccion.setText("");
        txtDpi.setText("");
        txtTelefono.setText("");
        txtIGSS.setText("");
        txtCorreo.setText("");
        txtEmergencia.setText("");
        txtNIT.setText("");
        txtTitulo.setText("");
        txtPuesto.setText("");
        txtSalario.setText("");
        int nuevoID = buscarNuevoID();
        txtEmpleado.setText(String.valueOf(nuevoID));
    }
    
    public void crearEmpleado() {
        double salario;
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String correo = txtCorreo.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String dpi = txtDpi.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String emergencia = txtEmergencia.getText().trim();
        String nit = txtNIT.getText().trim();
        String puesto = txtPuesto.getText().trim();
        String titulo = txtTitulo.getText().trim();
        salario = Double.parseDouble(txtSalario.getText().trim());
        String estado = (String) selecEstado.getSelectedItem();
        String departamento = (String) selecDepartamento.getSelectedItem();
        String nivelAcademico = (String) selecNivelAcademico.getSelectedItem();
        Date fechaIngreso = dateIngreso.getDate();
        Date fechaNacimiento = dateNacimiento.getDate();
        int vacaciones = 0;
        String igss;
        
        if (selecIgss.isSelected()) {
            igss = dpi;
        } else {
            igss = txtIGSS.getText().trim();
        }

        String sql = "INSERT INTO Empleado (DPI, nombres, apellidos, direccion, telefono, email, IGSS, NIT, telEmergencia, estadoCivil, fechaNacimiento, fechaContratacion, nivelAcademico, tituloObtenido, departamentoAsignado, puestoAsignado, salario, vacaciones, ultimaActualizacionVacaciones) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Conexion conexionDB = new Conexion();
        Connection con = conexionDB.getConexion();

        try {
            if (con != null) {
                PreparedStatement pstmt = con.prepareStatement(sql);

                pstmt.setString(1, dpi);
                pstmt.setString(2, nombres);
                pstmt.setString(3, apellidos);
                pstmt.setString(4, direccion);
                pstmt.setString(5, telefono);
                pstmt.setString(6, correo);
                pstmt.setString(7, igss);
                pstmt.setString(8, nit);
                pstmt.setString(9, emergencia);
                pstmt.setString(10, estado);
                pstmt.setDate(11, new java.sql.Date(fechaNacimiento.getTime()));
                pstmt.setDate(12, new java.sql.Date(fechaIngreso.getTime()));
                pstmt.setString(13, nivelAcademico);
                pstmt.setString(14, titulo);
                pstmt.setString(15, departamento);
                pstmt.setString(16, puesto);
                pstmt.setDouble(17, salario);
                pstmt.setInt(18, vacaciones);
                pstmt.setDate(19, new java.sql.Date(fechaIngreso.getTime()));

                int filasInsertadas = pstmt.executeUpdate();

                if (filasInsertadas > 0) {
                    javax.swing.JOptionPane.showMessageDialog(this, "El empleado se ha agregado correctamente a la base de datos.", 
                                "Información", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "No se ha podido agregar al empleado a la base de datos. \nIntente nuevamente o comuniquese con soporte.", 
                                "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            } else {
                System.out.println("Error: la conexión a la base de datos no se estableció.");
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                            "Información", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexionDB.cerrarConexion();
        }
    }
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        Titulo = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtApellidos = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        dateNacimiento = new com.toedter.calendar.JDateChooser();
        jLabel13 = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        txtCorreo = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        selecEstado = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        txtIGSS = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        txtNIT = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        txtEmergencia = new javax.swing.JTextField();
        jLabel26 = new javax.swing.JLabel();
        txtEmpleado = new javax.swing.JTextField();
        txtNombres = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtDpi = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        dateIngreso = new com.toedter.calendar.JDateChooser();
        jLabel14 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        selecDepartamento = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();
        txtPuesto = new javax.swing.JTextField();
        jLabel25 = new javax.swing.JLabel();
        txtSalario = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        selecNivelAcademico = new javax.swing.JComboBox<>();
        jLabel20 = new javax.swing.JLabel();
        txtTitulo = new javax.swing.JTextField();
        btnContratar = new javax.swing.JButton();
        selecIgss = new javax.swing.JToggleButton();

        setBackground(new java.awt.Color(204, 204, 255));
        setPreferredSize(new java.awt.Dimension(824, 445));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        Titulo.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        Titulo.setForeground(new java.awt.Color(51, 0, 51));
        Titulo.setText("Nuevos Empleados");
        jPanel3.add(Titulo);
        Titulo.setBounds(0, 0, 380, 28);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 40));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel8.setText("Nombres:");
        jLabel8.setName(""); // NOI18N
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        jLabel9.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel9.setText("Apellidos:");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 50, -1, -1));
        jPanel1.add(txtApellidos, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 50, 170, -1));

        jLabel12.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel12.setText("Nacimiento:");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, -1, -1));
        jPanel1.add(dateNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 90, 170, -1));

        jLabel13.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel13.setText("Teléfono:");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, -1, -1));
        jPanel1.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 130, 170, -1));

        jLabel15.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel15.setText("Email:");
        jPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 130, -1, 20));
        jPanel1.add(txtCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 130, 170, -1));

        jLabel16.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel16.setText("Estado civil:");
        jPanel1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, -1, -1));

        selecEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel1.add(selecEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 170, 170, -1));

        jLabel17.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel17.setText("Afiliación IGSS:");
        jPanel1.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 160, -1, -1));
        jPanel1.add(txtIGSS, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 170, 170, -1));

        jLabel18.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel18.setText("NIT:");
        jPanel1.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, -1, -1));
        jPanel1.add(txtNIT, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 210, 170, -1));

        jLabel21.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel21.setText("Tel. emergencia:");
        jPanel1.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 210, -1, -1));
        jPanel1.add(txtEmergencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 210, 170, -1));

        jLabel26.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel26.setText("No. Empleado asignado:");
        jPanel1.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        txtEmpleado.setEditable(false);
        txtEmpleado.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtEmpleado.setEnabled(false);
        jPanel1.add(txtEmpleado, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 10, 170, -1));
        jPanel1.add(txtNombres, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 50, 170, -1));

        jLabel10.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel10.setText("DPI:");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 10, -1, -1));
        jPanel1.add(txtDpi, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 10, 169, -1));

        jLabel11.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel11.setText("Dirección:");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 90, -1, -1));
        jPanel1.add(txtDireccion, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 90, 170, -1));
        jPanel1.add(dateIngreso, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 290, 169, -1));

        jLabel14.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel14.setText("Fecha de ingreso:");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 290, -1, -1));

        jLabel22.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel22.setText("Departamento asignado:");
        jPanel1.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 250, -1, -1));

        selecDepartamento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel1.add(selecDepartamento, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 250, 170, -1));

        jLabel23.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel23.setText("Puesto asginado:");
        jPanel1.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 330, -1, -1));
        jPanel1.add(txtPuesto, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 330, 170, -1));

        jLabel25.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel25.setText("Salario asignado:");
        jPanel1.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 290, -1, -1));
        jPanel1.add(txtSalario, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 290, 170, -1));

        jLabel19.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel19.setText("Nivel académico:");
        jPanel1.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 250, -1, -1));

        selecNivelAcademico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel1.add(selecNivelAcademico, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 250, 170, -1));

        jLabel20.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel20.setText("Título obtenido:");
        jPanel1.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 330, -1, -1));
        jPanel1.add(txtTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 330, 170, -1));

        btnContratar.setBackground(new java.awt.Color(51, 255, 51));
        btnContratar.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnContratar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/mas-simbolo-negro (1).png"))); // NOI18N
        btnContratar.setText("Agregar nuevo Empleado");
        btnContratar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnContratarActionPerformed(evt);
            }
        });
        jPanel1.add(btnContratar, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 360, 220, 40));

        selecIgss.setBackground(new java.awt.Color(215, 51, 231));
        selecIgss.setText("IGSS igual al DPI");
        selecIgss.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                selecIgssActionPerformed(evt);
            }
        });
        jPanel1.add(selecIgss, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 180, 150, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 37, 824, 410));
    }// </editor-fold>//GEN-END:initComponents

    private void btnContratarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnContratarActionPerformed
        if (!ValidarInformacion()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Información incompleta o incorrecta, favor verifiquela antes de continuar.", 
                    "Revisar Información", javax.swing.JOptionPane.ERROR_MESSAGE);
        } else {
            int opcion = javax.swing.JOptionPane.showConfirmDialog(this, 
            "¿Está seguro que quiere agregar a: " + 
            txtNombres.getText() + " " + txtApellidos.getText() + " como nuevo empleado?", 
            "Atención", 
            javax.swing.JOptionPane.OK_CANCEL_OPTION);
            if (opcion == javax.swing.JOptionPane.OK_OPTION) {
                crearEmpleado();
                int idEmpleado = Integer.parseInt(txtEmpleado.getText().trim());
                String nombre = txtNombres.getText().trim() + " " + txtApellidos.getText().trim();
                String detalleAccion = "Se agrego al empleado " + nombre + " para el departamento de " + 
                        selecDepartamento.getSelectedItem().toString();
                
                crearAccion(idEmpleado, "Nuevo empleado", detalleAccion);
                javax.swing.JOptionPane.showMessageDialog(this, "Se ha ingresado a un nuevo empleado: " + txtNombres.getText().trim() +
                        txtApellidos.getText().trim(), 
                        "Correcto", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                restablecerCampos();
            } else if (opcion == javax.swing.JOptionPane.CANCEL_OPTION) {
            } 
        }
    }//GEN-LAST:event_btnContratarActionPerformed

    private void selecIgssActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selecIgssActionPerformed
        // TODO add your handling code here:
        if (selecIgss.isSelected()) {
        txtIGSS.setEnabled(false); // Deshabilitar el JTextField
        txtIGSS.setText("");
        selecIgss.setBackground(Color.YELLOW); // Cambiar color a amarillo
        } else {
            txtIGSS.setEnabled(true); // Habilitar el JTextField
            selecIgss.setBackground(new Color(215, 51, 231));  // Cambiar color a verde
        }
    }//GEN-LAST:event_selecIgssActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Titulo;
    private javax.swing.JButton btnContratar;
    private com.toedter.calendar.JDateChooser dateIngreso;
    private com.toedter.calendar.JDateChooser dateNacimiento;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JComboBox<String> selecDepartamento;
    private javax.swing.JComboBox<String> selecEstado;
    private javax.swing.JToggleButton selecIgss;
    private javax.swing.JComboBox<String> selecNivelAcademico;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtDpi;
    private javax.swing.JTextField txtEmergencia;
    private javax.swing.JTextField txtEmpleado;
    private javax.swing.JTextField txtIGSS;
    private javax.swing.JTextField txtNIT;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtPuesto;
    private javax.swing.JTextField txtSalario;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTitulo;
    // End of variables declaration//GEN-END:variables
}
