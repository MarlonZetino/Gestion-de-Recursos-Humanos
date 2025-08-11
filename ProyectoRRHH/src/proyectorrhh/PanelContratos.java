package proyectorrhh;

import Conexion.Conexion;
import java.awt.Color;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import static Conexion.Conexion.buscarNuevoIdContrato;
import com.itextpdf.text.pdf.AcroFields;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import static Conexion.Conexion.crearAccion;

public class PanelContratos extends javax.swing.JPanel {

    public PanelContratos() {
        initComponents();
        boxTipoContrato.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Temporal", "Indefinido", "Por proyecto"}));
        selecDuracion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Sin selección"}));
        txtDepto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Recursos Humanos", "Contabilidad", "Ventas",
        "Producción"}));
        int nuevoIdContrato = buscarNuevoIdContrato();
        idContrato.setText(String.valueOf(nuevoIdContrato));
        boxTipoContrato.addActionListener((java.awt.event.ActionEvent evt) -> {
            String seleccion = (String) boxTipoContrato.getSelectedItem();
            switch (seleccion) {
                case "Indefinido":
                    selecDuracion.setEnabled(false);
                    selecDuracion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Indefinido"}));
                    break;
                case "Temporal":
                    selecDuracion.setEnabled(true);
                    selecDuracion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"6 meses", "1 año", "18 meses"}));
                    break;
                case "Por proyecto":
                    selecDuracion.setEnabled(true);
                    selecDuracion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"6 meses", "1 año", "18 meses"}));
                    break;
            }
        });       
    }
    
    public void habilitarCamposNuevo() {
        dateContrato.setEnabled(true);
        boxTipoContrato.setEnabled(true);
        btnNuevoContrato.setEnabled(true);
        jPanel1.setBackground(new Color(87,225,179));  
    }
    
    public void restaurarCampos() {
        buscarId.setText("");
        //TODOS LOS CAMPOS DE NUEVO CONTRATO
        txtID.setText(""); 
        txtNombre.setText(""); txtDpi.setText("");
        txtDepto.setSelectedIndex(0); txtPuesto.setText("");
        txtSalario.setText(""); boxTipoContrato.setSelectedIndex(0); boxTipoContrato.setEnabled(false);
        dateContrato.setDate(null); dateContrato.setEnabled(false);
        btnNuevoContrato.setEnabled(false);
        selecDuracion.setEnabled(false); selecDuracion.setSelectedIndex(0);
        jPanel1.setBackground(new Color(204,235,235)); 
    }
    
    public void cargarInformacion(int id) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlEmpleado = "SELECT idEmpleado, nombres, apellidos, DPI, departamentoAsignado, puestoAsignado, salario " +
                             "FROM Empleado WHERE idEmpleado = ?";

        String sqlContrato = "SELECT estadoContrato FROM Contrato WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtEmpleado = conn.prepareStatement(sqlEmpleado);
            pstmtEmpleado.setInt(1, id);
            ResultSet rsEmpleado = pstmtEmpleado.executeQuery();

            if (rsEmpleado.next()) {
                int idEmpleado = rsEmpleado.getInt("idEmpleado");
                String nombres = rsEmpleado.getString("nombres");
                String apellidos = rsEmpleado.getString("apellidos");
                String dpi = rsEmpleado.getString("DPI");
                String departamento = rsEmpleado.getString("departamentoAsignado");
                String puesto = rsEmpleado.getString("puestoAsignado");
                double salario = rsEmpleado.getDouble("salario");

                String nombreCompleto = nombres + " " + apellidos;

                PreparedStatement pstmtContrato = conn.prepareStatement(sqlContrato);
                pstmtContrato.setInt(1, id);
                ResultSet rsContrato = pstmtContrato.executeQuery();
                boolean tieneContratoRestrictivo = false;
                while (rsContrato.next()) {
                    String estadoContrato = rsContrato.getString("estadoContrato");
                    if (estadoContrato.equals("Activo") || estadoContrato.equals("En espera")) {
                        tieneContratoRestrictivo = true;
                        break;
                    }
                }
                if (tieneContratoRestrictivo) {
                    javax.swing.JOptionPane.showMessageDialog(this, "El empleado ya tiene un contrato activo o en espera.", 
                                            "Advertencia", javax.swing.JOptionPane.WARNING_MESSAGE);
                    restaurarCampos();
                    return;
                }
                txtID.setText(String.valueOf(idEmpleado));
                txtNombre.setText(nombreCompleto);
                txtDpi.setText(dpi);
                txtDepto.setSelectedItem(departamento);
                txtPuesto.setText(puesto);
                txtSalario.setText(String.valueOf(salario));
                habilitarCamposNuevo();

            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "ID no encontrado en la base de datos.\n" +
                        "Intente con uno diferente.", "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                restaurarCampos();
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public void rellenarPlantillaPDF() {
        try {
            String idEmpleado = txtID.getText().trim();
            String nombreCompleto = txtNombre.getText().trim();
            String dpi = txtDpi.getText();
            String fechaInicio = new SimpleDateFormat("dd/MM/yyyy").format(dateContrato.getDate());
            String tipoContrato = (String) boxTipoContrato.getSelectedItem();
            String duracion = (String) selecDuracion.getSelectedItem();
            String puesto = txtPuesto.getText();
            String departamento = (String) txtDepto.getSelectedItem();
            String salario = txtSalario.getText();

            String rutaPlantilla = "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Archivos de Texto\\PlantillaContrato.pdf";
            String rutaArchivoSalida = "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Contratos\\" + idEmpleado + "_" + nombreCompleto.replace(" ", "_") + ".pdf";

            PdfReader reader = new PdfReader(rutaPlantilla);
            PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(rutaArchivoSalida));

            AcroFields fields = stamper.getAcroFields();
            fields.setField("Text1", nombreCompleto);
            fields.setField("Text4", dpi);
            fields.setField("Text3", fechaInicio);
            fields.setField("Text5", tipoContrato);
            fields.setField("Text6", duracion);
            fields.setField("Text7", puesto);
            fields.setField("Text8", departamento);
            fields.setField("Text9", salario);
            fields.setField("Text10", nombreCompleto);

            stamper.setFormFlattening(true);

            stamper.close();
            reader.close();

            System.out.println("PDF generado exitosamente en: " + rutaArchivoSalida);
            
            File pdfFile = new File(rutaArchivoSalida);
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                desktop.open(pdfFile);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void guardarNuevoContrato() {
        String idEmpleado = txtID.getText().trim(); 
        String nombreCompleto = txtNombre.getText().trim();
        Date fechaInicio = dateContrato.getDate(); 
        String tipoContrato = (String) boxTipoContrato.getSelectedItem();
        String duracion = (String) selecDuracion.getSelectedItem();
        String salario = txtSalario.getText().trim();

        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();
        String sql = "INSERT INTO Contrato (idEmpleado, nombre, fechaContrato, tipoContrato, duracionContrato, salario) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setInt(1, Integer.parseInt(idEmpleado));
            pstmt.setString(2, nombreCompleto);
            pstmt.setDate(3, new java.sql.Date(fechaInicio.getTime()));
            pstmt.setString(4, tipoContrato);
            pstmt.setString(5, duracion);
            pstmt.setDouble(6, Double.parseDouble(salario));

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(null, "Contrato guardado exitosamente.");
                rellenarPlantillaPDF();
                
                int id = Integer.parseInt(idEmpleado);
                String detalleAccion = "Se creado un nuevo contrato de tipo " + tipoContrato +
                        " con una duracion de " + duracion + " para el empleado " + nombreCompleto;
                crearAccion(id, "Nuevo contrato", detalleAccion);
                restaurarCampos();
                int nuevoIdContrato = buscarNuevoIdContrato();
                idContrato.setText(String.valueOf(nuevoIdContrato));
            } else {
                JOptionPane.showMessageDialog(null, "Error al guardar el contrato.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error de SQL: " + e.getMessage());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error: Asegúrese de que el salario y el ID sean números.");
        } finally {
            conexion.cerrarConexion();
        }
    }

    public boolean validarCamposNuevo() {
        return !(dateContrato.getDate() == null || boxTipoContrato.getSelectedIndex() ==0);
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        Titulo = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        buscarId = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        idContrato = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtID = new javax.swing.JTextField();
        txtDpi = new javax.swing.JTextField();
        txtPuesto = new javax.swing.JTextField();
        txtSalario = new javax.swing.JTextField();
        jLabel35 = new javax.swing.JLabel();
        selecDuracion = new javax.swing.JComboBox<>();
        boxTipoContrato = new javax.swing.JComboBox<>();
        dateContrato = new com.toedter.calendar.JDateChooser();
        btnNuevoContrato = new javax.swing.JButton();
        txtDepto = new javax.swing.JComboBox<>();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        Titulo.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        Titulo.setForeground(new java.awt.Color(51, 0, 51));
        Titulo.setText("Nuevos contratos");
        jPanel3.add(Titulo);
        Titulo.setBounds(0, 0, 290, 28);

        jLabel36.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel36.setText("ID del empleado para generar nuevo Contrato:");
        jPanel3.add(jLabel36);
        jLabel36.setBounds(290, 40, 300, 17);

        buscarId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jPanel3.add(buscarId);
        buscarId.setBounds(600, 30, 60, 30);

        btnBuscar.setBackground(new java.awt.Color(255, 153, 51));
        btnBuscar.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnBuscar.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/lupa (1).png"))); // NOI18N
        btnBuscar.setText("Aceptar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        jPanel3.add(btnBuscar);
        btnBuscar.setBounds(690, 40, 120, 25);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 830, 80));

        jPanel1.setBackground(new java.awt.Color(204, 235, 235));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel26.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel26.setText("ID Empleado relacionado:");
        jPanel1.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 30, -1, -1));

        jLabel27.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel27.setText("Duración del contrato:");
        jPanel1.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 270, -1, -1));

        jLabel28.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel28.setText("Nombre:");
        jPanel1.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, -1, -1));

        jLabel29.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel29.setText("Fecha del contrato:");
        jPanel1.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 270, -1, -1));

        jLabel30.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel30.setText("DPI:");
        jPanel1.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 90, -1, -1));

        jLabel31.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel31.setText("ID Contrato:");
        jPanel1.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, -1, -1));

        jLabel32.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel32.setText("Tipo de contrato:");
        jPanel1.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 210, -1, -1));

        jLabel33.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel33.setText("Salario:");
        jPanel1.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 210, -1, -1));

        jLabel34.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel34.setText("Puesto:");
        jPanel1.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 150, -1, -1));

        idContrato.setEditable(false);
        idContrato.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        idContrato.setEnabled(false);
        jPanel1.add(idContrato, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 30, 250, -1));

        txtNombre.setEditable(false);
        txtNombre.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNombre.setEnabled(false);
        jPanel1.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 90, 250, -1));

        txtID.setEditable(false);
        txtID.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtID.setEnabled(false);
        jPanel1.add(txtID, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 30, 190, -1));

        txtDpi.setEditable(false);
        txtDpi.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDpi.setEnabled(false);
        jPanel1.add(txtDpi, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 90, 190, -1));

        txtPuesto.setEditable(false);
        txtPuesto.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPuesto.setEnabled(false);
        jPanel1.add(txtPuesto, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 150, 190, -1));

        txtSalario.setEditable(false);
        txtSalario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSalario.setEnabled(false);
        jPanel1.add(txtSalario, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 210, 250, -1));

        jLabel35.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel35.setText("Departamento:");
        jPanel1.add(jLabel35, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 150, -1, -1));

        selecDuracion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        selecDuracion.setEnabled(false);
        jPanel1.add(selecDuracion, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 270, 190, 30));

        boxTipoContrato.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        boxTipoContrato.setEnabled(false);
        jPanel1.add(boxTipoContrato, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 210, 190, 30));

        dateContrato.setEnabled(false);
        jPanel1.add(dateContrato, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 270, 250, -1));

        btnNuevoContrato.setBackground(new java.awt.Color(0, 204, 204));
        btnNuevoContrato.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/archivo-de-texto.png"))); // NOI18N
        btnNuevoContrato.setText("Generar Nuevo Contrato");
        btnNuevoContrato.setEnabled(false);
        btnNuevoContrato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoContratoActionPerformed(evt);
            }
        });
        jPanel1.add(btnNuevoContrato, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 320, 190, 30));

        txtDepto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        txtDepto.setEnabled(false);
        jPanel1.add(txtDepto, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 150, 250, 30));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 830, 380));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        // TODO add your handling code here:
        try {
            int id = Integer.parseInt(buscarId.getText().trim());
            cargarInformacion(id);       
            buscarId.setText("");
        } catch (NumberFormatException e){
            javax.swing.JOptionPane.showMessageDialog(this, "El ID ingresado es incorrecto...\n"
                    + "Asegurese de ingresar un valor numerico entero para continuar.\n" + e, 
                                "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            restaurarCampos();
        }
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnNuevoContratoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoContratoActionPerformed
        // TODO add your handling code here:
        if (validarCamposNuevo()) {
            
            int opcion = javax.swing.JOptionPane.showConfirmDialog(this, 
            "Valide la información antes de continuar de lo contrario el contrato no se podrá modificar...", 
            "Atención", 
            javax.swing.JOptionPane.OK_CANCEL_OPTION);
        
            if (opcion == javax.swing.JOptionPane.OK_OPTION) {
                guardarNuevoContrato();
                
            } else if (opcion == javax.swing.JOptionPane.CANCEL_OPTION) {
            } 

        } else {
            JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos requeridos.", "Error", JOptionPane.ERROR_MESSAGE);
        }   
    }//GEN-LAST:event_btnNuevoContratoActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Titulo;
    private javax.swing.JComboBox<String> boxTipoContrato;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnNuevoContrato;
    private javax.swing.JTextField buscarId;
    private com.toedter.calendar.JDateChooser dateContrato;
    private javax.swing.JTextField idContrato;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JComboBox<String> selecDuracion;
    private javax.swing.JComboBox<String> txtDepto;
    private javax.swing.JTextField txtDpi;
    private javax.swing.JTextField txtID;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPuesto;
    private javax.swing.JTextField txtSalario;
    // End of variables declaration//GEN-END:variables
}
