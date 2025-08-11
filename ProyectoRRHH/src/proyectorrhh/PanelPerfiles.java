package proyectorrhh;

import Conexion.Conexion;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PanelPerfiles extends javax.swing.JPanel {
    public PanelPerfiles() {
        initComponents();
    }
    
    public void buscarInformacionEmpleado(int id) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlEmpleado = "SELECT * FROM Empleado WHERE idEmpleado = ?";
        String sqlContrato = "SELECT estadoContrato FROM Contrato WHERE idEmpleado = ? AND estadoContrato IN ('Activo', 'En espera')";
        try {
            PreparedStatement pstmtEmpleado = conn.prepareStatement(sqlEmpleado);
            pstmtEmpleado.setInt(1, id);
            ResultSet rsEmpleado = pstmtEmpleado.executeQuery();
            if (rsEmpleado.next()) {
                int idEmpleado = rsEmpleado.getInt("idEmpleado");
                String dpi = rsEmpleado.getString("DPI");
                String nombres = rsEmpleado.getString("nombres");
                String apellidos = rsEmpleado.getString("apellidos");
                String direccion = rsEmpleado.getString("direccion");
                String telefono = rsEmpleado.getString("telefono");
                String email = rsEmpleado.getString("email");
                String igss = rsEmpleado.getString("IGSS");
                String nit = rsEmpleado.getString("NIT");
                String telefono2 = rsEmpleado.getString("telEmergencia");
                String estadoCivil = rsEmpleado.getString("estadoCivil");
                Date nacimiento = rsEmpleado.getDate("fechaNacimiento");
                Date contratacion = rsEmpleado.getDate("fechaContratacion");
                String nivelAcademico = rsEmpleado.getString("nivelAcademico");
                String titulo = rsEmpleado.getString("tituloObtenido");
                String departamento = rsEmpleado.getString("departamentoAsignado");
                String puesto = rsEmpleado.getString("puestoAsignado");
                int vacaciones = rsEmpleado.getInt("vacaciones");
                Date actualizacionVacas = rsEmpleado.getDate("ultimaActualizacionVacaciones");
                double salario = rsEmpleado.getDouble("salario");
                
                PreparedStatement pstmtContrato = conn.prepareStatement(sqlContrato);
                pstmtContrato.setInt(1, id);
                ResultSet rsContrato = pstmtContrato.executeQuery();
                if (rsContrato.next()) {
                    txtEstadoContrato.setText(rsContrato.getString("estadoContrato"));
                    btnContrato.setEnabled(true);
                } else {
                    txtEstadoContrato.setText("Sin contrato vigente");
                    btnContrato.setEnabled(false);
                }
                SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
                String fechaContratacion = formatoFecha.format(contratacion);
                String fechaNacimiento = formatoFecha.format(nacimiento);
                String fechaVacas = formatoFecha.format(actualizacionVacas);
                
                txtId.setText(String.valueOf(idEmpleado));
                txtNombre.setText(nombres);
                txtApellido.setText(apellidos);
                txtNacimiento.setText(fechaNacimiento);
                txtDireccion.setText(direccion);
                txtCorreo.setText(email);
                txtIgss.setText(igss);
                txtTelefono.setText(telefono);
                txtDpi.setText(dpi);
                txtNit.setText(nit);
                txtTelefono2.setText(telefono2);
                txtEstado.setText(estadoCivil);
                txtContratacion.setText(fechaContratacion);
                txtDepartamento.setText(departamento);
                txtPuesto.setText(puesto);
                txtSalario.setText(String.valueOf(salario));
                txtVacaciones.setText(String.valueOf(vacaciones));
                txtFechaVacas.setText(fechaVacas); 
                txtNivel.setText(nivelAcademico);
                txtTitulo.setText(titulo);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "ID no encontrado en la base de datos.\n" +
                        "Intente con uno diferente.", "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                restaurarCampos();
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void leerContratoPDF(String idEmpleado, String nombreCompleto) {
        String rutaArchivo = "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Contratos\\"
                + idEmpleado + "_" + nombreCompleto.replace(" ", "_") + ".pdf";

        try {
            File archivoPDF = new File(rutaArchivo);

            if (archivoPDF.exists()) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(archivoPDF);
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "El tipo de archivo seleccionado no corresponde a un reporte.", 
                            "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Este empleado no cuenta con un contrato digital.", 
                        "Información", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (IOException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Ha ocurrido un error inesperado al abrir el archivo.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void restaurarCampos() {
        buscarId.setText("");
        txtId.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtNacimiento.setText("");
        txtDireccion.setText("");
        txtCorreo.setText("");
        txtIgss.setText("");
        txtTelefono.setText("");
        txtDpi.setText("");
        txtNit.setText("");
        txtTelefono2.setText("");
        txtEstado.setText("");
        txtContratacion.setText("");
        txtDepartamento.setText("");
        txtPuesto.setText("");
        txtSalario.setText("");
        txtVacaciones.setText("");
        txtFechaVacas.setText(""); 
        txtEstadoContrato.setText("");
        txtNivel.setText("");
        txtTitulo.setText("");
        btnContrato.setEnabled(false); 
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnBuscarEmpleado = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        buscarId = new javax.swing.JTextField();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        txtTitulo = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        txtDpi = new javax.swing.JLabel();
        txtNombre = new javax.swing.JLabel();
        txtApellido = new javax.swing.JLabel();
        txtNit = new javax.swing.JLabel();
        txtNacimiento = new javax.swing.JLabel();
        txtEstado = new javax.swing.JLabel();
        txtContratacion = new javax.swing.JLabel();
        txtDepartamento = new javax.swing.JLabel();
        txtPuesto = new javax.swing.JLabel();
        txtSalario = new javax.swing.JLabel();
        txtNivel = new javax.swing.JLabel();
        btnContrato = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JLabel();
        txtTelefono2 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        txtId = new javax.swing.JLabel();
        txtIgss = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        txtCorreo = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtVacaciones = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtEstadoContrato = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtFechaVacas = new javax.swing.JLabel();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Perfiles de Empleados");
        jLabel1.setToolTipText("");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(0, 0, 288, 28);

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
        btnBuscarEmpleado.setBounds(700, 20, 100, 30);

        jLabel7.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel7.setText("Codigo del empleado (ID):");
        jPanel3.add(jLabel7);
        jLabel7.setBounds(400, 30, 180, 17);

        buscarId.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        buscarId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jPanel3.add(buscarId);
        buscarId.setBounds(600, 20, 70, 30);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 70));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/FotoDePerfil (1).png"))); // NOI18N
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, -1, -1));

        jLabel8.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel8.setText("Nombres:");
        jPanel1.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 80, -1, -1));

        jLabel9.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel9.setText("Apellidos:");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 110, -1, -1));

        jLabel10.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(204, 0, 204));
        jLabel10.setText("INFORMACIÓN ACADÉMICA");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 230, -1, -1));

        jLabel13.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel13.setText("Departamento asignado:");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 260, -1, -1));

        jLabel14.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel14.setText("Salario mensual aprobado:");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, -1, -1));

        jLabel15.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel15.setText("Fecha de nacimiento:");
        jPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 140, -1, -1));

        jLabel16.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel16.setText("DPI:");
        jPanel1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 110, -1, -1));

        jLabel17.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(204, 0, 204));
        jLabel17.setText("INFORMACIÓN PERSONAL");
        jPanel1.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 20, -1, -1));

        jLabel18.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel18.setText("Puesto asignado:");
        jPanel1.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, -1, -1));

        jLabel19.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel19.setText("NIT:");
        jPanel1.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 140, -1, -1));

        jLabel20.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel20.setText("Título obtenido:");
        jPanel1.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 280, -1, -1));

        jLabel21.setFont(new java.awt.Font("Georgia", 1, 18)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(204, 0, 204));
        jLabel21.setText("INFORMACIÓN LABORAL");
        jPanel1.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 220, -1, -1));

        jLabel22.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel22.setText("Fecha de contratación:");
        jPanel1.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 240, -1, -1));

        jLabel23.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel23.setText("Nivel académico:");
        jPanel1.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 250, -1, 30));

        txtTitulo.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 280, 170, 20));

        jLabel25.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel25.setText("ID Empleado:");
        jPanel1.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 50, -1, -1));

        txtDpi.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtDpi, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 110, 120, 20));

        txtNombre.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 80, 170, 20));

        txtApellido.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtApellido, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 110, 170, 20));

        txtNit.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtNit, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 140, 120, 20));

        txtNacimiento.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtNacimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 140, 170, 20));

        txtEstado.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 200, 120, 20));

        txtContratacion.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtContratacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 240, 170, 20));

        txtDepartamento.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtDepartamento, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 260, 170, 20));

        txtPuesto.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtPuesto, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 280, 170, 20));

        txtSalario.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtSalario, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 300, 130, 20));

        txtNivel.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtNivel, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 260, 170, 20));

        btnContrato.setBackground(new java.awt.Color(134, 103, 191));
        btnContrato.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/editor-de-seleccion-de-fuentes (1).png"))); // NOI18N
        btnContrato.setText("Ver contrato PDF");
        btnContrato.setEnabled(false);
        btnContrato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnContratoActionPerformed(evt);
            }
        });
        jPanel1.add(btnContrato, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 320, 180, 40));

        jLabel12.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel12.setText("Dirección:");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 170, -1, -1));

        txtDireccion.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtDireccion, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 170, 170, 20));

        jLabel24.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel24.setText("Telefono:");
        jPanel1.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 80, -1, -1));

        jLabel26.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel26.setText("Telefono 2:");
        jPanel1.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 170, -1, -1));

        txtTelefono.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 80, 120, 20));

        txtTelefono2.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtTelefono2, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 170, 120, 20));

        jLabel27.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel27.setText("Estado civil:");
        jPanel1.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 200, -1, -1));

        txtId.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 50, 170, 20));

        txtIgss.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtIgss, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 50, 120, 20));

        jLabel28.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel28.setText("IGSS:");
        jPanel1.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 50, -1, -1));

        jLabel29.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel29.setText("Email:");
        jPanel1.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 200, -1, -1));

        txtCorreo.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtCorreo, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 200, 170, 20));

        jLabel3.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel3.setText("Estado del contrato");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 340, -1, -1));

        txtVacaciones.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtVacaciones, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 320, 30, 20));

        jLabel4.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel4.setText("Calculadas hasta:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 320, -1, -1));

        txtEstadoContrato.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtEstadoContrato, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 340, 150, 20));

        jLabel5.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel5.setText("Vacaciones disponibles:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, -1, -1));

        txtFechaVacas.setFont(new java.awt.Font("Georgia", 1, 14)); // NOI18N
        jPanel1.add(txtFechaVacas, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 320, 140, 20));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 70, 830, 380));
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
            restaurarCampos();
        }
    }//GEN-LAST:event_btnBuscarEmpleadoActionPerformed

    private void btnContratoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnContratoActionPerformed
        // TODO add your handling code here:
        String id = txtId.getText().trim();
        String nombre = txtNombre.getText().trim() + " " + txtApellido.getText().trim();
        leerContratoPDF(id, nombre);
    }//GEN-LAST:event_btnContratoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscarEmpleado;
    private javax.swing.JButton btnContrato;
    private javax.swing.JTextField buscarId;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel txtApellido;
    private javax.swing.JLabel txtContratacion;
    private javax.swing.JLabel txtCorreo;
    private javax.swing.JLabel txtDepartamento;
    private javax.swing.JLabel txtDireccion;
    private javax.swing.JLabel txtDpi;
    private javax.swing.JLabel txtEstado;
    private javax.swing.JLabel txtEstadoContrato;
    private javax.swing.JLabel txtFechaVacas;
    private javax.swing.JLabel txtId;
    private javax.swing.JLabel txtIgss;
    private javax.swing.JLabel txtNacimiento;
    private javax.swing.JLabel txtNit;
    private javax.swing.JLabel txtNivel;
    private javax.swing.JLabel txtNombre;
    private javax.swing.JLabel txtPuesto;
    private javax.swing.JLabel txtSalario;
    private javax.swing.JLabel txtTelefono;
    private javax.swing.JLabel txtTelefono2;
    private javax.swing.JLabel txtTitulo;
    private javax.swing.JLabel txtVacaciones;
    // End of variables declaration//GEN-END:variables
}
